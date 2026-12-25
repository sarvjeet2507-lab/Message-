package com.example.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.provider.ContactsContract
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import com.example.data.model.ContactInfo
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class AttachmentMeta(
    val uri: Uri,
    val displayName: String,
    val mimeType: String
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
    val isVideo: Boolean get() = mimeType.startsWith("video/")
    val isAudio: Boolean get() = mimeType.startsWith("audio/")
}

/**
 * Android 5.0+ compliant location, contact card, and zero-permission SAF attachment helpers.
 * Uses only platform LocationManager (no Google Play Services, no background location).
 */
object ChatShareHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<Location> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission is required to share your location."))
        }
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java)
            ?: return Result.failure(IllegalStateException("Location service is unavailable on this device."))

        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val enabledProviders = buildList {
            if (hasFine && runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }

        if (enabledProviders.isEmpty()) {
            return Result.failure(IllegalStateException("Turn on Location (GPS) in device settings and try again."))
        }

        // First try requesting a fresh single fix with an 8-second timeout
        val preferredProvider = enabledProviders.first()
        val freshFix = withTimeoutOrNull(8_000L) {
            requestSingleFix(context, manager, preferredProvider)
        }
        if (freshFix != null) return Result.success(freshFix)

        // Fallback to the freshest cached last-known location across enabled providers
        val bestLastKnown = enabledProviders
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
            .maxByOrNull { it.time }

        return if (bestLastKnown != null) {
            Result.success(bestLastKnown)
        } else {
            Result.failure(IllegalStateException("Could not determine current location. Please try again outdoors or enable GPS."))
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        context: Context,
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            cont.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    fun formatLocationShareText(
        latitude: Double,
        longitude: Double,
        accuracyMeters: Float? = null
    ): String {
        val latStr = String.format(Locale.US, "%.5f", latitude)
        val lonStr = String.format(Locale.US, "%.5f", longitude)
        val accuracySuffix = if (accuracyMeters != null && accuracyMeters > 0f) {
            " (±${accuracyMeters.toInt()}m)"
        } else {
            ""
        }
        return "Shared location$accuracySuffix:\n$latStr, $lonStr\nhttps://maps.google.com/?q=$latStr,$lonStr"
    }

    fun formatContactShareText(displayName: String, phoneNumber: String): String {
        val safeName = displayName.trim().ifBlank { "Contact" }
        val safePhone = phoneNumber.trim()
        return "Contact: $safeName\nPhone: $safePhone"
    }

    fun formatContactShareText(contact: ContactInfo): String =
        formatContactShareText(contact.displayName, contact.phoneNumber)

    fun resolveAttachmentMeta(context: Context, uri: Uri): AttachmentMeta {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
            .ifBlank {
                when {
                    uri.toString().endsWith(".mp4", true) -> "video/mp4"
                    uri.toString().endsWith(".mp3", true) || uri.toString().endsWith(".m4a", true) -> "audio/*"
                    uri.toString().endsWith(".pdf", true) -> "application/pdf"
                    else -> "application/octet-stream"
                }
            }
        val name = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: when {
                mime.startsWith("image/") -> "Photo"
                mime.startsWith("video/") -> "Video"
                mime.startsWith("audio/") -> "Audio file"
                else -> "Attachment"
            }

        return AttachmentMeta(uri = uri, displayName = name, mimeType = mime)
    }

    /**
     * Reads a contact selected via the zero-permission Android system Contact Picker URI.
     */
    fun readPickedContact(context: Context, phoneUri: Uri): Pair<String, String>? {
        return runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            context.contentResolver.query(phoneUri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                val number = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                if (number.isBlank()) null else name.ifBlank { number } to number
            }
        }.getOrNull()
    }
}
