package com.example.call

import android.util.Log
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.notifications.SamajNotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * High-priority Firebase Cloud Messaging Service for Oad Rajput Samaj.
 * - Persists refreshed FCM registration tokens to Firestore (`users/{uid}.fcmToken`).
 * - Wakes the device and launches `SamajCallForegroundService` on `INCOMING_CALL`.
 * - Displays clickable push notifications with deep-links for Personal Chat, Group Chat, Posts, and Reels.
 */
class SamajFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "SamajFcmService"
    }

    override fun onDestroy() {
        runCatching { serviceScope.cancel() }
        super.onDestroy()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.isBlank()) return
        runCatching { SamajApplication.ensureFirebaseInitialized(applicationContext) }
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty()
        if (uid.isBlank()) return
        serviceScope.launch {
            runCatching {
                val repo = FirebaseSamajRepository(applicationContext)
                repo.saveUserFcmToken(uid, token)
            }.onFailure { err ->
                Log.w(TAG, "Unable to save refreshed FCM token: ${err.message}")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        try {
            val data = remoteMessage.data
            val notif = remoteMessage.notification
            if (data.isEmpty() && notif == null) return

            runCatching { SamajApplication.ensureFirebaseInitialized(applicationContext) }
            val currentUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty()
            val senderUid = data["senderUid"].orEmpty().ifBlank { data["senderId"].orEmpty() }
            if (currentUid.isNotBlank() && senderUid.isNotBlank() && senderUid == currentUid) {
                return
            }

            val messageType = data["type"].orEmpty().uppercase()
        when (messageType) {
            "INCOMING_CALL" -> {
                val callId = data["callId"].orEmpty()
                if (callId.isBlank()) return
                val callerName = data["callerName"].orEmpty().ifBlank { "समाज सदस्य" }
                val callType = data["callType"].orEmpty().ifBlank { "AUDIO" }
                val isGroupCall = data["isGroupCall"].equals("true", ignoreCase = true)
                val groupTitle = data["groupTitle"].orEmpty()
                SamajCallForegroundService.startIncomingCall(
                    context = applicationContext,
                    callId = callId,
                    callerName = callerName,
                    callType = callType,
                    isGroupCall = isGroupCall,
                    groupTitle = groupTitle
                )
            }

            "CALL_ENDED", "CALL_CANCELLED", "CALL_DECLINED" -> {
                SamajCallForegroundService.stopCallService(applicationContext)
            }

            "CHAT_MESSAGE", "PERSONAL_CHAT", "CHAT" -> {
                val chatId = data["chatId"].orEmpty().ifBlank { data["targetId"].orEmpty() }
                val senderName = data["senderName"].orEmpty().ifBlank { notif?.title ?: "समाज सदस्य" }
                val body = data["text"].orEmpty().ifBlank { data["body"].orEmpty().ifBlank { notif?.body ?: "नया संदेश" } }
                SamajNotificationHelper.showPersonalChatNotification(
                    context = applicationContext,
                    chatId = chatId,
                    senderName = senderName,
                    messagePreview = body
                )
            }

            "GROUP_MESSAGE", "REGIONAL_GROUP", "GROUP_CHAT" -> {
                val chatId = data["chatId"].orEmpty().ifBlank { data["targetId"].orEmpty() }
                val groupTitle = data["groupTitle"].orEmpty().ifBlank { notif?.title ?: "समाज ग्रुप" }
                val senderName = data["senderName"].orEmpty().ifBlank { "सदस्य" }
                val body = data["text"].orEmpty().ifBlank { data["body"].orEmpty().ifBlank { notif?.body ?: "नया ग्रुप संदेश" } }
                SamajNotificationHelper.showGroupChatNotification(
                    context = applicationContext,
                    chatId = chatId,
                    groupTitle = groupTitle,
                    senderName = senderName,
                    messagePreview = body
                )
            }

            "NEW_POST", "POST", "POST_UPDATED" -> {
                val postId = data["postId"].orEmpty().ifBlank { data["targetId"].orEmpty() }
                val authorName = data["authorName"].orEmpty().ifBlank { "समाज बंधु" }
                val postTitle = data["title"].orEmpty().ifBlank { notif?.title ?: "नई समाज पोस्ट" }
                val caption = data["body"].orEmpty().ifBlank { data["caption"].orEmpty().ifBlank { notif?.body ?: "" } }
                SamajNotificationHelper.showNewPostNotification(
                    context = applicationContext,
                    postId = postId,
                    authorName = authorName,
                    postTitle = postTitle,
                    captionPreview = caption
                )
            }

            "NEW_REEL", "REEL", "REEL_UPDATED" -> {
                val reelId = data["reelId"].orEmpty().ifBlank { data["targetId"].orEmpty() }
                val authorName = data["authorName"].orEmpty().ifBlank { "समाज बंधु" }
                val reelTitle = data["title"].orEmpty().ifBlank { notif?.title ?: "नई समाज रील" }
                SamajNotificationHelper.showNewReelNotification(
                    context = applicationContext,
                    reelId = reelId,
                    authorName = authorName,
                    reelTitle = reelTitle
                )
            }

            else -> {
                if (notif != null) {
                    val targetId = data["targetId"].orEmpty().ifBlank { data["chatId"].orEmpty() }
                    if (targetId.isNotBlank()) {
                        SamajNotificationHelper.showPersonalChatNotification(
                            context = applicationContext,
                            chatId = targetId,
                            senderName = notif.title ?: "ओड राजपूत समाज",
                            messagePreview = notif.body ?: ""
                        )
                    }
                }
            }
            }
        } catch (err: Throwable) {
            Log.w(TAG, "onMessageReceived handled safely: ${err.message}")
        }
    }
}
