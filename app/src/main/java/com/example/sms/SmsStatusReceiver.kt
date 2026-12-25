package com.example.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.LumiApplication
import com.example.data.model.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsStatusReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val dedupKey = intent.getStringExtra(EXTRA_DEDUP_KEY) ?: return
        val app = context.applicationContext as? LumiApplication ?: return
        val newStatus = when (intent.action) {
            ACTION_SMS_SENT -> {
                if (resultCode == Activity.RESULT_OK) MessageStatus.SENT else MessageStatus.FAILED
            }
            ACTION_SMS_DELIVERED -> {
                if (resultCode == Activity.RESULT_OK) MessageStatus.DELIVERED else MessageStatus.SENT
            }
            else -> return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.messageRepository.updateMessageStatus(dedupKey, newStatus)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SMS_SENT = "com.example.sms.ACTION_SMS_SENT"
        const val ACTION_SMS_DELIVERED = "com.example.sms.ACTION_SMS_DELIVERED"
        const val EXTRA_DEDUP_KEY = "extra_dedup_key"
    }
}
