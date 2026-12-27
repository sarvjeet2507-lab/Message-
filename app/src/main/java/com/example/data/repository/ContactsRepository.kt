package com.example.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.core.PhoneNumberUtils
import com.example.data.model.ContactInfo
import com.example.data.model.ContactProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class ContactsRepository(private val context: Context) {

    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun loadDeviceContacts(): Result<List<ContactInfo>> = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) {
            return@withContext Result.failure(SecurityException("Contacts permission not granted."))
        }
        runCatching {
            val byKey = LinkedHashMap<String, ContactInfo>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)

                while (cursor.moveToNext()) {
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    if (number.isEmpty()) continue
                    val key = PhoneNumberUtils.normalizeKey(number)
                    if (key.isEmpty() || byKey.containsKey(key)) continue
                    val name = cursor.getString(nameIdx)?.trim().orEmpty().ifEmpty { number }
                    val photoUri = cursor.getString(photoIdx)
                    byKey[key] = ContactInfo(
                        id = cursor.getString(idIdx) ?: key,
                        displayName = name,
                        phoneNumber = number,
                        normalizedKey = key,
                        photoUri = photoUri
                    )
                }
            }
            byKey.values.toList()
        }
    }

    suspend fun loadFullContactProfile(
        address: String,
        fallbackContact: ContactInfo? = null
    ): ContactProfile = withContext(Dispatchers.IO) {
        val defaultProfile = ContactProfile(
            contactId = fallbackContact?.id,
            displayName = fallbackContact?.displayName ?: address,
            primaryPhone = address,
            phoneNumbers = listOf("Number" to address),
            photoUri = fallbackContact?.photoUri,
            isSavedContact = fallbackContact != null
        )
        if (!hasContactsPermission()) return@withContext defaultProfile

        runCatching {
            val lookupUri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(address)
            )
            var contactId: String? = fallbackContact?.id
            var lookupKey: String? = null
            var displayName: String = fallbackContact?.displayName ?: address
            var photoUri: String? = fallbackContact?.photoUri

            context.contentResolver.query(
                lookupUri,
                arrayOf(
                    ContactsContract.PhoneLookup._ID,
                    ContactsContract.PhoneLookup.DISPLAY_NAME,
                    ContactsContract.PhoneLookup.PHOTO_URI,
                    ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI,
                    ContactsContract.PhoneLookup.LOOKUP_KEY
                ),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    contactId = c.getString(0) ?: contactId
                    displayName = c.getString(1)?.takeIf { it.isNotBlank() } ?: displayName
                    photoUri = c.getString(2)?.takeIf { it.isNotBlank() }
                        ?: c.getString(3)?.takeIf { it.isNotBlank() }
                        ?: photoUri
                    lookupKey = c.getString(4)?.takeIf { it.isNotBlank() }
                }
            }

            if (contactId.isNullOrBlank()) return@withContext defaultProfile

            val phones = mutableListOf<Pair<String, String>>()
            val seenPhones = mutableSetOf<String>()
            val emails = mutableListOf<Pair<String, String>>()
            var birthday: String? = null
            var organization: String? = null
            var jobTitle: String? = null
            var postalAddress: String? = null
            var note: String? = null

            context.contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                arrayOf(
                    ContactsContract.Data.MIMETYPE,
                    ContactsContract.Data.DATA1,
                    ContactsContract.Data.DATA2,
                    ContactsContract.Data.DATA3,
                    ContactsContract.Data.DATA4
                ),
                "${ContactsContract.Data.CONTACT_ID} = ?",
                arrayOf(contactId),
                null
            )?.use { c ->
                val mimeIdx = c.getColumnIndex(ContactsContract.Data.MIMETYPE)
                val d1Idx = c.getColumnIndex(ContactsContract.Data.DATA1)
                val d2Idx = c.getColumnIndex(ContactsContract.Data.DATA2)
                val d3Idx = c.getColumnIndex(ContactsContract.Data.DATA3)
                val d4Idx = c.getColumnIndex(ContactsContract.Data.DATA4)

                while (c.moveToNext()) {
                    val mime = if (mimeIdx >= 0) c.getString(mimeIdx).orEmpty() else continue
                    val d1 = if (d1Idx >= 0) c.getString(d1Idx)?.trim().orEmpty() else ""
                    val d2 = if (d2Idx >= 0) c.getInt(d2Idx) else 0
                    val d3 = if (d3Idx >= 0) c.getString(d3Idx)?.trim().orEmpty() else ""
                    val d4 = if (d4Idx >= 0) c.getString(d4Idx)?.trim().orEmpty() else ""

                    when (mime) {
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                            if (d1.isNotBlank()) {
                                val norm = PhoneNumberUtils.normalizeKey(d1)
                                if (seenPhones.add(norm)) {
                                    val label = ContactsContract.CommonDataKinds.Phone.getTypeLabel(
                                        context.resources,
                                        d2,
                                        d3
                                    ).toString()
                                    phones.add(label.ifBlank { "Phone" } to d1)
                                }
                            }
                        }
                        ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE -> {
                            if (d2 == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY && d1.isNotBlank()) {
                                birthday = formatBirthday(d1)
                            }
                        }
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                            if (d1.isNotBlank()) {
                                val label = ContactsContract.CommonDataKinds.Email.getTypeLabel(
                                    context.resources,
                                    d2,
                                    d3
                                ).toString()
                                emails.add(label.ifBlank { "Email" } to d1)
                            }
                        }
                        ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> {
                            if (d1.isNotBlank()) organization = d1
                            if (d4.isNotBlank()) jobTitle = d4
                        }
                        ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE -> {
                            if (d1.isNotBlank() && postalAddress == null) {
                                postalAddress = d1.replace('\n', ',').trim()
                            }
                        }
                        ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE -> {
                            if (d1.isNotBlank() && note == null) {
                                note = d1
                            }
                        }
                    }
                }
            }

            if (phones.isEmpty()) {
                phones.add("Number" to address)
            }

            ContactProfile(
                contactId = contactId,
                displayName = displayName,
                primaryPhone = phones.firstOrNull()?.second ?: address,
                phoneNumbers = phones,
                photoUri = photoUri,
                birthday = birthday,
                emails = emails,
                organization = organization,
                jobTitle = jobTitle,
                address = postalAddress,
                note = note,
                isSavedContact = true,
                lookupKey = lookupKey
            )
        }.getOrDefault(defaultProfile)
    }

    private fun formatBirthday(raw: String): String {
        val cleaned = raw.trim()
        val formats = listOf("yyyy-MM-dd", "--MM-dd", "dd/MM/yyyy", "MM/dd/yyyy")
        for (pattern in formats) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.getDefault()).apply { isLenient = false }.parse(cleaned)
            }.getOrNull()
            if (parsed != null) {
                val outPattern = if (pattern.startsWith("--")) "dd MMM" else "dd MMM yyyy"
                return SimpleDateFormat(outPattern, Locale.getDefault()).format(parsed)
            }
        }
        return cleaned
    }
}
