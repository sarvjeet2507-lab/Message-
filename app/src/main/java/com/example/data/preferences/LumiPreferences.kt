package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppWallpaper
import com.example.data.model.DarkModeLevel
import com.example.data.model.LumiSettings
import com.example.data.model.SwipeAction
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.lumiDataStore: DataStore<Preferences> by preferencesDataStore(name = "lumi_settings")

class LumiPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DARK_MODE_LEVEL = stringPreferencesKey("dark_mode_level")
        val SPAM_PROTECTOR_ENABLED = booleanPreferencesKey("spam_protector_enabled")
        val AUTO_BLOCK_SPAM_ENABLED = booleanPreferencesKey("auto_block_spam_enabled")
        val SHOW_SPAM_MESSAGES = booleanPreferencesKey("show_spam_messages")
        val HIDE_NOTIFICATION_PREVIEWS = booleanPreferencesKey("hide_notification_previews")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val NOTIFICATION_RINGTONE_URI = stringPreferencesKey("notification_ringtone_uri")
        val NOTIFICATION_RINGTONE_NAME = stringPreferencesKey("notification_ringtone_name")
        val PREFERRED_SIM_ID = intPreferencesKey("preferred_sim_id")
        val HAS_SEEN_DEFAULT_PROMPT = booleanPreferencesKey("has_seen_default_prompt")
        val USER_DECLINED_DEFAULT_SMS = booleanPreferencesKey("user_declined_default_sms")
        val ADAPTIVE_REFRESH_ENABLED = booleanPreferencesKey("adaptive_refresh_enabled")
        val ECO_THERMAL_GUARD_ENABLED = booleanPreferencesKey("eco_thermal_guard_enabled")
        val HAS_COMPLETED_INITIAL_SMS_SYNC = booleanPreferencesKey("has_completed_initial_sms_sync")
        val LAST_SMS_SYNC_TIMESTAMP = longPreferencesKey("last_sms_sync_timestamp")
        val USE_PHONE_DEFAULT_HEADER_ICON = booleanPreferencesKey("use_phone_default_header_icon")
        val SELECTED_WALLPAPER_ID = stringPreferencesKey("selected_wallpaper_id")
        val CHAT_WALLPAPERS_JSON = stringPreferencesKey("chat_wallpapers_json")
        val SWIPE_LEFT_ACTION = stringPreferencesKey("swipe_left_action")
        val SWIPE_RIGHT_ACTION = stringPreferencesKey("swipe_right_action")
    }

    val settings: Flow<LumiSettings> = context.lumiDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        val darkLevel = DarkModeLevel.fromName(prefs[Keys.DARK_MODE_LEVEL])
        LumiSettings(
            themeMode = themeMode,
            darkModeLevel = darkLevel,
            spamProtectorEnabled = prefs[Keys.SPAM_PROTECTOR_ENABLED] ?: true,
            autoBlockSpamEnabled = prefs[Keys.AUTO_BLOCK_SPAM_ENABLED] ?: true,
            showSpamMessages = prefs[Keys.SHOW_SPAM_MESSAGES] ?: true,
            hideNotificationPreviews = prefs[Keys.HIDE_NOTIFICATION_PREVIEWS] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            notificationRingtoneUri = prefs[Keys.NOTIFICATION_RINGTONE_URI] ?: "",
            notificationRingtoneName = prefs[Keys.NOTIFICATION_RINGTONE_NAME] ?: "ringtone file.mp3",
            preferredSimId = prefs[Keys.PREFERRED_SIM_ID] ?: -1,
            hasSeenDefaultSmsPrompt = prefs[Keys.HAS_SEEN_DEFAULT_PROMPT] ?: false,
            userDeclinedDefaultSms = prefs[Keys.USER_DECLINED_DEFAULT_SMS] ?: false,
            adaptiveRefreshEnabled = prefs[Keys.ADAPTIVE_REFRESH_ENABLED] ?: true,
            ecoThermalGuardEnabled = prefs[Keys.ECO_THERMAL_GUARD_ENABLED] ?: true,
            hasCompletedInitialSmsSync = prefs[Keys.HAS_COMPLETED_INITIAL_SMS_SYNC] ?: false,
            lastSmsSyncTimestamp = prefs[Keys.LAST_SMS_SYNC_TIMESTAMP] ?: 0L,
            usePhoneDefaultHeaderIcon = prefs[Keys.USE_PHONE_DEFAULT_HEADER_ICON] ?: false,
            wallpaperId = prefs[Keys.SELECTED_WALLPAPER_ID] ?: AppWallpaper.DEFAULT.id,
            chatWallpapers = decodeChatWallpapers(prefs[Keys.CHAT_WALLPAPERS_JSON]),
            swipeLeftAction = SwipeAction.fromName(prefs[Keys.SWIPE_LEFT_ACTION], SwipeAction.DELETE),
            swipeRightAction = SwipeAction.fromName(prefs[Keys.SWIPE_RIGHT_ACTION], SwipeAction.ARCHIVE)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.lumiDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDarkModeLevel(level: DarkModeLevel) {
        context.lumiDataStore.edit { it[Keys.DARK_MODE_LEVEL] = level.name }
    }

    suspend fun setSpamProtectorEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.SPAM_PROTECTOR_ENABLED] = enabled }
    }

    suspend fun setAutoBlockSpamEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.AUTO_BLOCK_SPAM_ENABLED] = enabled }
    }

    suspend fun setShowSpamMessages(show: Boolean) {
        context.lumiDataStore.edit { it[Keys.SHOW_SPAM_MESSAGES] = show }
    }

    suspend fun setHideNotificationPreviews(hidden: Boolean) {
        context.lumiDataStore.edit { it[Keys.HIDE_NOTIFICATION_PREVIEWS] = hidden }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setNotificationRingtone(uri: String, displayName: String) {
        context.lumiDataStore.edit {
            it[Keys.NOTIFICATION_RINGTONE_URI] = uri
            it[Keys.NOTIFICATION_RINGTONE_NAME] = displayName.ifBlank { "ringtone file.mp3" }
        }
    }

    suspend fun setPreferredSimId(subId: Int) {
        context.lumiDataStore.edit { it[Keys.PREFERRED_SIM_ID] = subId }
    }

    suspend fun markDefaultSmsPromptSeen(declined: Boolean) {
        context.lumiDataStore.edit {
            it[Keys.HAS_SEEN_DEFAULT_PROMPT] = true
            it[Keys.USER_DECLINED_DEFAULT_SMS] = declined
        }
    }

    suspend fun setAdaptiveRefreshEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.ADAPTIVE_REFRESH_ENABLED] = enabled }
    }

    suspend fun setEcoThermalGuardEnabled(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.ECO_THERMAL_GUARD_ENABLED] = enabled }
    }

    suspend fun markInitialSmsSyncCompleted(completed: Boolean = true, syncTimestampMillis: Long = System.currentTimeMillis()) {
        context.lumiDataStore.edit {
            it[Keys.HAS_COMPLETED_INITIAL_SMS_SYNC] = completed
            if (syncTimestampMillis > 0L) {
                val prev = it[Keys.LAST_SMS_SYNC_TIMESTAMP] ?: 0L
                if (syncTimestampMillis > prev) {
                    it[Keys.LAST_SMS_SYNC_TIMESTAMP] = syncTimestampMillis
                }
            }
        }
    }

    suspend fun setLastSmsSyncTimestamp(timestampMillis: Long) {
        context.lumiDataStore.edit {
            val prev = it[Keys.LAST_SMS_SYNC_TIMESTAMP] ?: 0L
            if (timestampMillis > prev) {
                it[Keys.LAST_SMS_SYNC_TIMESTAMP] = timestampMillis
            }
        }
    }

    suspend fun setUsePhoneDefaultHeaderIcon(enabled: Boolean) {
        context.lumiDataStore.edit { it[Keys.USE_PHONE_DEFAULT_HEADER_ICON] = enabled }
    }

    suspend fun setWallpaper(wallpaperId: String) {
        context.lumiDataStore.edit { it[Keys.SELECTED_WALLPAPER_ID] = wallpaperId }
    }

    suspend fun setChatWallpaper(threadKey: String, wallpaperId: String?) {
        if (threadKey.isBlank()) return
        context.lumiDataStore.edit { prefs ->
            val current = decodeChatWallpapers(prefs[Keys.CHAT_WALLPAPERS_JSON]).toMutableMap()
            if (wallpaperId.isNullOrBlank() || wallpaperId == AppWallpaper.DEFAULT.id) {
                current.remove(threadKey)
            } else {
                current[threadKey] = wallpaperId
            }
            prefs[Keys.CHAT_WALLPAPERS_JSON] = encodeChatWallpapers(current)
        }
    }

    suspend fun setSwipeLeftAction(action: SwipeAction) {
        context.lumiDataStore.edit { it[Keys.SWIPE_LEFT_ACTION] = action.name }
    }

    suspend fun setSwipeRightAction(action: SwipeAction) {
        context.lumiDataStore.edit { it[Keys.SWIPE_RIGHT_ACTION] = action.name }
    }

    private fun decodeChatWallpapers(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = LinkedHashMap<String, String>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k)
                if (k.isNotBlank() && v.isNotBlank()) result[k] = v
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeChatWallpapers(map: Map<String, String>): String {
        val obj = JSONObject()
        for ((k, v) in map) {
            obj.put(k, v)
        }
        return obj.toString()
    }
}
