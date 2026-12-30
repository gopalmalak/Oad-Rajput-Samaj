package com.example.call

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.data.FirebaseSamajRepository
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SoftGoldCream
import com.google.firebase.firestore.ListenerRegistration

/**
 * Full-Screen Lock-Screen Incoming Call Activity.
 * Wakes up the device and renders directly over the Lock Screen (`showWhenLocked` + `turnScreenOn`)
 * just like a standard Android phone call, with Accept and Decline controls.
 */
class IncomingCallActivity : ComponentActivity() {

    private var callStatusListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15+ Edge-to-Edge: dark full-screen incoming call UI ke liye clean SystemBarStyle
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        runCatching { configureLockScreenWindowFlags() }

        val callId = intent.getStringExtra(SamajCallForegroundService.EXTRA_CALL_ID).orEmpty()
        val callerName = intent.getStringExtra(SamajCallForegroundService.EXTRA_CALLER_NAME).orEmpty().ifBlank { "समाज सदस्य" }
        val callType = intent.getStringExtra(SamajCallForegroundService.EXTRA_CALL_TYPE).orEmpty().ifBlank { "AUDIO" }
        val isGroupCall = intent.getBooleanExtra(SamajCallForegroundService.EXTRA_IS_GROUP_CALL, false)
        val groupTitle = intent.getStringExtra(SamajCallForegroundService.EXTRA_GROUP_TITLE).orEmpty()

        if (callId.isBlank()) {
            finish()
            return
        }

        // Auto-close this Lock-Screen UI immediately if the caller cancels or the call ends in Firestore
        observeCallCancellation(callId)

        setContent {
            MyApplicationTheme {
                LockScreenIncomingCallUi(
                    callerName = callerName,
                    groupTitle = groupTitle,
                    isGroupCall = isGroupCall,
                    isVideoCall = callType.equals("VIDEO", ignoreCase = true),
                    onAccept = { handleAcceptCall(callId) },
                    onDecline = { handleDeclineCall(callId) }
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching { callStatusListener?.remove() }
        callStatusListener = null
        super.onDestroy()
    }

    private fun configureLockScreenWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun observeCallCancellation(callId: String) {
        runCatching {
            val db = FirebaseSamajRepository.getFirestoreInstance(applicationContext)
            callStatusListener = db.collection("calls").document(callId)
                .addSnapshotListener { snap, _ ->
                    val status = snap?.getString("status").orEmpty()
                    if (snap == null || !snap.exists() || status in listOf("ENDED", "DECLINED", "MISSED")) {
                        SamajCallForegroundService.stopCallService(this)
                        finish()
                    }
                }
        }
    }

    private fun handleAcceptCall(callId: String) {
        SamajCallForegroundService.stopCallService(this)
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val openMainAndAccept = {
            val launchMain = Intent(this, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                putExtra(SamajCallForegroundService.EXTRA_CALL_ACTION, "ACCEPT")
                putExtra(SamajCallForegroundService.EXTRA_CALL_ID, callId)
            }
            startActivity(launchMain)
            finish()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguardManager?.isKeyguardLocked == true) {
            keyguardManager.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() {
                    openMainAndAccept()
                }

                override fun onDismissCancelled() {
                    openMainAndAccept()
                }

                override fun onDismissError() {
                    openMainAndAccept()
                }
            })
        } else {
            openMainAndAccept()
        }
    }

    private fun handleDeclineCall(callId: String) {
        SamajCallForegroundService.stopCallService(this)
        if (callId.isNotBlank()) {
            runCatching {
                val db = FirebaseSamajRepository.getFirestoreInstance(applicationContext)
                db.collection("calls").document(callId).update(
                    mapOf(
                        "status" to "DECLINED",
                        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
            }
        }
        val declineIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(SamajCallForegroundService.EXTRA_CALL_ACTION, "DECLINE")
            putExtra(SamajCallForegroundService.EXTRA_CALL_ID, callId)
        }
        runCatching { startActivity(declineIntent) }
        finish()
    }
}

@Composable
private fun LockScreenIncomingCallUi(
    callerName: String,
    groupTitle: String,
    isGroupCall: Boolean,
    isVideoCall: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lockscreen_ring_pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )
    val displayTitle = if (isGroupCall && groupTitle.isNotBlank()) groupTitle else callerName

    DisposableEffect(Unit) {
        onDispose { }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, Color(0xFF1A060B), Color(0xFF0A0305))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("lock_screen_incoming_call_ui")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isGroupCall) {
                                if (isVideoCall) "लाइव समाज ग्रुप वीडियो कॉल" else "लाइव समाज ग्रुप ऑडियो कॉल"
                            } else {
                                if (isVideoCall) "इनकमिंग समाज वीडियो कॉल (नंबर गोपनीय)" else "इनकमिंग समाज ऑडियो कॉल (नंबर गोपनीय)"
                            },
                            color = BrightGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isGroupCall) {
                        "$callerName द्वारा लाइव ग्रुप कॉल • रिंग हो रही है..."
                    } else {
                        "ओड राजपूत समाज • रिंग हो रही है..."
                    },
                    color = SoftGoldCream,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(172.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(BrightGold.copy(alpha = 0.14f))
                        .border(2.dp, BrightGold.copy(alpha = 0.7f), CircleShape)
                )
                if (isGroupCall) {
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalMaroon, DeepSaffron)))
                            .border(2.5.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "ग्रुप कॉल",
                            tint = BrightGold,
                            modifier = Modifier.size(62.dp)
                        )
                    }
                } else {
                    RoyalMemberAvatar(
                        initials = displayTitle.firstOrNull()?.toString() ?: "ओ",
                        size = 124.dp,
                        isVerified = true
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onDecline,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD32F2F))
                            .testTag("lockscreen_decline_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "कॉल अस्वीकार करें",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "काटें (Decline)",
                        color = SoftGoldCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onAccept,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E7D32))
                            .testTag("lockscreen_accept_call_btn")
                    ) {
                        Icon(
                            imageVector = if (isVideoCall) Icons.Default.Videocam else Icons.Default.Call,
                            contentDescription = "कॉल उठाएं",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isGroupCall) "जुड़ें (Join)" else "उठाएं (Accept)",
                        color = SoftGoldCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
