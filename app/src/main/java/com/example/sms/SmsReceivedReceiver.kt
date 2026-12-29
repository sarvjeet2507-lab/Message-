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
 * Fallback receiver when LUMI is not the default SMS app (read-only refresh without
 * duplicating writes to Telephony provider).
 */
class SmsReceivedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val app = context.applicationContext as? LumiApplication ?: return
        if (app.container.roleManager.isDefaultSmsApp()) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return
        val sender = messages.firstOrNull()?.displayOriginatingAddress ?: return
        val fullBody = messages.joinToString(separator = "") { it.displayMessageBody.orEmpty() }
        val timestamp = messages.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
        val subId = intent.getIntExtra("subscription", -1)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val settings = container.preferences.settings.first()
                val blocked = container.messageRepository.isBlocked(sender)
                val contacts = container.contactsRepository.loadDeviceContacts().getOrDefault(emptyList())
                val threadKey = PhoneNumberUtils.normalizeKey(sender)
                val isKnown = contacts.any { it.normalizedKey == threadKey }

                val spamResult = if (settings.spamProtectorEnabled) {
                    container.spamDetector.analyze(sender, fullBody, isKnown)
                } else {
                    null
                }

                container.messageRepository.saveIncomingMessage(
                    address = sender,
                    body = fullBody,
                    timestamp = timestamp,
                    subscriptionId = subId,
                    writeToProvider = false
                )

                if (spamResult?.isSuspicious == true) {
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
            } finally {
                pendingResult.finish()
            }
        }
    }
}
