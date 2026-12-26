package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.example.LumiApplication
import com.example.core.PhoneNumberUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Local non-exported receiver handling quick actions ("Mark as read" and inline "Reply")
 * directly from lock screen and home screen message notifications.
 */
class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val address = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_ADDRESS)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return
        val app = context.applicationContext as? LumiApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val threadKey = PhoneNumberUtils.normalizeKey(address)
                when (action) {
                    ACTION_MARK_READ -> {
                        app.container.messageRepository.markConversationRead(
                            threadKey = threadKey,
                            address = address
                        )
                        NotificationHelper.cancelThreadNotification(context, address)
                    }

                    ACTION_REPLY -> {
                        val replyText = RemoteInput.getResultsFromIntent(intent)
                            ?.getCharSequence(KEY_TEXT_REPLY)
                            ?.toString()
                            ?.trim()
                        if (!replyText.isNullOrBlank()) {
                            val result = app.container.messageRepository.sendSmsMessage(
                                recipient = address,
                                body = replyText
                            )
                            if (result.isSuccess) {
                                app.container.messageRepository.markConversationRead(
                                    threadKey = threadKey,
                                    address = address
                                )
                                NotificationHelper.cancelThreadNotification(context, address)
                            } else {
                                NotificationHelper.showReplyFailedNotification(
                                    context = context,
                                    address = address,
                                    errorText = result.exceptionOrNull()?.message
                                        ?: "Open Messages to send reply."
                                )
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_READ = "com.example.sms.ACTION_MARK_READ"
        const val ACTION_REPLY = "com.example.sms.ACTION_REPLY"
        const val KEY_TEXT_REPLY = "key_text_reply"
    }
}
