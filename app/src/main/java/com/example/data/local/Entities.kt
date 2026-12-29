package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_meta")
data class ConversationMetaEntity(
    @PrimaryKey val threadKey: String,
    val isPinned: Boolean = false,
    val isSpam: Boolean = false,
    val manualSpamOverride: Boolean? = null,
    val spamReasonsCsv: String = "",
    val draftText: String = "",
    val lastReadTimestamp: Long = 0L,
    val isArchived: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_numbers")
data class BlockedNumberEntity(
    @PrimaryKey val normalizedKey: String,
    val displayNumber: String,
    val label: String? = null,
    val blockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cached_messages",
    indices = [
        Index(value = ["dedupKey"], unique = true),
        Index(value = ["threadKey", "timestamp"])
    ]
)
data class CachedMessageEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val dedupKey: String,
    val providerId: String? = null,
    val threadKey: String,
    val address: String,
    val body: String,
    val timestamp: Long,
    val isIncoming: Boolean,
    val isRead: Boolean,
    val status: String,
    val subscriptionId: Int = -1,
    val isMms: Boolean = false,
    val mediaUri: String? = null,
    val deletedAtMillis: Long? = null
)

@Entity(tableName = "scheduled_sms")
data class ScheduledSmsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val recipient: String,
    val displayName: String,
    val body: String,
    val scheduledAtMillis: Long,
    val subscriptionId: Int = -1,
    val requireConfirmation: Boolean = true,
    val status: String = "SCHEDULED"
)

@Entity(tableName = "deleted_message_tombstones")
data class DeletedMessageTombstoneEntity(
    @PrimaryKey val dedupKey: String,
    val deletedAtMillis: Long = System.currentTimeMillis()
)
