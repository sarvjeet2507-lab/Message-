package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.LumiApplication
import com.example.core.PhoneNumberUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Official SMS_DELIVER BroadcastReceiver required when LUMI holds RoleManager.ROLE_SMS.
 * Writes incoming SMS to Android's Telephony provider, checks local block list and spam rules,
 * and posts a privacy-respecting notification.
 */
class SmsDeliverReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? LumiApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        val sender = messages.firstOrNull()?.displayOriginatingAddress ?: return pendingResult.finish()
        val fullBody = messages.joinToString(separator = "") { it.displayMessageBody.orEmpty() }
        val timestamp = messages.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
        val subId = intent.getIntExtra("subscription", -1)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val settings = container.preferences.settings.first()
                val blocked = container.messageRepository.isBlocked(sender)
                val contacts = container.contactsRepository.loadDeviceContacts().getOrDefault(emptyList())
                val isKnown = contacts.any { it.normalizedKey == PhoneNumberUtils.normalizeKey(sender) }

                val spamResult = if (settings.spamProtectorEnabled) {
                    container.spamDetector.analyze(sender, fullBody, isKnown)
                } else {
                    null
                }

                // Store message even if blocked/spam so user can inspect blocked/spam tabs,
                // never silently dropping user data.
                container.messageRepository.saveIncomingMessage(
                    address = sender,
                    body = fullBody,
                    timestamp = timestamp,
                    subscriptionId = subId,
                    writeToProvider = true
                )

                val threadKey = PhoneNumberUtils.normalizeKey(sender)
                val isDetectedSpam = spamResult?.isSuspicious == true
                if (spamResult != null && isDetectedSpam) {
                    container.messageRepository.setSpamStatus(
                        threadKey = threadKey,
                        isSpam = true,
                        reasons = spamResult.reasons
                    )
                    if (settings.autoBlockSpamEnabled && !blocked) {
                        container.messageRepository.blockNumber(
                            rawNumber = sender,
                            label = "Auto-blocked Spam"
                        )
                    }
                }

                val isBlockedNow = blocked || (isDetectedSpam && settings.autoBlockSpamEnabled)
                if (!isBlockedNow && settings.notificationsEnabled) {
                    val matchedContact = contacts.firstOrNull { it.normalizedKey == threadKey }
                    val displayName = matchedContact?.displayName ?: sender
                    NotificationHelper.showIncomingSmsNotification(
                        context = context,
                        address = sender,
                        senderDisplayName = displayName,
                        body = fullBody,
                        timestamp = timestamp,
                        photoUri = matchedContact?.photoUri,
                        hidePreview = settings.hideNotificationPreviews,
                        enableVibration = settings.vibrationEnabled,
                        isSpam = isDetectedSpam,
                        ringtoneUri = settings.notificationRingtoneUri
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
