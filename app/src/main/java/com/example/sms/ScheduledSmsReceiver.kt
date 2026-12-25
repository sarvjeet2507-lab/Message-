package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.LumiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Handles locally scheduled SMS alarms.
 * Because Android restricts silent background sending / exact alarms under Doze mode,
 * this defaults to posting a confirmation notification with a one-tap "Send now" action.
 */
class ScheduledSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduledId = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULED_ID, -1L)
        if (scheduledId <= 0L) return
        val app = context.applicationContext as? LumiApplication ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val item = app.container.database.lumiDao().getScheduledSmsById(scheduledId) ?: return@launch
                val settings = app.container.preferences.settings.first()

                when (intent.action) {
                    ACTION_CONFIRM_SEND_SCHEDULED -> {
                        app.container.messageRepository.executeScheduledSms(scheduledId)
                    }
                    ACTION_TRIGGER_SCHEDULED -> {
                        if (item.requireConfirmation || !app.container.roleManager.isDefaultSmsApp()) {
                            app.container.database.lumiDao()
                                .updateScheduledStatus(scheduledId, "AWAITING_CONFIRMATION")
                            NotificationHelper.showScheduledConfirmationNotification(
                                context = context,
                                scheduledId = scheduledId,
                                recipient = item.displayName,
                                body = item.body,
                                hidePreview = settings.hideNotificationPreviews
                            )
                        } else {
                            app.container.messageRepository.executeScheduledSms(scheduledId)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_SCHEDULED = "com.example.sms.ACTION_TRIGGER_SCHEDULED"
        const val ACTION_CONFIRM_SEND_SCHEDULED = "com.example.sms.ACTION_CONFIRM_SEND_SCHEDULED"
    }
}
