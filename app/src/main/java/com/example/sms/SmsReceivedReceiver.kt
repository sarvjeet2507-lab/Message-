package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.LumiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.messageRepository.syncFromTelephonyProvider()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
