package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Centralized Android Notification & Deep-Link Helper for Oad Rajput Samaj.
 * - Creates notification channels for Personal Chat, Regional Group Chat, and Community Posts/Reels.
 * - Attaches PendingIntent extras so tapping any notification navigates directly to the exact
 *   personal chat room, state/district group chat, social post, or reel.
 * - Manages FCM topic subscriptions for community posts, reels, and joined regional groups.
 */
object SamajNotificationHelper {
    private const val TAG = "SamajNotifications"

    const val CHANNEL_DIRECT_CHAT = "samaj_direct_chat_channel"
    const val CHANNEL_GROUP_CHAT = "samaj_group_chat_channel"
    const val CHANNEL_SOCIAL_UPDATES = "samaj_social_updates_channel"
    const val CHANNEL_OFFICIAL_ANNOUNCEMENTS = "samaj_official_announcements_channel"
    const val CHANNEL_REEL_UPLOAD_PROGRESS = "samaj_reel_upload_progress_channel"
    const val CHANNEL_REEL_UPLOAD_STATUS = "samaj_reel_upload_status_channel"

    const val TOPIC_ALL_SAMAJ_MEMBERS = "all_samaj_members"

    const val EXTRA_DEEP_LINK_TYPE = "extra_samaj_deep_link_type"
    const val EXTRA_DEEP_LINK_TARGET_ID = "extra_samaj_deep_link_target_id"

    const val TYPE_CHAT = "CHAT"
    const val TYPE_GROUP_CHAT = "GROUP_CHAT"
    const val TYPE_POST = "POST"
    const val TYPE_REEL = "REEL"
    const val TYPE_REEL_UPLOAD_QUEUE = "REEL_UPLOAD_QUEUE"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

            val directChannel = NotificationChannel(
                CHANNEL_DIRECT_CHAT,
                "व्यक्तिगत चैट संदेश (Personal Chat)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "व्यक्तिगत चैट में नए संदेशों की सूचना"
                enableVibration(true)
            }

            val groupChannel = NotificationChannel(
                CHANNEL_GROUP_CHAT,
                "राज्य व ज़िला ग्रुप चैट (Group Chat)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "राज्य व ज़िला समाज ग्रुप के नए संदेशों की सूचना"
                enableVibration(true)
            }

            val socialChannel = NotificationChannel(
                CHANNEL_SOCIAL_UPDATES,
                "समाज पोस्ट व रील्स (Posts & Reels)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "समाज की नई पोस्ट और रील्स की सूचना"
                enableVibration(true)
            }

            val officialChannel = NotificationChannel(
                CHANNEL_OFFICIAL_ANNOUNCEMENTS,
                "ओड राजपूत समाज ऐप — ऑफ़िशियल घोषणाएँ",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "ओड राजपूत समाज ऐप (@oadrajputsamajapp) की महत्वपूर्ण व पिन की गई घोषणाएँ"
                enableVibration(true)
            }

            // Background reel upload 0-100% progress ke liye silent low-importance channel
            val reelProgressChannel = NotificationChannel(
                CHANNEL_REEL_UPLOAD_PROGRESS,
                "रील अपलोड प्रगति (Background Upload)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "बैकग्राउंड में रील अपलोड होते समय 0-100% प्रगति दिखाता है"
                setSound(null, null)
                enableVibration(false)
            }

            // Background reel upload safal ya fail hone par high-importance alert channel
            val reelStatusChannel = NotificationChannel(
                CHANNEL_REEL_UPLOAD_STATUS,
                "रील अपलोड पूर्ण / त्रुटि सूचना",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "बैकग्राउंड रील अपलोड पूरा होने या विफल होने की सूचना"
                enableVibration(true)
            }

