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

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    DEFAULT("Default"),
    NATURE("Nature"),
    SPACE("Space"),
    BEACH("Beaches"),
    OCEAN("Oceans"),
    ANIME("Anime")
}

enum class AppWallpaper(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory
) {
    DEFAULT(
        id = "default",
        title = "Pure Glass / Ultra-Dark",
        subtitle = "Soft white in Light • True black in Dark",
        category = WallpaperCategory.DEFAULT
    ),
    NATURE_ALPINE(
        id = "nature_alpine",
        title = "Alpine Sunrise",
        subtitle = "Nature • 8K Ultra HD Art",
        category = WallpaperCategory.NATURE
    ),
    SPACE_NEBULA(
        id = "space_nebula",
        title = "Cosmic Nebula",
        subtitle = "Space • 8K Ultra HD Art",
        category = WallpaperCategory.SPACE
    ),
    BEACH_LAGOON(
        id = "beach_lagoon",
        title = "Tropical Lagoon",
        subtitle = "Beaches • 8K Ultra HD Art",
        category = WallpaperCategory.BEACH
    ),
    OCEAN_WAVES(
        id = "ocean_waves",
        title = "Sapphire Waves",
        subtitle = "Oceans • 8K Ultra HD Art",
        category = WallpaperCategory.OCEAN
    ),
    ANIME_INFINITE(
        id = "anime_infinite",
        title = "Infinite Sorcerer",
        subtitle = "Anime • 8K Ultra HD Art",
        category = WallpaperCategory.ANIME
    ),
    ANIME_SHADOW(
        id = "anime_shadow",
        title = "Shadow Sovereign",
        subtitle = "Anime • 8K Ultra HD Art",
        category = WallpaperCategory.ANIME
    );

    companion object {
        fun fromId(id: String?): AppWallpaper =
            entries.firstOrNull { it.id == id } ?: DEFAULT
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
    val isLastOutgoing: Boolean = false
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
    val isSavedContact: Boolean = false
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
    val spamProtectorEnabled: Boolean = true,
    val hideNotificationPreviews: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val preferredSimId: Int = -1,
    val hasSeenDefaultSmsPrompt: Boolean = false,
    val userDeclinedDefaultSms: Boolean = false,
    val adaptiveRefreshEnabled: Boolean = true,
    val ecoThermalGuardEnabled: Boolean = true,
    val hasCompletedInitialSmsSync: Boolean = false,
    val lastSmsSyncTimestamp: Long = 0L,
    val usePhoneDefaultHeaderIcon: Boolean = false,
    val wallpaperId: String = AppWallpaper.DEFAULT.id
)

sealed interface LoadResult<out T> {
    data object Loading : LoadResult<Nothing>
    data class Success<T>(val data: T) : LoadResult<T>
    data class Error(val message: String) : LoadResult<Nothing>
}
