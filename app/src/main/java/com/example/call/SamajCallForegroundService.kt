package com.example.call

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.FirebaseSamajRepository
import com.google.firebase.firestore.FieldValue

/**
 * Foreground Service managing:
 * 1. High-priority Incoming Call full-screen notification (`USE_FULL_SCREEN_INTENT`), ringtone & vibration
 *    even when app is backgrounded or phone is on Lock Screen.
 * 2. Ongoing Call notification so two-way WebRTC audio/video survives background transitions.
 *
 * Strictly complies with Android 14/15/16 foregroundServiceType runtime permission checks.
 */
class SamajCallForegroundService : Service() {

    private var activeRingtone: Ringtone? = null
    private var activeVibrator: Vibrator? = null
    private var activeCallId: String = ""

    companion object {
        private const val TAG = "SamajCallFgService"
        const val CHANNEL_INCOMING_CALLS = "samaj_incoming_calls_v2"
        const val CHANNEL_ONGOING_CALLS = "samaj_ongoing_calls_v2"
        const val NOTIFICATION_ID_CALL = 7109

        const val ACTION_INCOMING_CALL = "com.example.call.ACTION_INCOMING_CALL"
        const val ACTION_ONGOING_CALL = "com.example.call.ACTION_ONGOING_CALL"
        const val ACTION_ACCEPT_CALL = "com.example.call.ACTION_ACCEPT_CALL"
        const val ACTION_DECLINE_CALL = "com.example.call.ACTION_DECLINE_CALL"
        const val ACTION_STOP_SERVICE = "com.example.call.ACTION_STOP_SERVICE"

        const val EXTRA_CALL_ID = "extra_call_id"
        const val EXTRA_CALLER_NAME = "extra_caller_name"
        const val EXTRA_CALL_TYPE = "extra_call_type"
        const val EXTRA_IS_GROUP_CALL = "extra_is_group_call"
        const val EXTRA_GROUP_TITLE = "extra_group_title"
        const val EXTRA_CALL_ACTION = "extra_call_action"

        @Volatile
        var currentRingingCallId: String? = null
            private set

        @Volatile
        var currentOngoingCallId: String? = null
            private set

        fun startIncomingCall(
            context: Context,
            callId: String,
            callerName: String,
            callType: String,
            isGroupCall: Boolean,
            groupTitle: String
        ) {
            if (callId.isBlank()) return
            if (currentRingingCallId == callId || currentOngoingCallId == callId) return
            currentRingingCallId = callId
            val intent = Intent(context.applicationContext, SamajCallForegroundService::class.java).apply {
                action = ACTION_INCOMING_CALL
                putExtra(EXTRA_CALL_ID, callId)
                putExtra(EXTRA_CALLER_NAME, callerName)
                putExtra(EXTRA_CALL_TYPE, callType)
                putExtra(EXTRA_IS_GROUP_CALL, isGroupCall)
                putExtra(EXTRA_GROUP_TITLE, groupTitle)
            }
            startSafely(context.applicationContext, intent)
        }

        fun startOngoingCall(
            context: Context,
            callId: String,
            peerTitle: String,
            callType: String,
            isGroupCall: Boolean,
            forceRefresh: Boolean = false
        ) {
            if (callId.isBlank()) return
            if (!forceRefresh && currentOngoingCallId == callId) return
            currentRingingCallId = null
            currentOngoingCallId = callId
            val intent = Intent(context.applicationContext, SamajCallForegroundService::class.java).apply {
                action = ACTION_ONGOING_CALL
                putExtra(EXTRA_CALL_ID, callId)
                putExtra(EXTRA_CALLER_NAME, peerTitle)
                putExtra(EXTRA_CALL_TYPE, callType)
                putExtra(EXTRA_IS_GROUP_CALL, isGroupCall)
            }
            startSafely(context.applicationContext, intent)
        }

        fun stopCallService(context: Context) {
            currentRingingCallId = null
            currentOngoingCallId = null
            runCatching {
                val intent = Intent(context.applicationContext, SamajCallForegroundService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                context.applicationContext.stopService(intent)
            }
            runCatching {
                val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.cancel(NOTIFICATION_ID_CALL)
            }
        }

        private fun startSafely(context: Context, intent: Intent) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, intent)
                } else {
                    context.startService(intent)
                }
            }.onFailure { err ->
                Log.w(TAG, "Foreground service start fallback: ${err.message}")
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action.orEmpty()
        val callId = intent?.getStringExtra(EXTRA_CALL_ID).orEmpty()
        val callerName = intent?.getStringExtra(EXTRA_CALLER_NAME).orEmpty().ifBlank { "समाज सदस्य" }
        val callType = intent?.getStringExtra(EXTRA_CALL_TYPE).orEmpty().ifBlank { "AUDIO" }
        val isGroupCall = intent?.getBooleanExtra(EXTRA_IS_GROUP_CALL, false) ?: false
        val groupTitle = intent?.getStringExtra(EXTRA_GROUP_TITLE).orEmpty()

        when (action) {
            ACTION_INCOMING_CALL -> {
                activeCallId = callId
                val displayTitle = if (isGroupCall && groupTitle.isNotBlank()) groupTitle else callerName
                val notification = buildIncomingCallNotification(
                    callId = callId,
                    displayTitle = displayTitle,
                    callerName = callerName,
                    callType = callType,
                    isGroupCall = isGroupCall,
                    groupTitle = groupTitle
                )
                startForegroundSafely(notification, isOngoing = false, isVideo = callType == "VIDEO")
                startRingtoneAndVibration()
                launchLockScreenIncomingActivityIfPossible(
                    callId = callId,
                    callerName = callerName,
                    callType = callType,
                    isGroupCall = isGroupCall,
                    groupTitle = groupTitle
                )
            }

            ACTION_ONGOING_CALL -> {
                activeCallId = callId
                stopRingtoneAndVibration()
                val notification = buildOngoingCallNotification(
                    callId = callId,
                    displayTitle = callerName,
                    callType = callType,
                    isGroupCall = isGroupCall
                )
                startForegroundSafely(notification, isOngoing = true, isVideo = callType == "VIDEO")
            }

            ACTION_ACCEPT_CALL -> {
                stopRingtoneAndVibration()
                currentRingingCallId = null
                val launchMain = Intent(this, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                    putExtra(EXTRA_CALL_ACTION, "ACCEPT")
                    putExtra(EXTRA_CALL_ID, callId.ifBlank { activeCallId })
                }
                runCatching { startActivity(launchMain) }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            ACTION_DECLINE_CALL -> {
                stopRingtoneAndVibration()
                currentRingingCallId = null
                val targetCallId = callId.ifBlank { activeCallId }
                if (targetCallId.isNotBlank()) {
                    runCatching {
                        val db = FirebaseSamajRepository.getFirestoreInstance(applicationContext)
                        db.collection("calls").document(targetCallId).update(
                            mapOf(
                                "status" to "DECLINED",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                val launchMain = Intent(this, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                    putExtra(EXTRA_CALL_ACTION, "DECLINE")
                    putExtra(EXTRA_CALL_ID, targetCallId)
                }
                runCatching { startActivity(launchMain) }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            ACTION_STOP_SERVICE -> {
                stopRingtoneAndVibration()
                currentRingingCallId = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopRingtoneAndVibration()
        currentRingingCallId = null
        currentOngoingCallId = null
        super.onDestroy()
    }

    private fun startForegroundSafely(notification: Notification, isOngoing: Boolean, isVideo: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val hasMic = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                val hasCam = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED

                val serviceTypes = if (isOngoing && hasMic) {
                    var types = ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                    if (isVideo && hasCam) {
                        types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
                    }
                    types
                } else {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL
                }
                ServiceCompat.startForeground(this, NOTIFICATION_ID_CALL, notification, serviceTypes)
            } else {
                startForeground(NOTIFICATION_ID_CALL, notification)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "startForeground type fallback: ${t.message}")
            runCatching {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.notify(NOTIFICATION_ID_CALL, notification)
            }
        }
    }

    private fun ensureNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val incomingChannel = NotificationChannel(
            CHANNEL_INCOMING_CALLS,
            "इनकमिंग समाज कॉल (Incoming Calls)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "लाइव ऑडियो व वीडियो कॉल रिंगिंग एवं लॉक-स्क्रीन अलर्ट"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            setSound(null, null) // Ringtone handled cleanly by RingtoneManager so we can stop immediately
            setBypassDnd(true)
        }
        nm.createNotificationChannel(incomingChannel)

        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING_CALLS,
            "चालू समाज कॉल (Ongoing Call)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "कनेक्टेड ऑडियो/वीडियो कॉल स्टेटस"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(null, null)
        }
        nm.createNotificationChannel(ongoingChannel)
    }

    private fun buildIncomingCallNotification(
        callId: String,
        displayTitle: String,
        callerName: String,
        callType: String,
        isGroupCall: Boolean,
        groupTitle: String
    ): Notification {
        val fullScreenIntent = Intent(this, IncomingCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            putExtra(EXTRA_CALL_ID, callId)
            putExtra(EXTRA_CALLER_NAME, callerName)
            putExtra(EXTRA_CALL_TYPE, callType)
            putExtra(EXTRA_IS_GROUP_CALL, isGroupCall)
            putExtra(EXTRA_GROUP_TITLE, groupTitle)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            101,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val acceptIntent = Intent(this, SamajCallForegroundService::class.java).apply {
            action = ACTION_ACCEPT_CALL
            putExtra(EXTRA_CALL_ID, callId)
        }
        val acceptPendingIntent = PendingIntent.getService(
            this,
            102,
            acceptIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val declineIntent = Intent(this, SamajCallForegroundService::class.java).apply {
            action = ACTION_DECLINE_CALL
            putExtra(EXTRA_CALL_ID, callId)
        }
        val declinePendingIntent = PendingIntent.getService(
            this,
            103,
            declineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val callerPerson = Person.Builder()
            .setName(displayTitle)
            .setImportant(true)
            .build()

        val subtitle = when {
            isGroupCall && callType == "VIDEO" -> "लाइव समाज ग्रुप वीडियो कॉल • $callerName"
            isGroupCall -> "लाइव समाज ग्रुप वॉइस कॉल • $callerName"
            callType == "VIDEO" -> "ओड राजपूत समाज • इनकमिंग वीडियो कॉल"
            else -> "ओड राजपूत समाज • इनकमिंग ऑडियो कॉल"
        }

        return NotificationCompat.Builder(this, CHANNEL_INCOMING_CALLS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(displayTitle)
            .setContentText(subtitle)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setStyle(
                NotificationCompat.CallStyle.forIncomingCall(
                    callerPerson,
                    declinePendingIntent,
                    acceptPendingIntent
                ).setIsVideo(callType == "VIDEO")
            )
            .build()
    }

    private fun buildOngoingCallNotification(
        callId: String,
        displayTitle: String,
        callType: String,
        isGroupCall: Boolean
    ): Notification {
        val openMainIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(EXTRA_CALL_ID, callId)
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            201,
            openMainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hangupIntent = Intent(this, SamajCallForegroundService::class.java).apply {
            action = ACTION_DECLINE_CALL
            putExtra(EXTRA_CALL_ID, callId)
        }
        val hangupPendingIntent = PendingIntent.getService(
            this,
            202,
            hangupIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val person = Person.Builder().setName(displayTitle).setImportant(true).build()
        val label = if (isGroupCall) {
            if (callType == "VIDEO") "ग्रुप वीडियो कॉल चालू है" else "ग्रुप ऑडियो कॉल चालू है"
        } else {
            if (callType == "VIDEO") "लाइव वीडियो कॉल चालू है" else "लाइव ऑडियो कॉल चालू है"
        }

        return NotificationCompat.Builder(this, CHANNEL_ONGOING_CALLS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(displayTitle)
            .setContentText(label)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setUsesChronometer(true)
            .setContentIntent(openPendingIntent)
            .setStyle(NotificationCompat.CallStyle.forOngoingCall(person, hangupPendingIntent))
            .build()
    }

    private fun launchLockScreenIncomingActivityIfPossible(
        callId: String,
        callerName: String,
        callType: String,
        isGroupCall: Boolean,
        groupTitle: String
    ) {
        // Also proactively launch IncomingCallActivity when device is locked/interactive
        runCatching {
            val intent = Intent(this, IncomingCallActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_NO_USER_ACTION
                )
                putExtra(EXTRA_CALL_ID, callId)
                putExtra(EXTRA_CALLER_NAME, callerName)
                putExtra(EXTRA_CALL_TYPE, callType)
                putExtra(EXTRA_IS_GROUP_CALL, isGroupCall)
                putExtra(EXTRA_GROUP_TITLE, groupTitle)
            }
            startActivity(intent)
        }.onFailure { err ->
            Log.d(TAG, "Direct activity launch deferred to full-screen notification intent: ${err.message}")
        }
    }

    private fun startRingtoneAndVibration() {
        stopRingtoneAndVibration()
        runCatching {
            val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, ringtoneUri)
            if (ringtone != null) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.isLooping = true
                }
                ringtone.play()
                activeRingtone = ringtone
            }
        }.onFailure {
            Log.w(TAG, "Ringtone playback skipped: ${it.message}")
        }

        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            activeVibrator = vibrator
            val pattern = longArrayOf(0L, 650L, 850L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        }.onFailure {
            Log.w(TAG, "Vibration skipped: ${it.message}")
        }
    }

    private fun stopRingtoneAndVibration() {
        runCatching { activeRingtone?.stop() }
        activeRingtone = null
        runCatching { activeVibrator?.cancel() }
        activeVibrator = null
    }
}
