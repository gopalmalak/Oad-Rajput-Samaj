package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.CallSession
import com.example.model.CallStatus
import com.example.model.CallType
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

private val CallRed = Color(0xFFD32F2F)
private val CallGreen = Color(0xFF2E7D32)
private val CallDarkBg = Color(0xFF14070A)

/**
 * Full-Screen Real In-App Voice & Live Video Call Screen:
 * - Real Firestore signaling states (RINGING -> CONNECTING -> CONNECTED -> ENDED/DECLINED)
 * - Real Android runtime permissions (RECORD_AUDIO, CAMERA, BLUETOOTH_CONNECT on API 31+)
 * - Real Android AudioManager (communication mode, mute, speakerphone, Bluetooth routing)
 * - Real live AudioRecord mic amplitude visualization
 * - Real CameraX PreviewView live front/rear camera stream for Video Calls
 */
@Composable
fun InAppCallScreen(
    callSession: CallSession,
    onAcceptCall: () -> Unit,
    onEndOrDeclineCall: () -> Unit
) {
    val context = LocalContext.current
    val isVideoCall = callSession.callType == CallType.VIDEO

    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(isVideoCall) }
    var isCameraEnabled by remember { mutableStateOf(isVideoCall) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var micAmplitudeLevel by remember { mutableFloatStateOf(0f) }
    var elapsedSeconds by remember(callSession.callId, callSession.status) { mutableIntStateOf(0) }
    var cameraErrorText by remember { mutableStateOf<String?>(null) }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            !isVideoCall ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val requiredPermissions = remember(isVideoCall) {
        buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (isVideoCall) add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasAudioPermission = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        hasCameraPermission = !isVideoCall ||
            grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    // Request runtime audio/camera permissions immediately when entering the call screen
    LaunchedEffect(callSession.callId) {
        val needsAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        val needsCam = isVideoCall && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
        if (needsAudio || needsCam) {
            runCatching { permissionLauncher.launch(requiredPermissions) }
        }
    }

    BackHandler {
        // Prevent accidental swipe-back drop without explicitly tapping End Call
    }

    // Real Android AudioManager communication mode + speaker/mute control
    DisposableEffect(callSession.callId) {
        val audioManager = runCatching {
            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }.getOrNull()
        val previousMode = runCatching { audioManager?.mode ?: AudioManager.MODE_NORMAL }.getOrDefault(AudioManager.MODE_NORMAL)

        runCatching {
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            applyAudioOutputRouting(audioManager, isVideoCall)
            audioManager?.isMicrophoneMute = false
        }

        onDispose {
            runCatching {
                audioManager?.isMicrophoneMute = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    audioManager?.clearCommunicationDevice()
                } else {
                    @Suppress("DEPRECATION")
                    audioManager?.isSpeakerphoneOn = false
                }
                audioManager?.mode = previousMode
            }
        }
    }

    LaunchedEffect(isMuted, isSpeakerOn) {
        runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.isMicrophoneMute = isMuted
            applyAudioOutputRouting(audioManager, isSpeakerOn)
        }
    }

    // Real ringback tone while RINGING (stopped immediately on CONNECTED / ENDED / DECLINED)
    LaunchedEffect(callSession.status) {
        if (callSession.status == CallStatus.RINGING) {
            var toneGen: ToneGenerator? = null
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_VOICE_CALL, 55)
                while (isActive && callSession.status == CallStatus.RINGING) {
                    runCatching { toneGen.startTone(ToneGenerator.TONE_SUP_RINGTONE, 1000) }
                    delay(2800L)
                }
            } catch (t: Throwable) {
                Log.w("InAppCallScreen", "Ringtone tone skipped: ${t.message}")
            } finally {
                runCatching { toneGen?.stopTone() }
                runCatching { toneGen?.release() }
            }
        }
    }

    // Real connected call timer (ticks ONLY when real Firestore call status is CONNECTED)
    LaunchedEffect(callSession.callId, callSession.status, callSession.connectedAtMillis) {
        if (callSession.status == CallStatus.CONNECTED) {
            val startAt = if (callSession.connectedAtMillis > 0L) callSession.connectedAtMillis else System.currentTimeMillis()
            while (isActive) {
                elapsedSeconds = ((System.currentTimeMillis() - startAt).coerceAtLeast(0L) / 1000L).toInt()
                delay(1000L)
            }
        } else {
            elapsedSeconds = 0
        }
    }

    // Real live microphone amplitude reading via Android AudioRecord when audio permission granted & unmuted
    LaunchedEffect(hasAudioPermission, isMuted, callSession.status) {
        if (!hasAudioPermission || isMuted || callSession.status == CallStatus.ENDED || callSession.status == CallStatus.DECLINED) {
            micAmplitudeLevel = 0f
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            var recorder: AudioRecord? = null
            try {
                val sampleRate = 8000
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf > 0) {
                    @SuppressLint("MissingPermission")
                    val created = AudioRecord(
                        MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        minBuf
                    )
                    if (created.state == AudioRecord.STATE_INITIALIZED) {
                        recorder = created
                        created.startRecording()
                        val buffer = ShortArray(minBuf / 2)
                        while (isActive) {
                            val read = created.read(buffer, 0, buffer.size)
                            if (read > 0) {
                                var peak = 0
                                for (i in 0 until read) {
                                    val v = abs(buffer[i].toInt())
                                    if (v > peak) peak = v
                                }
                                val normalized = (peak / 18000f).coerceIn(0f, 1f)
                                micAmplitudeLevel = normalized
                            }
                            delay(90L)
                        }
                    } else {
                        created.release()
                    }
                }
            } catch (t: Throwable) {
                Log.w("InAppCallScreen", "AudioRecord telemetry warning: ${t.message}")
            } finally {
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
                micAmplitudeLevel = 0f
            }
        }
    }

    val animatedVoiceRingScale by animateFloatAsState(
        targetValue = 1f + (micAmplitudeLevel * 0.24f),
        label = "voice_ring_scale"
    )

    val formattedDuration = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, CallDarkBg, Color(0xFF0A0507))
                )
            )
            .testTag("in_app_call_screen")
    ) {
        // 1. LIVE CAMERA PREVIEW BACKGROUND (FOR VIDEO CALLS WHEN CAMERA GRANTED & ENABLED)
        if (isVideoCall && isCameraEnabled && hasCameraPermission) {
            _LiveCameraXPreview(
                useFrontCamera = useFrontCamera,
                onCameraError = { msg -> cameraErrorText = msg },
                modifier = Modifier.fillMaxSize()
            )
            // Subtle readability scrim over live video feed
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 2. TOP CALL HEADER & LIVE SIGNALING STATUS
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isVideoCall) Icons.Default.Videocam else Icons.Default.Call,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (callSession.isGroupCall) {
                                "समाज ग्रुप ${callSession.callType.hindiLabel}"
                            } else {
                                "ओड राजपूत समाज • ${callSession.callType.hindiLabel}"
                            },
                            color = BrightGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = callSession.displayPeerTitle,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                val statusText = when (callSession.status) {
                    CallStatus.CONNECTED -> "🟢 ${callSession.status.hindiLabel} • $formattedDuration"
                    CallStatus.CONNECTING -> "🟡 ${callSession.status.hindiLabel}"
                    CallStatus.RINGING -> if (callSession.isIncoming) "📲 इनकमिंग कॉल आ रही है..." else "📞 ${callSession.status.hindiLabel}"
                    CallStatus.DECLINED -> "🔴 ${callSession.status.hindiLabel}"
                    CallStatus.ENDED -> "🔴 ${callSession.status.hindiLabel}"
                    CallStatus.MISSED -> "🔴 ${callSession.status.hindiLabel}"
                }

                Surface(
                    color = when (callSession.status) {
                        CallStatus.CONNECTED -> CallGreen.copy(alpha = 0.85f)
                        CallStatus.RINGING, CallStatus.CONNECTING -> SaffronPrimary.copy(alpha = 0.85f)
                        else -> CallRed.copy(alpha = 0.85f)
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                if (callSession.isGroupCall && callSession.activeParticipantNames.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        items(callSession.activeParticipantNames) { participantName ->
                            Surface(
                                color = Color.Black.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "👤 $participantName",
                                    color = SoftGoldCream,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. CENTER AVATAR / VOICE ACTIVITY / PERMISSION REQUEST BANNER
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isVideoCall || !isCameraEnabled || !hasCameraPermission) {
                    Box(contentAlignment = Alignment.Center) {
                        // Real-time audio amplitude reactive aura
                        Box(
                            modifier = Modifier
                                .size(152.dp)
                                .scale(animatedVoiceRingScale)
                                .clip(CircleShape)
                                .background(
                                    BrightGold.copy(alpha = if (isMuted) 0.08f else 0.16f + micAmplitudeLevel * 0.28f)
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (callSession.status == CallStatus.CONNECTED) PrivacyGreen else BrightGold,
                                    shape = CircleShape
                                )
                        )
                        if (callSession.isGroupCall) {
                            Box(
                                modifier = Modifier
                                    .size(118.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(RoyalMaroon, DeepSaffron)))
                                    .border(2.5.dp, BrightGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = "Group Call",
                                    tint = BrightGold,
                                    modifier = Modifier.size(58.dp)
                                )
                            }
                        } else {
                            RoyalMemberAvatar(
                                initials = callSession.displayPeerTitle.firstOrNull()?.toString() ?: "ओ",
                                size = 118.dp,
                                isVerified = true,
                                photoUrl = callSession.displayPeerPhotoUrl
                            )
                        }
                    }
                }

                if (!hasAudioPermission || (isVideoCall && !hasCameraPermission)) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, BrightGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isVideoCall) {
                                    "लाइव वीडियो कॉल के लिए माइक्रोफोन व कैमरा अनुमति आवश्यक है"
                                } else {
                                    "वॉइस कॉल के लिए माइक्रोफोन अनुमति आवश्यक है"
                                },
                                color = SoftGoldCream,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { runCatching { permissionLauncher.launch(requiredPermissions) } },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("call_grant_permissions_button")
                            ) {
                                Text("अनुमति दें (Grant Permission)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                if (!cameraErrorText.isNullOrBlank()) {
                    Text(
                        text = cameraErrorText.orEmpty(),
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Live Firestore signaling confirmation pill
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = buildString {
                            append("🔐 लाइव Firebase सिग्नलिंग")
                            if (callSession.iceCandidatesCount > 0) {
                                append(" • ICE: ${callSession.iceCandidatesCount}")
                            }
                            if (isMuted) append(" • माइक म्यूट")
                        },
                        color = SoftGoldCream.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // 4. BOTTOM CALL CONTROLS BAR
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.62f),
                border = BorderStroke(1.2.dp, BrightGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Incoming Call Accept / Decline row when still ringing
                    if (callSession.isIncoming && callSession.status == CallStatus.RINGING) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            _CallControlCircleButton(
                                icon = Icons.Default.CallEnd,
                                label = "अस्वीकार",
                                containerColor = CallRed,
                                onClick = onEndOrDeclineCall,
                                testTag = "call_decline_button"
                            )
                            _CallControlCircleButton(
                                icon = if (isVideoCall) Icons.Default.Videocam else Icons.Default.Call,
                                label = "रिसीव करें",
                                containerColor = CallGreen,
                                onClick = onAcceptCall,
                                testTag = "call_accept_button"
                            )
                        }
                    } else {
                        // Active / Outgoing Call Controls: Mute, Speaker, Video Toggle, Camera Switch, End Call
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            _CallControlCircleButton(
                                icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                label = if (isMuted) "अनम्यूट" else "म्यूट",
                                containerColor = if (isMuted) Color.White else Color.White.copy(alpha = 0.18f),
                                iconTint = if (isMuted) DeepMaroon else Color.White,
                                onClick = { isMuted = !isMuted },
                                testTag = "call_mute_button"
                            )

                            _CallControlCircleButton(
                                icon = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                                label = if (isSpeakerOn) "स्पीकर ऑन" else "स्पीकर",
                                containerColor = if (isSpeakerOn) BrightGold else Color.White.copy(alpha = 0.18f),
                                iconTint = if (isSpeakerOn) DeepMaroon else Color.White,
                                onClick = { isSpeakerOn = !isSpeakerOn },
                                testTag = "call_speaker_button"
                            )

                            if (isVideoCall) {
                                _CallControlCircleButton(
                                    icon = if (isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                    label = if (isCameraEnabled) "कैमरा बंद" else "कैमरा ऑन",
                                    containerColor = if (!isCameraEnabled) Color.White else Color.White.copy(alpha = 0.18f),
                                    iconTint = if (!isCameraEnabled) DeepMaroon else Color.White,
                                    onClick = { isCameraEnabled = !isCameraEnabled },
                                    testTag = "call_video_toggle_button"
                                )

                                _CallControlCircleButton(
                                    icon = Icons.Default.Cameraswitch,
                                    label = "कैमरा बदलें",
                                    containerColor = Color.White.copy(alpha = 0.18f),
                                    iconTint = Color.White,
                                    onClick = { useFrontCamera = !useFrontCamera },
                                    testTag = "call_camera_switch_button"
                                )
                            }

                            _CallControlCircleButton(
                                icon = Icons.Default.CallEnd,
                                label = "कॉल काटें",
                                containerColor = CallRed,
                                iconTint = Color.White,
                                onClick = onEndOrDeclineCall,
                                testTag = "call_end_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating Incoming Call Popup Dialog shown anywhere in the app when another member initiates a real Firestore call.
 */
@Composable
fun IncomingCallOverlayDialog(
    callSession: CallSession,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val isVideo = callSession.callType == CallType.VIDEO
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepMaroon),
            border = BorderStroke(2.dp, BrightGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("incoming_call_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (callSession.isGroupCall) {
                        "📞 लाइव ग्रुप ${callSession.callType.hindiLabel}"
                    } else {
                        "📞 इनकमिंग ${callSession.callType.hindiLabel}"
                    },
                    color = BrightGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                RoyalMemberAvatar(
                    initials = callSession.displayPeerTitle.firstOrNull()?.toString() ?: "ओ",
                    size = 76.dp,
                    isVerified = true,
                    photoUrl = callSession.displayPeerPhotoUrl
                )

                Text(
                    text = callSession.displayPeerTitle,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                if (callSession.isGroupCall && callSession.callerName.isNotBlank()) {
                    Text(
                        text = "${callSession.callerName} द्वारा प्रारंभ",
                        color = SoftGoldCream,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    _CallControlCircleButton(
                        icon = Icons.Default.CallEnd,
                        label = "अस्वीकार",
                        containerColor = CallRed,
                        onClick = onDecline,
                        testTag = "incoming_call_decline_btn"
                    )
                    _CallControlCircleButton(
                        icon = if (isVideo) Icons.Default.Videocam else Icons.Default.Call,
                        label = if (callSession.isGroupCall) "जुड़ें (Join)" else "उठाएं (Accept)",
                        containerColor = CallGreen,
                        onClick = onAccept,
                        testTag = "incoming_call_accept_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun _CallControlCircleButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(containerColor)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(25.dp)
            )
        }
        Text(
            text = label,
            color = SoftGoldCream,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun _LiveCameraXPreview(
    useFrontCamera: Boolean,
    onCameraError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(useFrontCamera, lifecycleOwner) {
        var cameraProvider: ProcessCameraProvider? = null
        val providerFuture = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        val mainExecutor = ContextCompat.getMainExecutor(context)

        providerFuture?.addListener(
            {
                try {
                    val provider = providerFuture.get()
                    cameraProvider = provider
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val preferredSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val selector = when {
                        provider.hasCamera(preferredSelector) -> preferredSelector
                        provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }
                    provider.unbindAll()
                    if (selector != null) {
                        provider.bindToLifecycle(lifecycleOwner, selector, preview)
                        onCameraError(null)
                    } else {
                        onCameraError("इस डिवाइस में कैमरा उपलब्ध नहीं है।")
                    }
                } catch (t: Throwable) {
                    Log.w("InAppCallScreen", "CameraX bind error: ${t.message}")
                    onCameraError("कैमरा प्रारंभ नहीं हो सका — ऑडियो कॉल जारी है।")
                }
            },
            mainExecutor
        )

        onDispose {
            runCatching { cameraProvider?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

private fun applyAudioOutputRouting(audioManager: AudioManager?, enableSpeaker: Boolean) {
    if (audioManager == null) return
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val devices = audioManager.availableCommunicationDevices
            val targetDevice = if (enableSpeaker) {
                devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            } else {
                devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
                } ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
            }
            if (targetDevice != null) {
                audioManager.setCommunicationDevice(targetDevice)
            } else {
                audioManager.clearCommunicationDevice()
            }
        } else {
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = enableSpeaker
        }
    }
}
