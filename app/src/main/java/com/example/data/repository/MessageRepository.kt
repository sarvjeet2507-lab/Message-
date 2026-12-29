package com.example.data.repository

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.core.PhoneNumberUtils
import com.example.data.local.BlockedNumberEntity
import com.example.data.local.CachedMessageEntity
import com.example.data.local.ConversationMetaEntity
import com.example.data.local.DeletedMessageTombstoneEntity
import com.example.data.local.LumiDao
import com.example.data.local.ScheduledSmsEntity
import com.example.data.model.BlockedNumber
import com.example.data.model.ContactInfo
import com.example.data.model.Conversation
import com.example.data.model.MessageStatus
import com.example.data.model.ScheduledSms
import com.example.data.model.SmsMessage
import com.example.data.spam.SpamDetector
import com.example.sms.DefaultSmsRoleManager
import com.example.sms.NotificationHelper
import com.example.sms.ScheduledSmsReceiver
import com.example.sms.TelephonySmsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Single source of truth uniting Android's shared SMS/MMS provider,
 * LUMI's private Room metadata/cache (dedup-safe), spam detection, and scheduled SMS.
 */
class MessageRepository(
    private val context: Context,
    private val dao: LumiDao,
    private val smsEngine: TelephonySmsEngine,
    private val roleManager: DefaultSmsRoleManager,
    private val spamDetector: SpamDetector
) {

    fun observeAllMessages(): Flow<List<SmsMessage>> {
        return dao.observeAllMessages()
            .map { list -> list.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    fun observeMessagesForThread(threadKey: String): Flow<List<SmsMessage>> {
        return dao.observeMessagesForThread(threadKey)
            .map { list -> list.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    fun observeRecentlyDeleted(): Flow<List<SmsMessage>> {
        return dao.observeDeletedMessages()
            .map { list -> list.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    suspend fun moveMessageToRecentlyDeleted(dedupKey: String) = withContext(Dispatchers.IO) {
        dao.softDeleteMessage(dedupKey, System.currentTimeMillis())
    }

    suspend fun moveConversationToRecentlyDeleted(threadKey: String) = withContext(Dispatchers.IO) {
        dao.softDeleteThread(threadKey, System.currentTimeMillis())
    }

    suspend fun restoreDeletedMessage(dedupKey: String) = withContext(Dispatchers.IO) {
        dao.restoreMessage(dedupKey)
    }

    suspend fun permanentlyDeleteMessage(dedupKey: String) = withContext(Dispatchers.IO) {
        dao.insertTombstone(DeletedMessageTombstoneEntity(dedupKey = dedupKey))
        dao.permanentlyDeleteMessage(dedupKey)
    }

    suspend fun emptyRecentlyDeleted() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val keys = dao.getSoftDeletedDedupKeys()
        if (keys.isNotEmpty()) {
            dao.insertTombstones(keys.map { DeletedMessageTombstoneEntity(dedupKey = it, deletedAtMillis = now) })
        }
        dao.emptyRecentlyDeleted()
    }

    suspend fun purgeExpiredDeletedMessages(nowMillis: Long = System.currentTimeMillis()): Int =
        withContext(Dispatchers.IO) {
            val cutoff = nowMillis - RECENTLY_DELETED_RETENTION_MS
            val expiredKeys = dao.getExpiredDeletedDedupKeys(cutoff)
            if (expiredKeys.isNotEmpty()) {
                dao.insertTombstones(expiredKeys.map { DeletedMessageTombstoneEntity(dedupKey = it, deletedAtMillis = nowMillis) })
            }
            dao.purgeExpiredDeletedMessages(cutoff)
        }

    suspend fun getTotalMessageCount(): Int = withContext(Dispatchers.IO) {
        dao.getTotalMessageCount()
    }

    suspend fun getLatestMessageTimestamp(): Long = withContext(Dispatchers.IO) {
        dao.getLatestMessageTimestamp() ?: 0L
    }

    fun observeBlockedNumbers(): Flow<List<BlockedNumber>> {
        return dao.observeBlockedNumbers().map { list ->
            list.map {
                BlockedNumber(
                    normalizedKey = it.normalizedKey,
                    displayNumber = it.displayNumber,
                    label = it.label,
                    blockedAtMillis = it.blockedAtMillis
                )
            }
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    fun observeScheduledSms(): Flow<List<ScheduledSms>> {
        return dao.observeScheduledSms().map { list ->
            list.map {
                ScheduledSms(
                    id = it.id,
                    recipient = it.recipient,
                    displayName = it.displayName,
                    body = it.body,
                    scheduledAtMillis = it.scheduledAtMillis,
                    subscriptionId = it.subscriptionId,
                    requireConfirmation = it.requireConfirmation,
                    status = it.status
                )
            }
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    fun observeConversations(
        contactsFlow: Flow<List<ContactInfo>>,
        spamProtectorEnabledFlow: Flow<Boolean>
    ): Flow<List<Conversation>> {
        return combine(
            dao.observeAllMessages(),
            dao.observeAllConversationMeta(),
            dao.observeBlockedNumbers(),
            contactsFlow,
            spamProtectorEnabledFlow
        ) { messages, metas, blocked, contacts, spamEnabled ->
            buildConversations(messages, metas, blocked, contacts, spamEnabled)
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    internal fun buildConversations(
        messages: List<CachedMessageEntity>,
        metas: List<ConversationMetaEntity>,
        blocked: List<BlockedNumberEntity>,
        contacts: List<ContactInfo>,
        spamEnabled: Boolean
    ): List<Conversation> {
        val metaMap = metas.associateBy { it.threadKey }
        val blockedSet = blocked.map { it.normalizedKey }.toSet()
        val contactMap = contacts.associateBy { it.normalizedKey }

        val grouped = messages.groupBy { it.threadKey }
        return grouped.map { (threadKey, threadMessages) ->
            val sortedDesc = threadMessages.sortedByDescending { it.timestamp }
            val latest = sortedDesc.first()
            val meta = metaMap[threadKey]
            val contact = contactMap[threadKey]
            val isKnownContact = contact != null

            val lastIncoming = sortedDesc.firstOrNull { it.isIncoming }
            val autoSpam = if (spamEnabled && lastIncoming != null) {
                spamDetector.analyze(latest.address, lastIncoming.body, isKnownContact)
            } else {
                null
            }

            val isSpam = when (meta?.manualSpamOverride) {
                true -> true
                false -> false
                null -> (meta?.isSpam == true) || (autoSpam?.isSuspicious == true)
            }

            val reasons = buildList {
                meta?.spamReasonsCsv
                    ?.split("|")
                    ?.filter { it.isNotBlank() }
                    ?.let { addAll(it) }
                if (meta?.manualSpamOverride == true && isEmpty()) {
                    add("Manually marked as spam")
                } else if (meta?.manualSpamOverride != false && autoSpam != null) {
                    addAll(autoSpam.reasons)
                }
            }.distinct()

            val unreadCount = threadMessages.count {
                it.isIncoming && !it.isRead && it.timestamp > (meta?.lastReadTimestamp ?: 0L)
            }

            Conversation(
                threadKey = threadKey,
                address = latest.address,
                displayName = contact?.displayName ?: latest.address,
                photoUri = contact?.photoUri,
                lastMessagePreview = latest.body,
                lastTimestamp = latest.timestamp,
                unreadCount = unreadCount,
                isPinned = meta?.isPinned == true,
                isSpam = isSpam,
                spamReasons = reasons,
                isBlocked = threadKey in blockedSet,
                isMmsLast = latest.isMms,
                hasIncomingMessage = lastIncoming != null,
                lastIncomingPreview = lastIncoming?.body.orEmpty(),
                lastIncomingTimestamp = lastIncoming?.timestamp ?: 0L,
                isMmsLastIncoming = lastIncoming?.isMms == true,
                isLastOutgoing = !latest.isIncoming,
                isArchived = meta?.isArchived == true
            )
        }.sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { it.lastTimestamp }
        )
    }

    /**
     * Reads real SMS/MMS from Android's Telephony provider and inserts into local cache
     * using IGNORE conflict resolution and tombstone filtering so deleted or old history
     * is never re-imported on future syncs.
     */
    suspend fun syncFromTelephonyProvider(sinceTimestamp: Long = 0L): Result<Int> = withContext(Dispatchers.IO) {
        val result = smsEngine.readAllMessagesFromProvider(sinceTimestamp = sinceTimestamp)
        result.map { providerMessages ->
            if (providerMessages.isEmpty()) return@map 0
            val tombstones = dao.getAllTombstoneKeys().toHashSet()
            val entities = providerMessages
                .map { it.toEntity() }
                .filterNot { it.dedupKey in tombstones }
            if (entities.isEmpty()) return@map 0
            val insertedIds = dao.insertMessagesIgnoreDuplicates(entities)
            insertedIds.count { it != -1L }
        }
    }

    suspend fun saveIncomingMessage(
        address: String,
        body: String,
        timestamp: Long,
        subscriptionId: Int,
        writeToProvider: Boolean
    ): SmsMessage = withContext(Dispatchers.IO) {
        val key = PhoneNumberUtils.normalizeKey(address)
        val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, body, timestamp, true)
        if (writeToProvider && roleManager.isDefaultSmsApp()) {
            smsEngine.insertIncomingIntoProvider(address, body, timestamp, isRead = false)
        }
        val entity = CachedMessageEntity(
            dedupKey = dedupKey,
            threadKey = key,
            address = address,
            body = body,
            timestamp = timestamp,
            isIncoming = true,
            isRead = false,
            status = MessageStatus.RECEIVED.name,
            subscriptionId = subscriptionId,
            isMms = false
        )
        dao.insertMessageIgnoreDuplicate(entity)
        entity.toDomain()
    }

    suspend fun saveVoiceAudioMessage(
        recipient: String,
        mediaUri: String,
        durationMillis: Long,
        subscriptionId: Int = -1
    ): SmsMessage = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val key = PhoneNumberUtils.normalizeKey(recipient)
        val label = "Voice message (${com.example.sms.formatDurationSeconds(durationMillis)})"
        val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, "$label|$mediaUri", now, isIncoming = false)
        val entity = CachedMessageEntity(
            dedupKey = dedupKey,
            threadKey = key,
            address = recipient.trim(),
            body = label,
            timestamp = now,
            isIncoming = false,
            isRead = true,
            status = MessageStatus.SENT.name,
            subscriptionId = subscriptionId,
            isMms = true,
            mediaUri = mediaUri
        )
        dao.insertMessageIgnoreDuplicate(entity)
        entity.toDomain()
    }

    suspend fun saveOutgoingMmsMessage(
        recipient: String,
        mediaUri: String,
        caption: String,
        subscriptionId: Int = -1
    ): SmsMessage = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val key = PhoneNumberUtils.normalizeKey(recipient)
        val displayBody = caption.ifBlank { "MMS attachment" }
        val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, "$displayBody|$mediaUri", now, isIncoming = false)
        val entity = CachedMessageEntity(
            dedupKey = dedupKey,
            threadKey = key,
            address = recipient.trim(),
            body = displayBody,
            timestamp = now,
            isIncoming = false,
            isRead = true,
            status = MessageStatus.SENT.name,
            subscriptionId = subscriptionId,
            isMms = true,
            mediaUri = mediaUri
        )
        dao.insertMessageIgnoreDuplicate(entity)
        entity.toDomain()
    }

    suspend fun sendSmsMessage(
        recipient: String,
        body: String,
        subscriptionId: Int = -1
    ): Result<SmsMessage> = withContext(Dispatchers.IO) {
        if (!roleManager.isDefaultSmsApp()) {
            return@withContext Result.failure(
                IllegalStateException("Messaging features limited until Messages is set as default.")
            )
        }
        if (!PhoneNumberUtils.isValidRecipient(recipient)) {
            return@withContext Result.failure(
                IllegalArgumentException("Invalid phone number: $recipient")
            )
        }
        if (body.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Please enter a message before sending.")
            )
        }

        val now = System.currentTimeMillis()
        val key = PhoneNumberUtils.normalizeKey(recipient)
        val dedupKey = PhoneNumberUtils.buildMessageDedupKey(key, body, now, isIncoming = false)
        val pendingEntity = CachedMessageEntity(
            dedupKey = dedupKey,
            threadKey = key,
            address = recipient.trim(),
            body = body.trim(),
            timestamp = now,
            isIncoming = false,
            isRead = true,
            status = MessageStatus.PENDING.name,
            subscriptionId = subscriptionId
        )
        dao.insertMessageIgnoreDuplicate(pendingEntity)

        val sendResult = smsEngine.sendSms(recipient.trim(), body.trim(), dedupKey, subscriptionId)
        if (sendResult.isSuccess) {
            smsEngine.insertSentIntoProvider(recipient.trim(), body.trim(), now, subscriptionId)
            dao.updateMessageStatusByDedupKey(dedupKey, MessageStatus.SENT.name)
            Result.success(pendingEntity.copy(status = MessageStatus.SENT.name).toDomain())
        } else {
            dao.updateMessageStatusByDedupKey(dedupKey, MessageStatus.FAILED.name)
            Result.failure(sendResult.exceptionOrNull() ?: IllegalStateException("Failed to send SMS."))
        }
    }

    suspend fun updateMessageStatus(dedupKey: String, status: MessageStatus) =
        withContext(Dispatchers.IO) {
            dao.updateMessageStatusByDedupKey(dedupKey, status.name)
        }

    suspend fun markConversationRead(threadKey: String, address: String) =
        withContext(Dispatchers.IO) {
            dao.markThreadRead(threadKey)
            val existing = dao.getConversationMeta(threadKey)
            dao.upsertConversationMeta(
                (existing ?: ConversationMetaEntity(threadKey = threadKey)).copy(
                    lastReadTimestamp = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (roleManager.isDefaultSmsApp()) {
                smsEngine.markAddressReadInProvider(address)
            }
        }

    suspend fun togglePin(threadKey: String) = withContext(Dispatchers.IO) {
        val existing = dao.getConversationMeta(threadKey) ?: ConversationMetaEntity(threadKey = threadKey)
        dao.upsertConversationMeta(
            existing.copy(
                isPinned = !existing.isPinned,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setArchived(threadKey: String, archived: Boolean) = withContext(Dispatchers.IO) {
        val existing = dao.getConversationMeta(threadKey) ?: ConversationMetaEntity(threadKey = threadKey)
        dao.upsertConversationMeta(
            existing.copy(
                isArchived = archived,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleArchive(threadKey: String): Boolean = withContext(Dispatchers.IO) {
        val existing = dao.getConversationMeta(threadKey) ?: ConversationMetaEntity(threadKey = threadKey)
        val newValue = !existing.isArchived
        dao.upsertConversationMeta(
            existing.copy(
                isArchived = newValue,
                updatedAt = System.currentTimeMillis()
            )
        )
        newValue
    }

    suspend fun setSpamStatus(threadKey: String, isSpam: Boolean, reasons: List<String> = emptyList()) =
        withContext(Dispatchers.IO) {
            val existing = dao.getConversationMeta(threadKey) ?: ConversationMetaEntity(threadKey = threadKey)
            dao.upsertConversationMeta(
                existing.copy(
                    isSpam = isSpam,
                    manualSpamOverride = isSpam,
                    spamReasonsCsv = if (isSpam) reasons.joinToString("|") else "",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun blockNumber(rawNumber: String, label: String? = null): Result<Unit> =
        withContext(Dispatchers.IO) {
            val key = PhoneNumberUtils.normalizeKey(rawNumber)
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid phone number."))
            }
            dao.insertBlockedNumber(
                BlockedNumberEntity(
                    normalizedKey = key,
                    displayNumber = rawNumber.trim(),
                    label = label?.takeIf { it.isNotBlank() }
                )
            )
            Result.success(Unit)
        }

    suspend fun unblockNumber(normalizedKey: String) = withContext(Dispatchers.IO) {
        dao.deleteBlockedNumber(normalizedKey)
    }

    suspend fun isBlocked(address: String): Boolean = withContext(Dispatchers.IO) {
        val key = PhoneNumberUtils.normalizeKey(address)
        dao.getBlockedNumbersOnce().any { it.normalizedKey == key }
    }

    suspend fun scheduleSms(
        recipient: String,
        displayName: String,
        body: String,
        scheduledAtMillis: Long,
        subscriptionId: Int,
        requireConfirmation: Boolean = true
    ): Result<ScheduledSms> = withContext(Dispatchers.IO) {
        if (!PhoneNumberUtils.isValidRecipient(recipient)) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid phone number."))
        }
        if (body.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Message text cannot be empty."))
        }
        if (scheduledAtMillis <= System.currentTimeMillis()) {
            return@withContext Result.failure(IllegalArgumentException("Choose a future date and time."))
        }

        val entity = ScheduledSmsEntity(
            recipient = recipient.trim(),
            displayName = displayName.ifBlank { recipient.trim() },
            body = body.trim(),
            scheduledAtMillis = scheduledAtMillis,
            subscriptionId = subscriptionId,
            requireConfirmation = requireConfirmation,
            status = "SCHEDULED"
        )
        val id = dao.insertScheduledSms(entity)
        registerLocalAlarm(id, scheduledAtMillis)
        Result.success(
            ScheduledSms(
                id = id,
                recipient = entity.recipient,
                displayName = entity.displayName,
                body = entity.body,
                scheduledAtMillis = entity.scheduledAtMillis,
                subscriptionId = entity.subscriptionId,
                requireConfirmation = entity.requireConfirmation,
                status = entity.status
            )
        )
    }

    suspend fun cancelScheduledSms(id: Long) = withContext(Dispatchers.IO) {
        val alarmManager = ContextCompat.getSystemService(context, AlarmManager::class.java)
        val intent = Intent(context, ScheduledSmsReceiver::class.java).apply {
            action = ScheduledSmsReceiver.ACTION_TRIGGER_SCHEDULED
            putExtra(NotificationHelper.EXTRA_SCHEDULED_ID, id)
        }
        val immutableFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }
        val pi = PendingIntent.getBroadcast(
            context,
            id.toInt() + 20000,
            intent,
            PendingIntent.FLAG_NO_CREATE or immutableFlag
        )
        if (pi != null) {
            alarmManager?.cancel(pi)
            pi.cancel()
        }
        dao.deleteScheduledSms(id)
    }

    suspend fun executeScheduledSms(id: Long): Result<SmsMessage> = withContext(Dispatchers.IO) {
        val item = dao.getScheduledSmsById(id)
            ?: return@withContext Result.failure(IllegalStateException("Scheduled message no longer exists."))
        val result = sendSmsMessage(item.recipient, item.body, item.subscriptionId)
        if (result.isSuccess) {
            dao.updateScheduledStatus(id, "SENT")
        } else {
            dao.updateScheduledStatus(id, "FAILED")
        }
        result
    }

    private fun registerLocalAlarm(id: Long, triggerAtMillis: Long) {
        val alarmManager = ContextCompat.getSystemService(context, AlarmManager::class.java) ?: return
        val intent = Intent(context, ScheduledSmsReceiver::class.java).apply {
            action = ScheduledSmsReceiver.ACTION_TRIGGER_SCHEDULED
            putExtra(NotificationHelper.EXTRA_SCHEDULED_ID, id)
        }
        val immutableFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.toInt() + 20000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag
        )
        // Use inexact Doze-friendly scheduling on API 23+, standard RTC_WAKEUP on API 21-22.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun CachedMessageEntity.toDomain(): SmsMessage = SmsMessage(
        id = providerId ?: "local_$localId",
        threadKey = threadKey,
        address = address,
        body = body,
        timestamp = timestamp,
        isIncoming = isIncoming,
        isRead = isRead,
        status = runCatching { MessageStatus.valueOf(status) }.getOrDefault(MessageStatus.SENT),
        subscriptionId = subscriptionId,
        isMms = isMms,
        mediaUri = mediaUri,
        dedupKey = dedupKey,
        deletedAtMillis = deletedAtMillis
    )

    private fun SmsMessage.toEntity(): CachedMessageEntity = CachedMessageEntity(
        dedupKey = dedupKey.ifBlank {
            PhoneNumberUtils.buildMessageDedupKey(threadKey, body, timestamp, isIncoming)
        },
        providerId = id,
        threadKey = threadKey,
        address = address,
        body = body,
        timestamp = timestamp,
        isIncoming = isIncoming,
        isRead = isRead,
        status = status.name,
        subscriptionId = subscriptionId,
        isMms = isMms,
        mediaUri = mediaUri,
        deletedAtMillis = deletedAtMillis
    )

    companion object {
        const val RECENTLY_DELETED_RETENTION_DAYS = 60L
        const val RECENTLY_DELETED_RETENTION_MS = RECENTLY_DELETED_RETENTION_DAYS * 24L * 60L * 60L * 1000L
    }
}