            nm.createNotificationChannel(directChannel)
            nm.createNotificationChannel(groupChannel)
            nm.createNotificationChannel(socialChannel)
            nm.createNotificationChannel(officialChannel)
            nm.createNotificationChannel(reelProgressChannel)
            nm.createNotificationChannel(reelStatusChannel)
        }.onFailure { t ->
            Log.w(TAG, "ensureNotificationChannels warning: ${t.message}")
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return true
    }

    private fun buildDeepLinkPendingIntent(
        context: Context,
        deepLinkType: String,
        targetId: String
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(EXTRA_DEEP_LINK_TYPE, deepLinkType)
            putExtra(EXTRA_DEEP_LINK_TARGET_ID, targetId)
        }
        val requestCode = "${deepLinkType}_${targetId}".hashCode()
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showPersonalChatNotification(
        context: Context,
        chatId: String,
        senderName: String,
        messagePreview: String
    ) {
        if (chatId.isBlank() || !canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val cleanSender = senderName.trim().ifBlank { "समाज सदस्य" }
        val cleanPreview = messagePreview.trim().ifBlank { "नया संदेश प्राप्त हुआ" }
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_CHAT, chatId)

        val notification = NotificationCompat.Builder(context, CHANNEL_DIRECT_CHAT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("💬 $cleanSender")
            .setContentText(cleanPreview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanPreview))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("chat_$chatId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Personal chat notification skipped: ${it.message}") }
    }

    fun showGroupChatNotification(
        context: Context,
        chatId: String,
        groupTitle: String,
        senderName: String,
        messagePreview: String
    ) {
        if (chatId.isBlank() || !canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val cleanGroup = groupTitle.trim().ifBlank { "समाज ग्रुप" }
        val cleanSender = senderName.trim().ifBlank { "सदस्य" }
        val cleanPreview = messagePreview.trim().ifBlank { "ग्रुप में नया संदेश" }
        val formattedBody = "$cleanSender: $cleanPreview"
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_GROUP_CHAT, chatId)

        val notification = NotificationCompat.Builder(context, CHANNEL_GROUP_CHAT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🏛️ $cleanGroup")
            .setContentText(formattedBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(formattedBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("group_$chatId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Group chat notification skipped: ${it.message}") }
    }

    fun showNewPostNotification(
        context: Context,
        postId: String,
        authorName: String,
        postTitle: String,
        captionPreview: String
    ) {
        if (postId.isBlank() || !canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val cleanAuthor = authorName.trim().ifBlank { "समाज बंधु" }
        val headline = postTitle.trim().ifBlank { "नई समाज पोस्ट" }
        val body = captionPreview.trim().ifBlank { "$cleanAuthor ने नई पोस्ट साझा की है" }
        val fullBody = "$cleanAuthor • $body"
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_POST, postId)

        val notification = NotificationCompat.Builder(context, CHANNEL_SOCIAL_UPDATES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("📰 $headline")
            .setContentText(fullBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("post_$postId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Post notification skipped: ${it.message}") }
    }

    fun showNewReelNotification(
        context: Context,
        reelId: String,
        authorName: String,
        reelTitle: String
    ) {
        if (reelId.isBlank() || !canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val cleanAuthor = authorName.trim().ifBlank { "समाज बंधु" }
        val cleanTitle = reelTitle.trim().ifBlank { "नई समाज रील" }
        val body = "$cleanAuthor ने नई रील साझा की: $cleanTitle"
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_REEL, reelId)

        val notification = NotificationCompat.Builder(context, CHANNEL_SOCIAL_UPDATES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🎬 नई समाज रील")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("reel_$reelId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Reel notification skipped: ${it.message}") }
    }

    fun showOfficialAnnouncementNotification(
        context: Context,
        targetId: String,
        mediaType: String,
        title: String,
        body: String
    ) {
        if (targetId.isBlank() || !canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val isReel = mediaType.equals("REEL", ignoreCase = true) || mediaType.equals("VIDEO", ignoreCase = true)
        val deepLinkType = if (isReel) TYPE_REEL else TYPE_POST
        val cleanTitle = title.trim().ifBlank { "ओड राजपूत समाज ऐप • आधिकारिक घोषणा" }
        val cleanBody = body.trim().ifBlank {
            if (isReel) "@oadrajputsamajapp ने नई ऑफ़िशियल वीडियो रील साझा की है" else "@oadrajputsamajapp ने नई ऑफ़िशियल घोषणा पोस्ट की है"
        }
        val pendingIntent = buildDeepLinkPendingIntent(context, deepLinkType, targetId)

        val notification = NotificationCompat.Builder(context, CHANNEL_OFFICIAL_ANNOUNCEMENTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("✓ ओड राजपूत समाज ऐप • $cleanTitle")
            .setContentText(cleanBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("official_${deepLinkType}_$targetId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Official announcement notification skipped: ${it.message}") }
    }

    fun reelUploadNotificationId(uploadId: String): Int {
        val clean = uploadId.trim().ifBlank { "default_reel_upload" }
        return 41000 + (clean.hashCode() and 0x7FFF)
    }

    // WorkManager ForegroundInfo aur background progress notification ke liye 0-100% progress builder
    fun buildReelUploadProgressNotification(
        context: Context,
        uploadId: String,
        reelTitle: String,
        progressPercent: Int,
        statusText: String = ""
    ): Notification {
        ensureNotificationChannels(context)
        val clampedPct = progressPercent.coerceIn(0, 100)
        val cleanTitle = reelTitle.trim().ifBlank { "समाज रील" }
        val resolvedStatus = statusText.trim().ifBlank {
            "रील बैकग्राउंड में अपलोड हो रही है ($clampedPct%)"
        }
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_REEL_UPLOAD_QUEUE, uploadId)

        return NotificationCompat.Builder(context, CHANNEL_REEL_UPLOAD_PROGRESS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🎬 $cleanTitle • $clampedPct%")
            .setContentText(resolvedStatus)
            .setStyle(NotificationCompat.BigTextStyle().bigText(resolvedStatus))
            .setProgress(100, clampedPct, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showReelUploadProgressNotification(
        context: Context,
        uploadId: String,
        reelTitle: String,
        progressPercent: Int,
        statusText: String = ""
    ) {
        if (uploadId.isBlank() || !canPostNotifications(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notification = buildReelUploadProgressNotification(
            context = context,
            uploadId = uploadId,
            reelTitle = reelTitle,
            progressPercent = progressPercent,
            statusText = statusText
        )
        runCatching { nm.notify(reelUploadNotificationId(uploadId), notification) }
            .onFailure { Log.w(TAG, "Reel upload progress notification skipped: ${it.message}") }
    }

    fun cancelReelUploadProgressNotification(context: Context, uploadId: String) {
        if (uploadId.isBlank()) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.cancel(reelUploadNotificationId(uploadId)) }
    }

    fun showReelUploadSuccessNotification(
        context: Context,
        uploadId: String,
        reelTitle: String
    ) {
        if (uploadId.isBlank()) return
        cancelReelUploadProgressNotification(context, uploadId)
        if (!canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val cleanTitle = reelTitle.trim().ifBlank { "समाज रील" }
        val body = "\"$cleanTitle\" सफलतापूर्वक अपलोड हो गई है — देखने के लिए टैप करें।"
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_REEL, uploadId)

        val notification = NotificationCompat.Builder(context, CHANNEL_REEL_UPLOAD_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("✅ रील अपलोड हो गई!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("reel_upload_done_$uploadId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Reel upload success notification skipped: ${it.message}") }
    }

    fun showReelUploadErrorNotification(
        context: Context,
        uploadId: String,
        reelTitle: String,
        errorMessage: String
    ) {
        if (uploadId.isBlank()) return
        cancelReelUploadProgressNotification(context, uploadId)
        if (!canPostNotifications(context)) return
        ensureNotificationChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val cleanTitle = reelTitle.trim().ifBlank { "समाज रील" }
        val cleanErr = errorMessage.trim().ifBlank { "नेटवर्क त्रुटि के कारण अपलोड रुक गया।" }
        val body = "\"$cleanTitle\": $cleanErr"
        val pendingIntent = buildDeepLinkPendingIntent(context, TYPE_REEL_UPLOAD_QUEUE, uploadId)

        val notification = NotificationCompat.Builder(context, CHANNEL_REEL_UPLOAD_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⚠️ रील अपलोड विफल")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = ("reel_upload_err_$uploadId").hashCode()
        runCatching { nm.notify(notifId, notification) }
            .onFailure { Log.w(TAG, "Reel upload error notification skipped: ${it.message}") }
    }

    fun subscribeToCommunityTopics(uid: String, groupRoomIds: List<String>) {
        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.subscribeToTopic(TOPIC_ALL_SAMAJ_MEMBERS)
            messaging.subscribeToTopic("samaj_posts")
            messaging.subscribeToTopic("samaj_reels")
            if (uid.isNotBlank()) {
                val safeUid = uid.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_").take(80)
                messaging.subscribeToTopic("samaj_user_$safeUid")
            }
            groupRoomIds.forEach { roomId ->
                val safeRoom = roomId.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_").take(80)
                if (safeRoom.isNotBlank()) {
                    messaging.subscribeToTopic("samaj_group_$safeRoom")
                }
            }
        }
    }
}
