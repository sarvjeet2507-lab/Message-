package com.example.sms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {

    const val CHANNEL_SMS = "lumi_incoming_sms"
    const val CHANNEL_SCHEDULED = "lumi_scheduled_sms"
    const val EXTRA_OPEN_ADDRESS = "extra_open_address"
    const val EXTRA_SCHEDULED_ID = "extra_scheduled_id"

    private fun immutableFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val smsChannel = NotificationChannel(
                CHANNEL_SMS,
                context.getString(R.string.notification_channel_sms),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_sms_desc)
            }
            val scheduledChannel = NotificationChannel(
                CHANNEL_SCHEDULED,
                context.getString(R.string.notification_channel_scheduled),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_scheduled_desc)
            }
            manager.createNotificationChannel(smsChannel)
            manager.createNotificationChannel(scheduledChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showIncomingSmsNotification(
        context: Context,
        sender: String,
        body: String,
        hidePreview: Boolean,
        enableVibration: Boolean,
        isSpam: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ADDRESS, sender)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            sender.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )

        val contentTitle = if (isSpam) "Suspected spam • $sender" else sender
        val contentText = when {
            hidePreview -> "New message"
            isSpam -> "Filtered to Spam folder"
            else -> body
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_SMS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(if (isSpam) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setVisibility(
                if (hidePreview) NotificationCompat.VISIBILITY_PRIVATE else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (!enableVibration) {
            builder.setSilent(true)
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            try {
                NotificationManagerCompat.from(context).notify(sender.hashCode(), builder.build())
            } catch (_: SecurityException) {
                // Notification permission may be revoked concurrently on Android 13+.
            }
        }
    }

    fun showScheduledConfirmationNotification(
        context: Context,
        scheduledId: Long,
        recipient: String,
        body: String,
        hidePreview: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val sendNowIntent = Intent(context, ScheduledSmsReceiver::class.java).apply {
            action = ScheduledSmsReceiver.ACTION_CONFIRM_SEND_SCHEDULED
            putExtra(EXTRA_SCHEDULED_ID, scheduledId)
        }
        val sendNowPending = PendingIntent.getBroadcast(
            context,
            (scheduledId.toInt() * 10) + 1,
            sendNowIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ADDRESS, recipient)
        }
        val openPending = PendingIntent.getActivity(
            context,
            (scheduledId.toInt() * 10) + 2,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )

        val text = if (hidePreview) "Tap to confirm scheduled SMS to $recipient" else "Ready to send: $body"
        val notification = NotificationCompat.Builder(context, CHANNEL_SCHEDULED)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Scheduled SMS to $recipient")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "Send now", sendNowPending)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            try {
                NotificationManagerCompat.from(context).notify(scheduledId.toInt() + 50000, notification)
            } catch (_: SecurityException) {
                // Notification permission may be revoked concurrently on Android 13+.
            }
        }
    }
}
