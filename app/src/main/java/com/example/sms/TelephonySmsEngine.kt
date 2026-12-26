package com.example.sms

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import com.example.core.PhoneNumberUtils
import com.example.data.model.MessageStatus
import com.example.data.model.SimCardInfo
import com.example.data.model.SmsMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Real Android Telephony SMS & MMS engine.
 * Never fakes sending or receiving; gracefully handles missing SIM, permission denial,
 * non-default SMS role restrictions, and MMS carrier limits.
 */
class TelephonySmsEngine(private val context: Context) {

    fun hasReadSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasSendSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasPhoneStatePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun getActiveSimCards(): List<SimCardInfo> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP_MR1) return emptyList()
        if (!hasPhoneStatePermission()) return emptyList()
        return runCatching {
            val subManager = ContextCompat.getSystemService(context, SubscriptionManager::class.java)
                ?: return emptyList()
            val list = subManager.activeSubscriptionInfoList.orEmpty()
            list.map { info ->
                SimCardInfo(
                    subscriptionId = info.subscriptionId,
                    slotIndex = info.simSlotIndex,
                    displayName = info.displayName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    carrierName = info.carrierName?.toString().orEmpty().ifBlank { "Mobile Network" },
                    number = runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            subManager.getPhoneNumber(info.subscriptionId).takeIf { it.isNotBlank() }
                        } else {
                            @Suppress("DEPRECATION")
                            info.number?.takeIf { it.isNotBlank() }
                        }
                    }.getOrNull()
                )
            }
        }.getOrDefault(emptyList())
    }

    fun hasTelephonyHardware(): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
    }

    suspend fun readAllMessagesFromProvider(
        limit: Int = 500,
        sinceTimestamp: Long = 0L
    ): Result<List<SmsMessage>> =
        withContext(Dispatchers.IO) {
            if (!hasReadSmsPermission()) {
                return@withContext Result.failure(SecurityException("SMS read permission not granted."))
            }
            runCatching {
                val results = mutableListOf<SmsMessage>()
                results += readSmsTable(limit, sinceTimestamp)
                results += readMmsTable(limit = 100, sinceTimestamp = sinceTimestamp)
                results.sortedByDescending { it.timestamp }
            }
        }

    private fun readSmsTable(limit: Int, sinceTimestamp: Long = 0L): List<SmsMessage> {
        val list = mutableListOf<SmsMessage>()
        val supportsSubId = Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1
        val projection = buildList {
            add(Telephony.Sms._ID)
            add(Telephony.Sms.ADDRESS)
            add(Telephony.Sms.BODY)
            add(Telephony.Sms.DATE)
            add(Telephony.Sms.READ)
            add(Telephony.Sms.TYPE)
            if (supportsSubId) add(Telephony.Sms.SUBSCRIPTION_ID)
        }.toTypedArray()
        runCatching {
            val selection = if (sinceTimestamp > 0L) "${Telephony.Sms.DATE} > ?" else null
            val selectionArgs = if (sinceTimestamp > 0L) arrayOf(sinceTimestamp.toString()) else null
            context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
                val addrIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
                val readIdx = cursor.getColumnIndex(Telephony.Sms.READ)
                val typeIdx = cursor.getColumnIndex(Telephony.Sms.TYPE)
                val subIdx = if (supportsSubId) cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID) else -1

                var count = 0
                while (cursor.moveToNext() && count < limit) {
                    val rawAddress = if (addrIdx >= 0) cursor.getString(addrIdx).orEmpty().trim() else ""
                    val type = if (typeIdx >= 0) cursor.getInt(typeIdx) else Telephony.Sms.MESSAGE_TYPE_INBOX
                    if (type == Telephony.Sms.MESSAGE_TYPE_DRAFT) continue
                    val isIncoming = type == Telephony.Sms.MESSAGE_TYPE_INBOX
                    val address = rawAddress.ifBlank { if (isIncoming) "Unknown" else "" }
                    if (address.isBlank()) continue
                    val body = if (bodyIdx >= 0) cursor.getString(bodyIdx).orEmpty() else ""
                    val timestamp = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val isRead = if (readIdx >= 0) cursor.getInt(readIdx) == 1 else true
                    val subId = if (subIdx >= 0) cursor.getInt(subIdx) else -1
                    val id = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else "$timestamp"
                    val key = PhoneNumberUtils.normalizeKey(address)
                    val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, body, timestamp, isIncoming)
                    val status = when (type) {
                        Telephony.Sms.MESSAGE_TYPE_INBOX -> MessageStatus.RECEIVED
                        Telephony.Sms.MESSAGE_TYPE_SENT -> MessageStatus.SENT
                        Telephony.Sms.MESSAGE_TYPE_FAILED -> MessageStatus.FAILED
                        Telephony.Sms.MESSAGE_TYPE_OUTBOX,
                        Telephony.Sms.MESSAGE_TYPE_QUEUED -> MessageStatus.PENDING
                        else -> MessageStatus.SENT
                    }
                    list.add(
                        SmsMessage(
                            id = "sms_$id",
                            threadKey = key,
                            address = address,
                            body = body,
                            timestamp = timestamp,
                            isIncoming = isIncoming,
                            isRead = isRead,
                            status = status,
                            subscriptionId = subId,
                            isMms = false,
                            dedupKey = dedupKey
                        )
                    )
                    count++
                }
            }
        }
        return list
    }

    private fun readMmsTable(limit: Int, sinceTimestamp: Long = 0L): List<SmsMessage> {
        val list = mutableListOf<SmsMessage>()
        val supportsSubId = Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1
        val projection = buildList {
            add(Telephony.Mms._ID)
            add(Telephony.Mms.DATE)
            add(Telephony.Mms.READ)
            add(Telephony.Mms.MESSAGE_BOX)
            if (supportsSubId) add(Telephony.Mms.SUBSCRIPTION_ID)
        }.toTypedArray()
        runCatching {
            // Android's MMS table stores DATE in seconds since epoch.
            val sinceSeconds = if (sinceTimestamp > 0L) sinceTimestamp / 1000L else 0L
            val selection = if (sinceSeconds > 0L) "${Telephony.Mms.DATE} > ?" else null
            val selectionArgs = if (sinceSeconds > 0L) arrayOf(sinceSeconds.toString()) else null
            context.contentResolver.query(
                Telephony.Mms.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${Telephony.Mms.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(Telephony.Mms._ID)
                val dateIdx = cursor.getColumnIndex(Telephony.Mms.DATE)
                val readIdx = cursor.getColumnIndex(Telephony.Mms.READ)
                val boxIdx = cursor.getColumnIndex(Telephony.Mms.MESSAGE_BOX)
                val subIdx = if (supportsSubId) cursor.getColumnIndex(Telephony.Mms.SUBSCRIPTION_ID) else -1

                var count = 0
                while (cursor.moveToNext() && count < limit) {
                    val mmsId = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else continue
                    val rawDate = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val timestamp = if (rawDate in 1..9999999999L) rawDate * 1000L else rawDate
                    val isRead = if (readIdx >= 0) cursor.getInt(readIdx) == 1 else true
                    val msgBox = if (boxIdx >= 0) cursor.getInt(boxIdx) else Telephony.Mms.MESSAGE_BOX_INBOX
                    if (msgBox == Telephony.Mms.MESSAGE_BOX_DRAFTS) continue
                    val isIncoming = msgBox == Telephony.Mms.MESSAGE_BOX_INBOX
                    val subId = if (subIdx >= 0) cursor.getInt(subIdx) else -1

                    val address = readMmsAddress(mmsId, isIncoming) ?: continue
                    val (text, mediaUri) = readMmsParts(mmsId)
                    val key = PhoneNumberUtils.normalizeKey(address)
                    val displayBody = text.ifBlank { if (mediaUri != null) "MMS attachment" else "MMS message" }
                    val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, displayBody, timestamp, isIncoming)

                    list.add(
                        SmsMessage(
                            id = "mms_$mmsId",
                            threadKey = key,
                            address = address,
                            body = displayBody,
                            timestamp = timestamp,
                            isIncoming = isIncoming,
                            isRead = isRead,
                            status = if (isIncoming) MessageStatus.RECEIVED else MessageStatus.SENT,
                            subscriptionId = subId,
                            isMms = true,
                            mediaUri = mediaUri,
                            dedupKey = dedupKey
                        )
                    )
                    count++
                }
            }
        }
        return list
    }

    private fun readMmsAddress(mmsId: String, isIncoming: Boolean): String? = runCatching {
        val uri = Uri.parse("content://mms/$mmsId/addr")
        val preferredType = if (isIncoming) 137 else 151 // 137 = FROM, 151 = TO
        var fallback: String? = null
        context.contentResolver.query(uri, arrayOf("address", "type"), null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val addr = c.getString(0)?.trim().orEmpty()
                val type = c.getInt(1)
                if (addr.isNotBlank() && addr != "insert-address-token") {
                    if (type == preferredType) return addr
                    if (fallback == null) fallback = addr
                }
            }
        }
        fallback
    }.getOrNull()

    private fun readMmsParts(mmsId: String): Pair<String, String?> = runCatching {
        var text = ""
        var mediaUri: String? = null
        val uri = Uri.parse("content://mms/part")
        context.contentResolver.query(
            uri,
            arrayOf("_id", "ct", "text"),
            "mid = ?",
            arrayOf(mmsId),
            null
        )?.use { c ->
            while (c.moveToNext()) {
                val partId = c.getString(0) ?: continue
                val contentType = c.getString(1).orEmpty()
                if (contentType == "text/plain") {
                    text = c.getString(2).orEmpty()
                } else if (
                    contentType.startsWith("image/") ||
                    contentType.startsWith("video/") ||
                    contentType.startsWith("audio/")
                ) {
                    mediaUri = "content://mms/part/$partId"
                }
            }
        }
        text to mediaUri
    }.getOrDefault("" to null)

    fun sendSms(
        recipient: String,
        body: String,
        dedupKey: String,
        subscriptionId: Int = -1
    ): Result<Unit> {
        if (!PhoneNumberUtils.isValidRecipient(recipient)) {
            return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        }
        if (body.isBlank()) {
            return Result.failure(IllegalArgumentException("Message text cannot be empty."))
        }
        if (!hasSendSmsPermission()) {
            return Result.failure(SecurityException("SMS send permission is not granted."))
        }
        if (!hasTelephonyHardware()) {
            return Result.failure(IllegalStateException("This device does not support cellular SMS."))
        }

        return runCatching {
            val smsManager = resolveSmsManager(subscriptionId)
            val parts = smsManager.divideMessage(body)
            val immutableFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE
            } else {
                0
            }
            val sentIntent = PendingIntent.getBroadcast(
                context,
                dedupKey.hashCode(),
                Intent(context, SmsStatusReceiver::class.java).apply {
                    action = SmsStatusReceiver.ACTION_SMS_SENT
                    putExtra(SmsStatusReceiver.EXTRA_DEDUP_KEY, dedupKey)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag
            )
            val deliveredIntent = PendingIntent.getBroadcast(
                context,
                dedupKey.hashCode() + 1,
                Intent(context, SmsStatusReceiver::class.java).apply {
                    action = SmsStatusReceiver.ACTION_SMS_DELIVERED
                    putExtra(SmsStatusReceiver.EXTRA_DEDUP_KEY, dedupKey)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag
            )

            if (parts.size > 1) {
                val sentIntents = ArrayList<PendingIntent>(parts.size).apply {
                    repeat(parts.size) { add(sentIntent) }
                }
                val deliveredIntents = ArrayList<PendingIntent>(parts.size).apply {
                    repeat(parts.size) { add(deliveredIntent) }
                }
                smsManager.sendMultipartTextMessage(
                    recipient,
                    null,
                    parts,
                    sentIntents,
                    deliveredIntents
                )
            } else {
                smsManager.sendTextMessage(recipient, null, body, sentIntent, deliveredIntent)
            }
        }
    }

    /** Inserts an incoming SMS into Android's shared Telephony provider when LUMI is default SMS app. */
    fun insertIncomingIntoProvider(address: String, body: String, timestamp: Long, isRead: Boolean): Result<Uri?> =
        runCatching {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, timestamp)
                put(Telephony.Sms.READ, if (isRead) 1 else 0)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
            }
            context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
        }

    /** Inserts an outgoing SMS into Android's shared Telephony provider when LUMI is default SMS app. */
    fun insertSentIntoProvider(address: String, body: String, timestamp: Long, subscriptionId: Int): Result<Uri?> =
        runCatching {
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, timestamp)
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && subscriptionId >= 0) {
                    put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionId)
                }
            }
            context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
        }

    /** Marks thread messages as read in the shared Telephony provider if LUMI holds the default SMS role. */
    fun markAddressReadInProvider(address: String) {
        runCatching {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
            }
            context.contentResolver.update(
                Telephony.Sms.Inbox.CONTENT_URI,
                values,
                "${Telephony.Sms.ADDRESS} = ? AND ${Telephony.Sms.READ} = 0",
                arrayOf(address)
            )
        }
    }

    /**
     * Builds a real system MMS handoff Intent when a media attachment is selected,
     * since carrier MMSC PDU transport varies across OEMs and requires carrier APN config.
     */
    fun createMmsHandoffIntent(recipients: List<String>, body: String, mediaUri: Uri): Intent {
        val target = recipients.joinToString(";")
        return Intent(Intent.ACTION_SEND).apply {
            type = context.contentResolver.getType(mediaUri) ?: "image/*"
            putExtra(Intent.EXTRA_STREAM, mediaUri)
            if (body.isNotBlank()) putExtra("sms_body", body)
            if (target.isNotBlank()) putExtra("address", target)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun resolveSmsManager(subscriptionId: Int): SmsManager {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val base = context.getSystemService(SmsManager::class.java)
                if (base != null && subscriptionId >= 0) {
                    base.createForSubscriptionId(subscriptionId)
                } else {
                    @Suppress("DEPRECATION")
                    base ?: SmsManager.getDefault()
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && subscriptionId >= 0 -> {
                @Suppress("DEPRECATION")
                SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
            }
            else -> {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        }
    }
}
