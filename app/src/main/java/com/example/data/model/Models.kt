package com.example.data.model

enum class AppTab(val route: String, val label: String) {
    INBOX("inbox", "Inbox"),
    CHATS("chats", "Chats"),
    CONTACTS("contacts", "Contacts"),
    SETTINGS("settings", "Settings")
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class DarkModeLevel(val levelNumber: Int, val shortLabel: String, val label: String) {
    LOW(1, "Low", "Level 1: Low"),
    MEDIUM(2, "Medium", "Level 2: Medium"),
    HIGH(3, "High", "Level 3: High");

    companion object {
        fun fromName(name: String?): DarkModeLevel =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class SwipeAction(val label: String) {
    ARCHIVE("Archive"),
    DELETE("Delete"),
    NONE("Off");

    companion object {
        fun fromName(name: String?, fallback: SwipeAction): SwipeAction =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}

enum class MessageStatus {
    RECEIVED,
    PENDING,
    SENT,
    DELIVERED,
    FAILED
}

data class SmsMessage(
    val id: String,
    val threadKey: String,
    val address: String,
    val body: String,
    val timestamp: Long,
    val isIncoming: Boolean,
    val isRead: Boolean,
    val status: MessageStatus = if (isIncoming) MessageStatus.RECEIVED else MessageStatus.SENT,
    val subscriptionId: Int = -1,
    val isMms: Boolean = false,
    val mediaUri: String? = null,
    val dedupKey: String = "",
    val deletedAtMillis: Long? = null
)

data class Conversation(
    val threadKey: String,
    val address: String,
    val displayName: String,
    val photoUri: String? = null,
    val lastMessagePreview: String,
    val lastTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isSpam: Boolean = false,
    val spamReasons: List<String> = emptyList(),
    val isBlocked: Boolean = false,
    val isMmsLast: Boolean = false,
    val providerThreadId: Long = -1L,
    val hasIncomingMessage: Boolean = false,
    val lastIncomingPreview: String = "",
    val lastIncomingTimestamp: Long = 0L,
    val isMmsLastIncoming: Boolean = false,
    val isLastOutgoing: Boolean = false,
    val isArchived: Boolean = false
)

data class ContactInfo(
    val id: String,
    val displayName: String,
    val phoneNumber: String,
    val normalizedKey: String,
    val photoUri: String? = null
)

data class ContactProfile(
    val contactId: String? = null,
    val displayName: String,
    val primaryPhone: String,
    val phoneNumbers: List<Pair<String, String>> = emptyList(),
    val photoUri: String? = null,
    val birthday: String? = null,
    val emails: List<Pair<String, String>> = emptyList(),
    val organization: String? = null,
    val jobTitle: String? = null,
    val address: String? = null,
    val note: String? = null,
    val isSavedContact: Boolean = false,
    val lookupKey: String? = null
)

data class SimCardInfo(
    val subscriptionId: Int,
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
    val number: String? = null
)

data class SpamCheckResult(
    val isSuspicious: Boolean,
    val score: Int,
    val reasons: List<String>
)

data class ScheduledSms(
    val id: Long,
    val recipient: String,
    val displayName: String,
    val body: String,
    val scheduledAtMillis: Long,
    val subscriptionId: Int,
    val requireConfirmation: Boolean,
    val status: String
)

data class BlockedNumber(
    val normalizedKey: String,
    val displayNumber: String,
    val label: String?,
    val blockedAtMillis: Long
)

data class LumiSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val darkModeLevel: DarkModeLevel = DarkModeLevel.MEDIUM,
    val spamProtectorEnabled: Boolean = true,
    val autoBlockSpamEnabled: Boolean = true,
    val showSpamMessages: Boolean = true,
    val hideNotificationPreviews: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationRingtoneUri: String = "",
    val notificationRingtoneName: String = "ringtone file.mp3",
    val preferredSimId: Int = -1,
    val hasSeenDefaultSmsPrompt: Boolean = false,
    val userDeclinedDefaultSms: Boolean = false,
    val adaptiveRefreshEnabled: Boolean = true,
    val ecoThermalGuardEnabled: Boolean = true,
    val hasCompletedInitialSmsSync: Boolean = false,
    val lastSmsSyncTimestamp: Long = 0L,
    val usePhoneDefaultHeaderIcon: Boolean = false,
    val wallpaperId: String = AppWallpaper.DEFAULT.id,
    val chatWallpapers: Map<String, String> = emptyMap(),
    val swipeLeftAction: SwipeAction = SwipeAction.DELETE,
    val swipeRightAction: SwipeAction = SwipeAction.ARCHIVE
)

sealed interface LoadResult<out T> {
    data object Loading : LoadResult<Nothing>
    data class Success<T>(val data: T) : LoadResult<T>
    data class Error(val message: String) : LoadResult<Nothing>
}
