package com.example.ui.viewmodel

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.AppContainer
import com.example.core.DisplayOptimizationStatus
import com.example.core.NetworkStatus
import com.example.core.PhoneIntelligenceResult
import com.example.core.PhoneNumberUtils
import com.example.data.model.BlockedNumber
import com.example.data.model.ContactInfo
import com.example.data.model.ContactProfile
import com.example.data.model.Conversation
import com.example.data.model.LumiSettings
import com.example.data.model.ScheduledSms
import com.example.data.model.SimCardInfo
import com.example.data.model.SmsMessage
import com.example.data.model.ThemeMode
import com.example.sms.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PermissionSnapshot(
    val isDefaultSmsApp: Boolean = false,
    val hasReadSms: Boolean = false,
    val hasSendSms: Boolean = false,
    val hasContacts: Boolean = false,
    val hasPhoneState: Boolean = false,
    val hasNotifications: Boolean = false,
    val hasTelephonyHardware: Boolean = true
)

class LumiViewModel(
    private val container: AppContainer,
    private val appContext: android.content.Context
) : ViewModel() {

    private val _permissions = MutableStateFlow(PermissionSnapshot())
    val permissions: StateFlow<PermissionSnapshot> = _permissions.asStateFlow()

    private val _contacts = MutableStateFlow<List<ContactInfo>>(emptyList())
    val contacts: StateFlow<List<ContactInfo>> = _contacts.asStateFlow()

    private val _contactsError = MutableStateFlow<String?>(null)
    val contactsError: StateFlow<String?> = _contactsError.asStateFlow()

    private val _simCards = MutableStateFlow<List<SimCardInfo>>(emptyList())
    val simCards: StateFlow<List<SimCardInfo>> = _simCards.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _showDefaultSmsPrompt = MutableStateFlow(false)
    val showDefaultSmsPrompt: StateFlow<Boolean> = _showDefaultSmsPrompt.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _isConversationsLoaded = MutableStateFlow(false)
    val isConversationsLoaded: StateFlow<Boolean> = _isConversationsLoaded.asStateFlow()

    val settings: StateFlow<LumiSettings> = container.preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LumiSettings()
    )

    val allConversations: StateFlow<List<Conversation>> = container.messageRepository
        .observeConversations(
            contactsFlow = _contacts,
            spamProtectorEnabledFlow = settings.map { it.spamProtectorEnabled }.distinctUntilChanged()
        )
        .onEach { _isConversationsLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val blockedNumbers: StateFlow<List<BlockedNumber>> = container.messageRepository
        .observeBlockedNumbers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val scheduledMessages: StateFlow<List<ScheduledSms>> = container.messageRepository
        .observeScheduledSms()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val recentlyDeleted: StateFlow<List<SmsMessage>> = container.messageRepository
        .observeRecentlyDeleted()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val displayStatus: StateFlow<DisplayOptimizationStatus> = container.refreshController.status

    val isKeystoreAvailable: Boolean
        get() = container.keystoreCrypto.isKeystoreAvailable()

    fun getNetworkStatus(): NetworkStatus = container.phoneIntelligence.currentNetworkStatus()

    suspend fun lookupPhoneIntelligence(
        rawAddress: String,
        savedContactName: String? = null,
        bodyForLinks: String? = null,
        forceRefresh: Boolean = false
    ): PhoneIntelligenceResult {
        return container.phoneIntelligence.lookup(
            rawAddress = rawAddress,
            savedContactName = savedContactName,
            bodyForLinks = bodyForLinks,
            forceRefresh = forceRefresh
        )
    }

    val inboxQuery = MutableStateFlow("")
    val chatsQuery = MutableStateFlow("")
    val contactsQuery = MutableStateFlow("")

    private var lastSmsSyncAtMillis: Long = 0L
    private var lastContactsLoadAtMillis: Long = 0L

    private var hasLoadedContactsThisSession: Boolean = false
    private var lastContactsPermissionGranted: Boolean = false
    private var initialSyncAttemptedThisSession: Boolean = false

    init {
        viewModelScope.launch {
            container.messageRepository.purgeExpiredDeletedMessages()
        }
        refreshSystemState(promptIfFirstLaunch = true, forceSync = false)
    }

    fun refreshSystemState(promptIfFirstLaunch: Boolean = false, forceSync: Boolean = false) {
        val snapshot = PermissionSnapshot(
            isDefaultSmsApp = container.roleManager.isDefaultSmsApp(),
            hasReadSms = container.smsEngine.hasReadSmsPermission(),
            hasSendSms = container.smsEngine.hasSendSmsPermission(),
            hasContacts = container.contactsRepository.hasContactsPermission(),
            hasPhoneState = container.smsEngine.hasPhoneStatePermission(),
            hasNotifications = NotificationHelper.hasNotificationPermission(appContext),
            hasTelephonyHardware = container.smsEngine.hasTelephonyHardware()
        )
        if (_permissions.value != snapshot) {
            _permissions.value = snapshot
        }

        // Load SIM cards off the Main thread so app open & resume never stall UI frames.
        viewModelScope.launch(Dispatchers.IO) {
            val cards = container.smsEngine.getActiveSimCards()
            if (_simCards.value != cards) {
                _simCards.value = cards
            }
        }

        val now = System.currentTimeMillis()
        if (forceSync) {
            viewModelScope.launch {
                container.messageRepository.purgeExpiredDeletedMessages(now)
            }
        }

        val contactsPermissionJustGranted = snapshot.hasContacts && !lastContactsPermissionGranted
        lastContactsPermissionGranted = snapshot.hasContacts
        if (snapshot.hasContacts && (forceSync || contactsPermissionJustGranted || !hasLoadedContactsThisSession)) {
            loadContacts()
        }

        // Never auto-reload old SMS history on every app open/resume.
        // Only run a one-time initial import on true first setup when the cache is empty.
        if (snapshot.hasReadSms) {
            if (forceSync) {
                syncSmsFromProvider(
                    markInitialComplete = true,
                    showSuccessMessage = true,
                    incrementalOnly = true
                )
            } else if (!initialSyncAttemptedThisSession) {
                initialSyncAttemptedThisSession = true
                viewModelScope.launch {
                    val current = container.preferences.settings.first()
                    if (current.hasCompletedInitialSmsSync) return@launch
                    val existingCount = container.messageRepository.getTotalMessageCount()
                    if (existingCount > 0) {
                        // Upgraded install already has local history: lock watermark immediately so old SMS never reload.
                        val latestTs = container.messageRepository.getLatestMessageTimestamp()
                            .coerceAtLeast(System.currentTimeMillis())
                        container.preferences.markInitialSmsSyncCompleted(true, latestTs)
                    } else {
                        syncSmsFromProvider(
                            markInitialComplete = true,
                            showSuccessMessage = false,
                            incrementalOnly = false
                        )
                    }
                }
            }
        }
        if (promptIfFirstLaunch && !snapshot.isDefaultSmsApp) {
            viewModelScope.launch {
                val current = container.preferences.settings.first()
                if (!current.hasSeenDefaultSmsPrompt) {
                    _showDefaultSmsPrompt.value = true
                }
            }
        }
    }

    fun openDefaultSmsPrompt() {
        _showDefaultSmsPrompt.value = true
    }

    fun dismissDefaultSmsPrompt(declined: Boolean) {
        _showDefaultSmsPrompt.value = false
        viewModelScope.launch {
            container.preferences.markDefaultSmsPromptSeen(declined)
            if (declined && !container.roleManager.isDefaultSmsApp()) {
                _events.emit("Messaging features limited until Messages is set as default.")
            }
        }
    }

    fun createDefaultSmsRoleIntent(): Intent? = container.roleManager.createRequestRoleIntent()

    fun loadContacts() {
        viewModelScope.launch {
            val result = container.contactsRepository.loadDeviceContacts()
            result.onSuccess { list ->
                if (_contacts.value != list) {
                    _contacts.value = list
                }
                _contactsError.value = null
                hasLoadedContactsThisSession = true
                lastContactsLoadAtMillis = System.currentTimeMillis()
            }.onFailure { err ->
                _contactsError.value = err.message ?: "Could not load contacts."
            }
        }
    }

    fun syncSmsFromProvider(
        markInitialComplete: Boolean = true,
        showSuccessMessage: Boolean = false,
        incrementalOnly: Boolean = true
    ) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val current = container.preferences.settings.first()
                val sinceTimestamp = if (incrementalOnly) current.lastSmsSyncTimestamp else 0L
                val syncStartedAt = System.currentTimeMillis()
                val result = container.messageRepository.syncFromTelephonyProvider(sinceTimestamp = sinceTimestamp)
                result.onSuccess { addedCount ->
                    lastSmsSyncAtMillis = syncStartedAt
                    val latestTs = withContext(Dispatchers.IO) {
                        container.messageRepository.getLatestMessageTimestamp()
                    }.coerceAtLeast(syncStartedAt)
                    if (markInitialComplete) {
                        container.preferences.markInitialSmsSyncCompleted(true, latestTs)
                    } else {
                        container.preferences.setLastSmsSyncTimestamp(latestTs)
                    }
                    if (current.spamProtectorEnabled && current.autoBlockSpamEnabled) {
                        autoBlockExistingSpam(silent = true)
                    }
                    if (showSuccessMessage) {
                        val msg = if (addedCount > 0) {
                            "Synced $addedCount new message(s) from device."
                        } else {
                            "Messages are already up to date."
                        }
                        _events.emit(msg)
                    }
                }.onFailure { err ->
                    _events.emit(err.message ?: "Unable to read SMS history.")
                }
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun observeThread(address: String) =
        container.messageRepository.observeMessagesForThread(PhoneNumberUtils.normalizeKey(address))

    fun resolveDisplayName(address: String): String {
        val key = PhoneNumberUtils.normalizeKey(address)
        return _contacts.value.firstOrNull { it.normalizedKey == key }?.displayName ?: address
    }

    fun resolveContact(address: String): ContactInfo? {
        val key = PhoneNumberUtils.normalizeKey(address)
        return _contacts.value.firstOrNull { it.normalizedKey == key }
    }

    suspend fun loadContactProfile(address: String): com.example.data.model.ContactProfile {
        return container.contactsRepository.loadFullContactProfile(
            address = address,
            fallbackContact = resolveContact(address)
        )
    }

    fun markThreadRead(address: String) {
        viewModelScope.launch {
            NotificationHelper.cancelThreadNotification(appContext, address)
            container.messageRepository.markConversationRead(
                threadKey = PhoneNumberUtils.normalizeKey(address),
                address = address
            )
        }
    }

    fun sendSms(
        recipient: String,
        body: String,
        subscriptionId: Int = settings.value.preferredSimId,
        onResult: (Result<SmsMessage>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = container.messageRepository.sendSmsMessage(recipient, body, subscriptionId)
            result.onFailure { err ->
                _events.emit(err.message ?: "Failed to send SMS.")
            }
            onResult(result)
        }
    }

    fun sendToMultipleRecipients(
        recipients: List<String>,
        body: String,
        subscriptionId: Int = settings.value.preferredSimId,
        onComplete: (Int, Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            var successCount = 0
            var failCount = 0
            recipients.distinctBy { PhoneNumberUtils.normalizeKey(it) }.forEach { addr ->
                val result = container.messageRepository.sendSmsMessage(addr, body, subscriptionId)
                if (result.isSuccess) successCount++ else failCount++
            }
            if (failCount > 0) {
                _events.emit("Sent to $successCount recipient(s); $failCount failed.")
            } else {
                _events.emit("Message sent to $successCount recipient(s).")
            }
            onComplete(successCount, failCount)
        }
    }

    fun createMmsHandoffIntent(recipients: List<String>, body: String, mediaUri: Uri): Intent =
        container.smsEngine.createMmsHandoffIntent(recipients, body, mediaUri)

    fun saveVoiceAudioMessage(
        recipient: String,
        mediaUri: Uri,
        durationMillis: Long,
        subscriptionId: Int = settings.value.preferredSimId,
        onSaved: (SmsMessage) -> Unit = {}
    ) {
        viewModelScope.launch {
            val saved = container.messageRepository.saveVoiceAudioMessage(
                recipient = recipient,
                mediaUri = mediaUri.toString(),
                durationMillis = durationMillis,
                subscriptionId = subscriptionId
            )
            onSaved(saved)
        }
    }

    fun saveOutgoingMmsMessage(
        recipient: String,
        mediaUri: Uri,
        caption: String,
        subscriptionId: Int = settings.value.preferredSimId,
        onSaved: (SmsMessage) -> Unit = {}
    ) {
        viewModelScope.launch {
            val saved = container.messageRepository.saveOutgoingMmsMessage(
                recipient = recipient,
                mediaUri = mediaUri.toString(),
                caption = caption,
                subscriptionId = subscriptionId
            )
            onSaved(saved)
        }
    }

    fun createDialIntent(phoneNumber: String): Intent? {
        val sanitized = PhoneNumberUtils.sanitizeForDialer(phoneNumber)
        if (sanitized.isBlank()) return null
        return Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
    }

    fun togglePin(threadKey: String) {
        viewModelScope.launch {
            container.messageRepository.togglePin(threadKey)
        }
    }

    fun setArchived(threadKey: String, archived: Boolean) {
        viewModelScope.launch {
            container.messageRepository.setArchived(threadKey, archived)
            _events.emit(if (archived) "Moved to Archived." else "Restored from Archived.")
        }
    }

    fun toggleArchive(threadKey: String) {
        viewModelScope.launch {
            val nowArchived = container.messageRepository.toggleArchive(threadKey)
            _events.emit(if (nowArchived) "Moved to Archived." else "Restored from Archived.")
        }
    }

    fun setSpam(threadKey: String, isSpam: Boolean, reasons: List<String> = emptyList()) {
        viewModelScope.launch {
            container.messageRepository.setSpamStatus(threadKey, isSpam, reasons)
            _events.emit(if (isSpam) "Moved to Spam folder." else "Restored from Spam.")
        }
    }

    fun blockNumber(number: String, label: String? = null) {
        viewModelScope.launch {
            container.messageRepository.blockNumber(number, label)
                .onSuccess { _events.emit("Blocked $number") }
                .onFailure { _events.emit(it.message ?: "Invalid phone number.") }
        }
    }

    fun unblockNumber(normalizedKey: String) {
        viewModelScope.launch {
            container.messageRepository.unblockNumber(normalizedKey)
            _events.emit("Number unblocked.")
        }
    }

    fun deleteMessage(dedupKey: String) {
        viewModelScope.launch {
            container.messageRepository.moveMessageToRecentlyDeleted(dedupKey)
            _events.emit("Moved to Recently Deleted (kept for 60 days).")
        }
    }

    fun deleteConversation(threadKey: String) {
        viewModelScope.launch {
            container.messageRepository.moveConversationToRecentlyDeleted(threadKey)
            _events.emit("Conversation moved to Recently Deleted (kept for 60 days).")
        }
    }

    fun deleteMessages(dedupKeys: Collection<String>) {
        if (dedupKeys.isEmpty()) return
        viewModelScope.launch {
            dedupKeys.forEach { key ->
                container.messageRepository.moveMessageToRecentlyDeleted(key)
            }
            _events.emit("${dedupKeys.size} message(s) moved to Recently Deleted.")
        }
    }

    fun deleteConversations(threadKeys: Collection<String>) {
        if (threadKeys.isEmpty()) return
        viewModelScope.launch {
            threadKeys.forEach { key ->
                container.messageRepository.moveConversationToRecentlyDeleted(key)
            }
            _events.emit("${threadKeys.size} conversation(s) moved to Recently Deleted.")
        }
    }

    fun restoreDeletedMessage(dedupKey: String) {
        viewModelScope.launch {
            container.messageRepository.restoreDeletedMessage(dedupKey)
            _events.emit("Message restored.")
        }
    }

    fun permanentlyDeleteMessage(dedupKey: String) {
        viewModelScope.launch {
            container.messageRepository.permanentlyDeleteMessage(dedupKey)
            _events.emit("Message permanently deleted.")
        }
    }

    fun emptyRecentlyDeleted() {
        viewModelScope.launch {
            container.messageRepository.emptyRecentlyDeleted()
            _events.emit("Recently Deleted cleared.")
        }
    }

    fun scheduleSms(
        recipient: String,
        body: String,
        scheduledAtMillis: Long,
        subscriptionId: Int = settings.value.preferredSimId,
        requireConfirmation: Boolean = true,
        onResult: (Result<ScheduledSms>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val displayName = resolveDisplayName(recipient)
            val result = container.messageRepository.scheduleSms(
                recipient = recipient,
                displayName = displayName,
                body = body,
                scheduledAtMillis = scheduledAtMillis,
                subscriptionId = subscriptionId,
                requireConfirmation = requireConfirmation
            )
            result.onSuccess {
                _events.emit("Scheduled SMS saved locally.")
            }.onFailure {
                _events.emit(it.message ?: "Could not schedule SMS.")
            }
            onResult(result)
        }
    }

    fun cancelScheduledSms(id: Long) {
        viewModelScope.launch {
            container.messageRepository.cancelScheduledSms(id)
            _events.emit("Scheduled message canceled.")
        }
    }

    fun sendScheduledNow(id: Long) {
        viewModelScope.launch {
            container.messageRepository.executeScheduledSms(id)
                .onSuccess { _events.emit("Scheduled SMS sent.") }
                .onFailure { _events.emit(it.message ?: "Failed to send scheduled SMS.") }
        }
    }

    // Settings updates
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.preferences.setThemeMode(mode) }
    }

    fun setDarkModeLevel(level: com.example.data.model.DarkModeLevel) {
        viewModelScope.launch { container.preferences.setDarkModeLevel(level) }
    }

    fun setSpamProtectorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferences.setSpamProtectorEnabled(enabled)
            if (enabled && settings.value.autoBlockSpamEnabled) {
                autoBlockExistingSpam(silent = true)
            }
        }
    }

    fun setAutoBlockSpamEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferences.setAutoBlockSpamEnabled(enabled)
            if (enabled) {
                val blockedCount = autoBlockExistingSpam(silent = true)
                if (blockedCount > 0) {
                    _events.emit("Auto-blocked $blockedCount detected spam sender(s).")
                } else {
                    _events.emit("Auto-block enabled for detected spam.")
                }
            }
        }
    }

    private suspend fun autoBlockExistingSpam(silent: Boolean = false): Int {
        val spamThreads = allConversations.value.filter { it.isSpam && !it.isBlocked }
        var count = 0
        for (conv in spamThreads) {
            // Never auto-block saved contacts
            if (conv.displayName != conv.address) continue
            val res = container.messageRepository.blockNumber(
                rawNumber = conv.address,
                label = "Auto-blocked Spam"
            )
            if (res.isSuccess) count++
        }
        if (!silent && count > 0) {
            _events.emit("Auto-blocked $count spam sender(s).")
        }
        return count
    }

    fun setShowSpamMessages(show: Boolean) {
        viewModelScope.launch { container.preferences.setShowSpamMessages(show) }
    }

    fun setHideNotificationPreviews(hidden: Boolean) {
        viewModelScope.launch { container.preferences.setHideNotificationPreviews(hidden) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setNotificationsEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setVibrationEnabled(enabled) }
    }

    fun setNotificationRingtone(uri: String, displayName: String) {
        viewModelScope.launch {
            container.preferences.setNotificationRingtone(uri, displayName)
            NotificationHelper.ensureSmsChannelForRingtone(
                context = appContext,
                enableVibration = settings.value.vibrationEnabled,
                ringtoneUriPref = uri
            )
            _events.emit("Notification ringtone set: $displayName")
        }
    }

    fun setPreferredSimId(subId: Int) {
        viewModelScope.launch { container.preferences.setPreferredSimId(subId) }
    }

    fun setAdaptiveRefreshEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setAdaptiveRefreshEnabled(enabled) }
    }

    fun setEcoThermalGuardEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setEcoThermalGuardEnabled(enabled) }
    }

    fun setUsePhoneDefaultHeaderIcon(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setUsePhoneDefaultHeaderIcon(enabled) }
    }

    fun setSwipeLeftAction(action: com.example.data.model.SwipeAction) {
        viewModelScope.launch { container.preferences.setSwipeLeftAction(action) }
    }

    fun setSwipeRightAction(action: com.example.data.model.SwipeAction) {
        viewModelScope.launch { container.preferences.setSwipeRightAction(action) }
    }

    fun setWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            container.preferences.setWallpaper(wallpaperId)
            val label = com.example.data.model.AppWallpaper.fromId(wallpaperId).title
            _events.emit("Wallpaper applied: $label")
        }
    }

    fun setChatWallpaper(threadKey: String, wallpaperId: String?) {
        viewModelScope.launch {
            container.preferences.setChatWallpaper(threadKey, wallpaperId)
            if (wallpaperId.isNullOrBlank() || wallpaperId == com.example.data.model.AppWallpaper.DEFAULT.id) {
                _events.emit("Chat wallpaper reset to app default.")
            } else {
                val label = com.example.data.model.AppWallpaper.fromId(wallpaperId).title
                _events.emit("Chat wallpaper set: $label")
            }
        }
    }

    fun createEditContactIntent(profile: ContactProfile): Intent {
        val numericId = profile.contactId?.toLongOrNull()
        return if (profile.isSavedContact && numericId != null) {
            val contactUri = if (!profile.lookupKey.isNullOrBlank()) {
                android.provider.ContactsContract.Contacts.getLookupUri(numericId, profile.lookupKey)
            } else {
                android.content.ContentUris.withAppendedId(
                    android.provider.ContactsContract.Contacts.CONTENT_URI,
                    numericId
                )
            }
            Intent(Intent.ACTION_EDIT).apply {
                setDataAndType(contactUri, android.provider.ContactsContract.Contacts.CONTENT_ITEM_TYPE)
                putExtra("finishActivityOnSaveCompleted", true)
            }
        } else {
            Intent(android.provider.ContactsContract.Intents.Insert.ACTION).apply {
                type = android.provider.ContactsContract.RawContacts.CONTENT_TYPE
                putExtra(android.provider.ContactsContract.Intents.Insert.PHONE, profile.primaryPhone)
                if (profile.displayName != profile.primaryPhone) {
                    putExtra(android.provider.ContactsContract.Intents.Insert.NAME, profile.displayName)
                }
                putExtra("finishActivityOnSaveCompleted", true)
            }
        }
    }

    companion object {
        private const val SMS_SYNC_COOLDOWN_MS = 15_000L
        private const val CONTACTS_COOLDOWN_MS = 30_000L
    }

    fun exportBackup(uri: Uri, encrypt: Boolean) {
        viewModelScope.launch {
            container.backupManager.exportToUri(uri, encrypt)
                .onSuccess { summary ->
                    val modeLabel = if (summary.wasEncrypted) "encrypted" else "plain JSON"
                    _events.emit(
                        "Exported ${summary.messagesProcessed} messages & ${summary.blockedCount} blocked numbers ($modeLabel)."
                    )
                }
                .onFailure { err ->
                    _events.emit(err.message ?: "Backup export failed.")
                }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            container.backupManager.importFromUri(uri)
                .onSuccess { summary ->
                    _events.emit(
                        "Imported ${summary.newMessagesAdded} new message(s) (duplicates skipped, history preserved)."
                    )
                }
                .onFailure { err ->
                    _events.emit(err.message ?: "Backup import failed.")
                }
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch { _events.emit(message) }
    }

    class Factory(
        private val container: AppContainer,
        private val appContext: android.content.Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LumiViewModel(container, appContext) as T
        }
    }
}
