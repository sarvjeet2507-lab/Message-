package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.LumiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Official WAP_PUSH_DELIVER BroadcastReceiver required for RoleManager.ROLE_SMS (MMS).
 * Refreshes provider cache and informs the user when an MMS arrives.
 */
class MmsDeliverReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.WAP_PUSH_DELIVER_ACTION) return
        val app = context.applicationContext as? LumiApplication ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.messageRepository.syncFromTelephonyProvider()
                val settings = app.container.preferences.settings.first()
                if (settings.notificationsEnabled) {
                    NotificationHelper.showIncomingSmsNotification(
                        context = context,
                        address = "",
                        senderDisplayName = "MMS Message",
                        body = "New multimedia message received. Open Messages to view.",
                        timestamp = System.currentTimeMillis(),
                        photoUri = null,
                        hidePreview = settings.hideNotificationPreviews,
                        enableVibration = settings.vibrationEnabled,
                        isSpam = false
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
