package com.example.sms

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R
import com.example.core.FormatUtils
import com.example.core.PhoneNumberUtils
import kotlin.math.abs

object NotificationHelper {

    const val CHANNEL_SMS = "lumi_incoming_sms_v3"
    const val CHANNEL_SMS_NO_VIB = "lumi_incoming_sms_no_vib_v3"
    const val CHANNEL_SPAM = "lumi_spam_sms"
    const val CHANNEL_SCHEDULED = "lumi_scheduled_sms"
    const val EXTRA_OPEN_ADDRESS = "extra_open_address"
    const val EXTRA_SCHEDULED_ID = "extra_scheduled_id"
    const val DEFAULT_RINGTONE_LABEL = "ringtone file.mp3"
    const val RINGTONE_SILENT = "silent"
    const val RINGTONE_SYSTEM_DEFAULT = "system_default"

    private const val GROUP_KEY_SMS = "com.example.sms.GROUP_INCOMING"
    private const val SUMMARY_NOTIFICATION_ID = 90001
    private const val ACCENT_COLOR = 0xFF1D6CE5.toInt()
    private const val AVATAR_SIZE_PX = 144
    private val SMS_VIBRATION_PATTERN = longArrayOf(0L, 180L, 90L, 180L)

    fun getDefaultRingtoneUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ringtone_file}")

    fun resolveRingtoneUri(context: Context, ringtoneUriPref: String): Uri? = when (ringtoneUriPref) {
        RINGTONE_SILENT -> null
        RINGTONE_SYSTEM_DEFAULT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        "" -> getDefaultRingtoneUri(context)
        else -> runCatching { Uri.parse(ringtoneUriPref) }.getOrNull() ?: getDefaultRingtoneUri(context)
    }

    private fun notificationAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

    private fun immutableFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

    private fun mutableReplyFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

    private fun threadNotificationId(address: String): Int {
        val normalized = PhoneNumberUtils.normalizeKey(address).ifBlank { address }
        return 10000 + (abs(normalized.hashCode()) % 39000)
    }

    fun ensureSmsChannelForRingtone(
        context: Context,
        enableVibration: Boolean,
        ringtoneUriPref: String
    ): String {
        val isDefault = ringtoneUriPref.isBlank()
        val channelId = if (isDefault) {
            if (enableVibration) CHANNEL_SMS else CHANNEL_SMS_NO_VIB
        } else {
            val hash = abs(ringtoneUriPref.hashCode()).toString(16)
            val vibTag = if (enableVibration) "vib" else "novib"
            "lumi_incoming_sms_r_${hash}_$vibTag"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return channelId
            if (manager.getNotificationChannel(channelId) == null) {
                val baseName = if (enableVibration) {
                    context.getString(R.string.notification_channel_sms)
                } else {
                    context.getString(R.string.notification_channel_sms_no_vib)
                }
                val channelName = if (isDefault) baseName else "$baseName (Custom Tone)"
                val soundUri = resolveRingtoneUri(context, ringtoneUriPref)
                val channel = NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(
                        if (enableVibration) R.string.notification_channel_sms_desc
                        else R.string.notification_channel_sms_no_vib_desc
                    )
                    lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                    setShowBadge(true)
                    enableLights(true)
                    lightColor = ACCENT_COLOR
                    enableVibration(enableVibration)
                    if (enableVibration) vibrationPattern = SMS_VIBRATION_PATTERN
                    setSound(soundUri, if (soundUri != null) notificationAudioAttributes() else null)
                }
                manager.createNotificationChannel(channel)
            }
        }
        return channelId
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val defaultSound = getDefaultRingtoneUri(context)
            val audioAttrs = notificationAudioAttributes()

            val smsChannel = NotificationChannel(
                CHANNEL_SMS,
                context.getString(R.string.notification_channel_sms),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_sms_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                setShowBadge(true)
                enableLights(true)
                lightColor = ACCENT_COLOR
                enableVibration(true)
                vibrationPattern = SMS_VIBRATION_PATTERN
                setSound(defaultSound, audioAttrs)
            }

            val smsNoVibChannel = NotificationChannel(
                CHANNEL_SMS_NO_VIB,
                context.getString(R.string.notification_channel_sms_no_vib),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_sms_no_vib_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                setShowBadge(true)
                enableLights(true)
                lightColor = ACCENT_COLOR
                enableVibration(false)
                setSound(defaultSound, audioAttrs)
            }

            val spamChannel = NotificationChannel(
                CHANNEL_SPAM,
                context.getString(R.string.notification_channel_spam),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_spam_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }

            val scheduledChannel = NotificationChannel(
                CHANNEL_SCHEDULED,
                context.getString(R.string.notification_channel_scheduled),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_scheduled_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                setShowBadge(true)
                enableLights(true)
                lightColor = ACCENT_COLOR
                setSound(defaultSound, audioAttrs)
            }

            manager.createNotificationChannel(smsChannel)
            manager.createNotificationChannel(smsNoVibChannel)
            manager.createNotificationChannel(spamChannel)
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
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    /**
     * Builds an intent straight to Android's system notification settings for this app
     * so users can easily enable/adjust lock screen visibility, pop-up banners, sound & badges.
     */
    fun createAppNotificationSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
    }

    private fun buildPublicLockScreenPlaceholder(context: Context, channelId: String): Notification {
        val appName = context.getString(R.string.app_name)
        val preview = context.getString(R.string.notification_new_message)
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(ACCENT_COLOR)
            .setContentTitle(appName)
            .setContentText(preview)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setShowWhen(true)
            .setAutoCancel(true)
            .build()
    }

    fun showIncomingSmsNotification(
        context: Context,
        address: String,
        senderDisplayName: String = address,
        body: String,
        timestamp: Long = System.currentTimeMillis(),
        photoUri: String? = null,
        hidePreview: Boolean,
        enableVibration: Boolean,
        isSpam: Boolean,
        ringtoneUri: String = ""
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val channelId = if (isSpam) {
            CHANNEL_SPAM
        } else {
            ensureSmsChannelForRingtone(context, enableVibration, ringtoneUri)
        }
        val notifId = threadNotificationId(address.ifBlank { senderDisplayName })

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (address.isNotBlank()) {
                putExtra(EXTRA_OPEN_ADDRESS, address)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )

        val newMsgLabel = context.getString(R.string.notification_new_message)
        val displayTitle = if (isSpam) "Suspected spam • $senderDisplayName" else senderDisplayName
        val contentText = when {
            hidePreview -> newMsgLabel
            isSpam -> "Filtered to Spam folder"
            else -> body
        }

        val avatarBitmap = if (!isSpam) {
            loadCircularAvatarBitmap(context, photoUri, senderDisplayName)
        } else {
            null
        }
        val personIcon = avatarBitmap?.let { IconCompat.createWithBitmap(it) }
        val senderPerson = Person.Builder()
            .setName(displayTitle)
            .setKey(address.ifBlank { senderDisplayName })
            .apply {
                if (personIcon != null) setIcon(personIcon)
            }
            .build()

        val selfPerson = Person.Builder()
            .setName("You")
            .build()

        val messagingStyle = NotificationCompat.MessagingStyle(selfPerson)
            .setGroupConversation(false)
            .addMessage(contentText, timestamp, senderPerson)

        val publicVersion = buildPublicLockScreenPlaceholder(context, channelId)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(ACCENT_COLOR)
            .setContentTitle(displayTitle)
            .setContentText(contentText)
            .setWhen(timestamp)
            .setShowWhen(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(if (isSpam) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setVisibility(
                if (hidePreview || isSpam) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setPublicVersion(publicVersion)
            .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
            .setNumber(1)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(if (hidePreview || isSpam) NotificationCompat.BigTextStyle().bigText(contentText) else messagingStyle)

        if (avatarBitmap != null) {
            builder.setLargeIcon(avatarBitmap)
        }

        if (!isSpam) {
            builder.setGroup(GROUP_KEY_SMS)
            val soundUri = resolveRingtoneUri(context, ringtoneUri)
            if (soundUri != null) {
                builder.setSound(soundUri)
            } else {
                builder.setSilent(true)
            }
            val preOreoDefaults = NotificationCompat.DEFAULT_LIGHTS or
                (if (enableVibration) NotificationCompat.DEFAULT_VIBRATE else 0)
            builder.setDefaults(preOreoDefaults)

            if (address.isNotBlank() && PhoneNumberUtils.isValidRecipient(address)) {
                // Direct "Reply" action on lock screen & home screen heads-up banner
                val remoteInput = RemoteInput.Builder(NotificationActionReceiver.KEY_TEXT_REPLY)
                    .setLabel(context.getString(R.string.notification_reply_hint))
                    .build()
                val replyIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                    `package` = context.packageName
                    action = NotificationActionReceiver.ACTION_REPLY
                    putExtra(EXTRA_OPEN_ADDRESS, address)
                }
                val replyPending = PendingIntent.getBroadcast(
                    context,
                    notifId + 1,
                    replyIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or mutableReplyFlag()
                )
                val replyAction = NotificationCompat.Action.Builder(
                    R.drawable.ic_stat_message,
                    context.getString(R.string.notification_action_reply),
                    replyPending
                )
                    .addRemoteInput(remoteInput)
                    .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
                    .setShowsUserInterface(false)
                    .build()
                builder.addAction(replyAction)

                // Direct "Mark as read" action
                val markReadIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                    `package` = context.packageName
                    action = NotificationActionReceiver.ACTION_MARK_READ
                    putExtra(EXTRA_OPEN_ADDRESS, address)
                }
                val markReadPending = PendingIntent.getBroadcast(
                    context,
                    notifId + 2,
                    markReadIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
                )
                val markReadAction = NotificationCompat.Action.Builder(
                    0,
                    context.getString(R.string.notification_action_mark_read),
                    markReadPending
                )
                    .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_READ)
                    .setShowsUserInterface(false)
                    .build()
                builder.addAction(markReadAction)
            }
        }

        if (canPostNotifications(context)) {
            try {
                val compatManager = NotificationManagerCompat.from(context)
                compatManager.notify(notifId, builder.build())
                if (!isSpam) {
                    postOrUpdateSummaryIfNeeded(context, compatManager, channelId, publicVersion)
                }
            } catch (_: SecurityException) {
                // Notification permission may be revoked concurrently on Android 13+.
            }
        }
    }

    /**
     * Legacy overload preserved for compatibility.
     */
    fun showIncomingSmsNotification(
        context: Context,
        sender: String,
        body: String,
        hidePreview: Boolean,
        enableVibration: Boolean,
        isSpam: Boolean
    ) {
        showIncomingSmsNotification(
            context = context,
            address = sender,
            senderDisplayName = sender,
            body = body,
            timestamp = System.currentTimeMillis(),
            photoUri = null,
            hidePreview = hidePreview,
            enableVibration = enableVibration,
            isSpam = isSpam
        )
    }

    fun showReplyFailedNotification(
        context: Context,
        address: String,
        errorText: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val notifId = threadNotificationId(address)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_ADDRESS, address)
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_SMS)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(ACCENT_COLOR)
            .setContentTitle("Reply not sent")
            .setContentText(errorText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(errorText))
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .build()

        if (canPostNotifications(context)) {
            try {
                NotificationManagerCompat.from(context).notify(notifId, notification)
            } catch (_: SecurityException) {
            }
        }
    }

    fun cancelThreadNotification(context: Context, address: String) {
        val compatManager = NotificationManagerCompat.from(context)
        compatManager.cancel(threadNotificationId(address))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val sysManager = context.getSystemService(NotificationManager::class.java) ?: return
            val remaining = sysManager.activeNotifications.count {
                it.id != SUMMARY_NOTIFICATION_ID && it.notification.group == GROUP_KEY_SMS
            }
            if (remaining <= 1) {
                compatManager.cancel(SUMMARY_NOTIFICATION_ID)
            }
        }
    }

    private fun postOrUpdateSummaryIfNeeded(
        context: Context,
        compatManager: NotificationManagerCompat,
        channelId: String,
        publicVersion: Notification
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val sysManager = context.getSystemService(NotificationManager::class.java) ?: return
        val activeCount = sysManager.activeNotifications.count {
            it.id != SUMMARY_NOTIFICATION_ID && it.notification.group == GROUP_KEY_SMS
        }
        if (activeCount < 2) {
            compatManager.cancel(SUMMARY_NOTIFICATION_ID)
            return
        }
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openAppPending = PendingIntent.getActivity(
            context,
            SUMMARY_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )
        val summaryTitle = context.getString(R.string.notification_summary_title, activeCount)
        val summary = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(ACCENT_COLOR)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(summaryTitle)
            .setSubText(summaryTitle)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
            .setNumber(activeCount)
            .setGroup(GROUP_KEY_SMS)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setAutoCancel(true)
            .setContentIntent(openAppPending)
            .build()
        try {
            compatManager.notify(SUMMARY_NOTIFICATION_ID, summary)
        } catch (_: SecurityException) {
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
            `package` = context.packageName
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
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_ADDRESS, recipient)
        }
        val openPending = PendingIntent.getActivity(
            context,
            (scheduledId.toInt() * 10) + 2,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )

        val text = if (hidePreview) "Tap to confirm scheduled SMS to $recipient" else "Ready to send: $body"
        val publicVersion = buildPublicLockScreenPlaceholder(context, CHANNEL_SCHEDULED)
        val notification = NotificationCompat.Builder(context, CHANNEL_SCHEDULED)
            .setSmallIcon(R.drawable.ic_stat_message)
            .setColor(ACCENT_COLOR)
            .setContentTitle("Scheduled SMS to $recipient")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(
                if (hidePreview) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setPublicVersion(publicVersion)
            .setShowWhen(true)
            .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "Send now", sendNowPending)
            .build()

        if (canPostNotifications(context)) {
            try {
                NotificationManagerCompat.from(context).notify(scheduledId.toInt() + 50000, notification)
            } catch (_: SecurityException) {
                // Notification permission may be revoked concurrently on Android 13+.
            }
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun loadCircularAvatarBitmap(
        context: Context,
        photoUri: String?,
        displayName: String
    ): Bitmap? {
        if (!photoUri.isNullOrBlank()) {
            val loaded = runCatching {
                context.contentResolver.openInputStream(Uri.parse(photoUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
            if (loaded != null) {
                val cropped = cropToCircle(loaded, AVATAR_SIZE_PX)
                if (cropped !== loaded) loaded.recycle()
                return cropped
            }
        }
        return runCatching {
            createInitialsAvatarBitmap(displayName, AVATAR_SIZE_PX)
        }.getOrNull()
    }

    private fun cropToCircle(source: Bitmap, sizePx: Int): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val radius = sizePx / 2f
        canvas.drawCircle(radius, radius, radius, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val minDim = minOf(source.width, source.height)
        val left = (source.width - minDim) / 2
        val top = (source.height - minDim) / 2
        val srcRect = Rect(left, top, left + minDim, top + minDim)
        val dstRect = Rect(0, 0, sizePx, sizePx)
        canvas.drawBitmap(source, srcRect, dstRect, paint)
        return output
    }

    private fun createInitialsAvatarBitmap(displayName: String, sizePx: Int): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val palette = intArrayOf(
            0xFF3B82F6.toInt(),
            0xFF0EA5E9.toInt(),
            0xFF14B8A6.toInt(),
            0xFF6366F1.toInt(),
            0xFF8B5CF6.toInt(),
            0xFF0284C7.toInt()
        )
        val baseColor = palette[abs(displayName.hashCode()) % palette.size]
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                baseColor,
                0xFF1D6CE5.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        val radius = sizePx / 2f
        canvas.drawCircle(radius, radius, radius, bgPaint)

        val initials = FormatUtils.extractInitials(displayName).ifBlank { "M" }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textBounds = Rect()
        textPaint.getTextBounds(initials, 0, initials.length, textBounds)
        val textY = radius - textBounds.exactCenterY()
        canvas.drawText(initials, radius, textY, textPaint)
        return output
    }
}
