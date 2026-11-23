package com.example.call

import android.util.Log
import com.example.data.FirebaseSamajRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * High-priority Firebase Cloud Messaging Service for Oad Rajput Samaj.
 * - Persists refreshed FCM registration tokens to Firestore (`users/{uid}.fcmToken`).
 * - Wakes the device and launches `SamajCallForegroundService` (ringing + full-screen lock-screen call UI)
 *   whenever a high-priority `INCOMING_CALL` data message arrives while backgrounded or locked.
 */
class SamajFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "SamajFcmService"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.isBlank()) return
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
        val data = remoteMessage.data
        if (data.isEmpty()) return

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
        }
    }
}
