package com.example.sms

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.TelephonyManager
import com.example.LumiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Required quick-respond via SMS service for RoleManager.ROLE_SMS.
 * Triggered by Android's incoming call screen ("Reply with message").
 */
class HeadlessSmsSendService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != TelephonyManager.ACTION_RESPOND_VIA_MESSAGE) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val recipient = intent.data?.schemeSpecificPart
            ?.substringBefore('?')
            ?.trim()
            .orEmpty()
        val message = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty().trim()
        val app = applicationContext as? LumiApplication

        if (app != null && recipient.isNotEmpty() && message.isNotEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    app.container.messageRepository.sendSmsMessage(recipient, message)
                } finally {
                    stopSelf(startId)
                }
            }
        } else {
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }
}
