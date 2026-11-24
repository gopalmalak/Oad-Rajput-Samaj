package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.call.WebRtcCallEngine
import com.example.model.CallSession
import com.example.model.CallSignalMessage
import com.example.model.CallStatus
import com.example.model.CallType
import com.example.model.SamajMember
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.webrtc.EglBase
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import java.util.Locale

private val CallRed = Color(0xFFD32F2F)
private val CallGreen = Color(0xFF2E7D32)
private val CallDarkBg = Color(0xFF14070A)

/**
 * Full-Screen Real Two-Way WebRTC Voice & Video Call Screen:
 * - Genuine WebRTC PeerConnection + JavaAudioDeviceModule (hardware AEC + NS) for two-way voice.
 * - Genuine WebRTC Camera2Enumerator + SurfaceViewRenderer for two-way video (remote full-screen / grid + local PiP).
 * - Real Firestore SDP Offer/Answer + ICE candidate signaling for both 1-on-1 & State/District Group calls.
 * - Real Group Call member status counters: Total, Joined, Remaining + live participant chips.
 * - Strict phone-number privacy: phone numbers are never shown on call UI.
 */
@Composable
fun InAppCallScreen(
    callSession: CallSession,
    currentUserUid: String = "",
    currentUserName: String = "",
    webRtcSignals: List<CallSignalMessage> = emptyList(),
    onSendWebRtcSignal: (CallSignalMessage) -> Unit = {},
    onPeerConnected: () -> Unit = {},
    onAudioPermissionGranted: () -> Unit = {},
    allMembers: List<SamajMember> = emptyList(),
    onAcceptCall: () -> Unit,
    onEndOrDeclineCall: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isVideoCall = callSession.callType == CallType.VIDEO
    val resolvedLocalUid = currentUserUid.ifBlank {
        if (callSession.isIncoming) callSession.calleeUid else callSession.callerUid
    }
    val resolvedLocalName = currentUserName.ifBlank {
        if (callSession.isIncoming) callSession.calleeName else callSession.callerName
    }
    val latestSendSignal by rememberUpdatedState(onSendWebRtcSignal)
    val latestOnPeerConnected by rememberUpdatedState(onPeerConnected)
    val latestOnAudioPermissionGranted by rememberUpdatedState(onAudioPermissionGranted)

    var isMuted by remember(callSession.callId) { mutableStateOf(false) }
    var isSpeakerOn by remember(callSession.callId) { mutableStateOf(isVideoCall) }
    var isCameraEnabled by remember(callSession.callId) { mutableStateOf(isVideoCall) }
    var elapsedSeconds by remember(callSession.callId, callSession.status) { mutableIntStateOf(0) }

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

    // Real Two-Way WebRTC Engine lifecycle-scoped to callId
    val webRtcEngine = remember(callSession.callId, resolvedLocalUid, callSession.callType) {
        WebRtcCallEngine(
            context = context.applicationContext,
            localUid = resolvedLocalUid.ifBlank { "member_local" },
            localUserName = resolvedLocalName.ifBlank { "समाज सदस्य" },
            callType = callSession.callType,
            onSendSignal = { signal -> latestSendSignal(signal) },
            onPeerConnected = { latestOnPeerConnected() }
        )
    }
    val engineState by webRtcEngine.state.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioNowGranted = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camNowGranted = !isVideoCall ||
            grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasAudioPermission = audioNowGranted
        hasCameraPermission = camNowGranted
        runCatching { webRtcEngine.startLocalMedia() }
        if (audioNowGranted) {
            latestOnAudioPermissionGranted()
            runCatching {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
                audioManager?.isMicrophoneMute = isMuted
                applyAudioOutputRouting(audioManager, isSpeakerOn)
            }
        }
    }

    // Re-check permissions when returning from Android Settings during an active call
    DisposableEffect(lifecycleOwner, isVideoCall) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val audioNow = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                val camNow = !isVideoCall ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                if (audioNow != hasAudioPermission || camNow != hasCameraPermission) {
                    hasAudioPermission = audioNow
                    hasCameraPermission = camNow
                    runCatching { webRtcEngine.startLocalMedia() }
                    if (audioNow) latestOnAudioPermissionGranted()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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
        // Prevent accidental swipe-back drop without tapping End Call
    }

    DisposableEffect(webRtcEngine) {
        onDispose {
            runCatching { webRtcEngine.release() }
        }
    }

    // Always initialize WebRTC engine immediately (and attach mic/camera tracks as soon as permissions are granted)
    LaunchedEffect(webRtcEngine, hasAudioPermission, hasCameraPermission) {
        runCatching { webRtcEngine.startLocalMedia() }
    }

    // Sync mute and camera enabled state with WebRTC engine
    LaunchedEffect(webRtcEngine, isMuted) {
        runCatching { webRtcEngine.setMicrophoneMuted(isMuted) }
    }
    LaunchedEffect(webRtcEngine, isCameraEnabled) {
        if (isVideoCall) {
            runCatching { webRtcEngine.setVideoEnabled(isCameraEnabled) }
        }
    }

    // Sync active remote peers whenever call connects or group participants join/leave
    val remoteActivePeerUids = remember(
        callSession.status,
        callSession.isGroupCall,
        callSession.isIncoming,
        callSession.callerUid,
        callSession.calleeUid,
        callSession.activeParticipantUids,
        resolvedLocalUid
    ) {
        if (callSession.status != CallStatus.CONNECTED && callSession.status != CallStatus.CONNECTING) {
            emptyList()
        } else if (callSession.isGroupCall) {
            callSession.activeParticipantUids.filter { it.isNotBlank() && it != resolvedLocalUid }.distinct()
        } else {
            val peer = if (callSession.callerUid == resolvedLocalUid) callSession.calleeUid else callSession.callerUid
            listOf(peer).filter { it.isNotBlank() && it != resolvedLocalUid }
        }
    }

    LaunchedEffect(webRtcEngine, engineState.isInitialized, remoteActivePeerUids, callSession.status) {
        if (engineState.isInitialized &&
            (callSession.status == CallStatus.CONNECTED || callSession.status == CallStatus.CONNECTING)
        ) {
            webRtcEngine.syncActivePeers(
                remotePeerUids = remoteActivePeerUids,
                isGroupCall = callSession.isGroupCall,
                isCallerForOneToOne = !callSession.isGroupCall && callSession.callerUid == resolvedLocalUid
            )
        }
    }

    // Feed real Firestore WebRTC SDP Offer/Answer & ICE candidate signals into engine
    LaunchedEffect(webRtcEngine, engineState.isInitialized, webRtcSignals) {
        if (engineState.isInitialized && webRtcSignals.isNotEmpty()) {
            webRtcEngine.handleIncomingSignals(webRtcSignals)
        }
    }

    // Real Android AudioManager communication mode + speaker/earpiece/Bluetooth routing + AudioFocus + hardware volume key binding
    DisposableEffect(callSession.callId) {
        val activity = context.findHostActivity()
        val previousVolumeStream = runCatching { activity?.volumeControlStream ?: AudioManager.USE_DEFAULT_STREAM_TYPE }
            .getOrDefault(AudioManager.USE_DEFAULT_STREAM_TYPE)
        runCatching { activity?.volumeControlStream = AudioManager.STREAM_VOICE_CALL }

        val audioManager = runCatching {
            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }.getOrNull()
        val previousMode = runCatching { audioManager?.mode ?: AudioManager.MODE_NORMAL }.getOrDefault(AudioManager.MODE_NORMAL)

        val audioFocusRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playbackAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(playbackAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { }
                .build()
        } else null

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioFocusRequest != null) {
                audioManager?.requestAudioFocus(audioFocusRequest)
            } else {
                @Suppress("DEPRECATION")
                audioManager?.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            audioManager?.isMicrophoneMute = false
            applyAudioOutputRouting(audioManager, isVideoCall)
        }

        onDispose {
            runCatching {
                activity?.volumeControlStream = previousVolumeStream
                audioManager?.isMicrophoneMute = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    audioManager?.clearCommunicationDevice()
                } else {
                    @Suppress("DEPRECATION")
                    if (audioManager?.isBluetoothScoOn == true) {
                        audioManager.stopBluetoothSco()
                        audioManager.isBluetoothScoOn = false
                    }
                    @Suppress("DEPRECATION")
                    audioManager?.isSpeakerphoneOn = false
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioFocusRequest != null) {
                    audioManager?.abandonAudioFocusRequest(audioFocusRequest)
                } else {
                    @Suppress("DEPRECATION")
                    audioManager?.abandonAudioFocus(null)
                }
                audioManager?.mode = previousMode
            }
        }
    }

    // Re-assert MODE_IN_COMMUNICATION, mute, and speaker/earpiece routing on toggle, on call connect, and on ICE connect
    LaunchedEffect(isMuted, isSpeakerOn, callSession.status, engineState.connectedPeerUids.size) {
        runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            audioManager?.isMicrophoneMute = isMuted
            applyAudioOutputRouting(audioManager, isSpeakerOn)
        }
    }

    // Outgoing ringback tone while RINGING (stopped immediately on CONNECTED/ENDED/DECLINED)
    LaunchedEffect(callSession.status, callSession.isIncoming) {
        if (callSession.status == CallStatus.RINGING && !callSession.isIncoming) {
            var toneGen: ToneGenerator? = null
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_VOICE_CALL, 55)
                while (isActive && callSession.status == CallStatus.RINGING) {
                    runCatching { toneGen.startTone(ToneGenerator.TONE_SUP_RINGTONE, 1000) }
                    delay(2800L)
                }
            } catch (t: Throwable) {
                Log.w("InAppCallScreen", "Ringback tone skipped: ${t.message}")
            } finally {
                runCatching { toneGen?.stopTone() }
                runCatching { toneGen?.release() }
            }
        }
    }

    // Real connected call duration timer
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

    val formattedDuration = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    // Compute real waiting/remaining member names for State & District Group Calls
    val remainingInvitedNames = remember(
        callSession.isGroupCall,
        callSession.invitedParticipantNames,
        callSession.participantUids,
        callSession.activeParticipantUids,
        callSession.activeParticipantNames,
        allMembers
    ) {
        if (!callSession.isGroupCall) {
            emptyList()
        } else {
            val joinedUidSet = callSession.activeParticipantUids.toSet()
            val joinedNameSet = callSession.activeParticipantNames.map { it.trim().lowercase() }.toSet()
            val memberNameByUid = allMembers.associate { it.uid to it.fullName }

            val fromInvitedNames = callSession.invitedParticipantNames.filter { name ->
                name.isNotBlank() && name.trim().lowercase() !in joinedNameSet
            }
            if (fromInvitedNames.isNotEmpty()) {
                fromInvitedNames.distinct()
            } else {
                callSession.participantUids
                    .filter { it.isNotBlank() && it !in joinedUidSet }
                    .mapNotNull { uid -> memberNameByUid[uid]?.takeIf { it.isNotBlank() } }
                    .distinct()
            }
        }
    }

    val remoteVideoEntries = remember(engineState.remoteVideoTracks) {
        engineState.remoteVideoTracks.entries.toList()
    }
    val localVideoTrack = engineState.localVideoTrack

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
        // 1. LIVE TWO-WAY WEBRTC VIDEO STAGE
        if (isVideoCall) {
            if (remoteVideoEntries.isNotEmpty()) {
                if (remoteVideoEntries.size == 1) {
                    _WebRtcVideoRendererView(
                        videoTrack = remoteVideoEntries.first().value,
                        eglBaseContext = webRtcEngine.eglBase.eglBaseContext,
                        mirror = false,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Responsive Multi-Peer Group Video Grid (up to 4 simultaneous live tiles)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 150.dp, bottom = 140.dp, start = 8.dp, end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        remoteVideoEntries.take(4).chunked(2).forEach { rowEntries ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowEntries.forEach { (peerUid, track) ->
                                    val peerLabel = allMembers.firstOrNull { it.uid == peerUid }?.fullName
                                        ?: callSession.activeParticipantNames.firstOrNull()
                                        ?: "सदस्य"
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.2.dp, HeritageGold, RoundedCornerShape(14.dp))
                                    ) {
                                        _WebRtcVideoRendererView(
                                            videoTrack = track,
                                            eglBaseContext = webRtcEngine.eglBase.eglBaseContext,
                                            mirror = false,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                text = peerLabel,
                                                color = Color.White,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (isCameraEnabled && hasCameraPermission && localVideoTrack != null) {
                // While waiting for remote video track to arrive, show full-screen local camera stream
                _WebRtcVideoRendererView(
                    videoTrack = localVideoTrack,
                    eglBaseContext = webRtcEngine.eglBase.eglBaseContext,
                    mirror = engineState.isUsingFrontCamera,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Readability scrim over video stage
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            )

            // Picture-in-Picture Local Camera Preview when remote video is active
            if (remoteVideoEntries.isNotEmpty() && isCameraEnabled && hasCameraPermission && localVideoTrack != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 16.dp, bottom = 128.dp)
                        .width(106.dp)
                        .height(148.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.dp, BrightGold, RoundedCornerShape(14.dp))
                ) {
                    _WebRtcVideoRendererView(
                        videoTrack = localVideoTrack,
                        eglBaseContext = webRtcEngine.eglBase.eglBaseContext,
                        mirror = engineState.isUsingFrontCamera,
                        isOverlay = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = "आप (You)",
                            color = BrightGold,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 2. TOP CALL HEADER, LIVE STATUS & STATE/DISTRICT GROUP MEMBER COUNTS
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.50f),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.75f))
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = callSession.displayPeerTitle,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                val statusText = when (callSession.status) {
                    CallStatus.CONNECTED -> {
                        val peerNote = if (engineState.connectedPeerUids.isNotEmpty()) "लाइव WebRTC" else callSession.status.hindiLabel
                        "🟢 $peerNote • $formattedDuration"
                    }
                    CallStatus.CONNECTING -> "🟡 ${callSession.status.hindiLabel}"
                    CallStatus.RINGING -> if (callSession.isIncoming) "📲 इनकमिंग कॉल आ रही है..." else "📞 ${callSession.status.hindiLabel}"
                    CallStatus.DECLINED -> "🔴 ${callSession.status.hindiLabel}"
                    CallStatus.ENDED -> "🔴 ${callSession.status.hindiLabel}"
                    CallStatus.MISSED -> "🔴 ${callSession.status.hindiLabel}"
                }

                Surface(
                    color = when (callSession.status) {
                        CallStatus.CONNECTED -> CallGreen.copy(alpha = 0.88f)
                        CallStatus.RINGING, CallStatus.CONNECTING -> SaffronPrimary.copy(alpha = 0.88f)
                        else -> CallRed.copy(alpha = 0.88f)
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                // STATE & DISTRICT GROUP CALL REAL-TIME MEMBER COUNTS & PARTICIPANT LIST
                if (callSession.isGroupCall) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, HeritageGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("group_call_member_stats_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                _GroupCallCountBadge(
                                    label = "कुल सदस्य",
                                    count = callSession.resolvedTotalGroupCount,
                                    accentColor = BrightGold,
                                    testTag = "group_call_total_count"
                                )
                                _GroupCallCountBadge(
                                    label = "जुड़ चुके",
                                    count = callSession.joinedMembersCount,
                                    accentColor = Color(0xFF69F0AE),
                                    testTag = "group_call_joined_count"
                                )
                                _GroupCallCountBadge(
                                    label = "बाकी सदस्य",
                                    count = callSession.remainingGroupMembersCount,
                                    accentColor = Color(0xFFFFCC80),
                                    testTag = "group_call_remaining_count"
                                )
                            }

                            val joinedList = remember(callSession.activeParticipantNames, callSession.activeParticipantUids, allMembers) {
                                val fromNames = callSession.activeParticipantNames.filter { it.isNotBlank() }
                                if (fromNames.isNotEmpty()) {
                                    fromNames.distinct()
                                } else {
                                    val memberMap = allMembers.associate { it.uid to it.fullName }
                                    val mapped = callSession.activeParticipantUids.mapNotNull { uid -> memberMap[uid]?.takeIf { it.isNotBlank() } }
                                    if (mapped.isNotEmpty()) mapped.distinct() else listOf("आप (You)")
                                }
                            }

                            // 1. Live Joined Members
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "🟢 जुड़ चुके सदस्य (${callSession.joinedMembersCount}):",
                                    color = Color(0xFF69F0AE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    items(joinedList) { joinedName ->
                                        Surface(
                                            color = CallGreen.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, Color(0xFF69F0AE).copy(alpha = 0.7f))
                                        ) {
                                            Text(
                                                text = "🟢 $joinedName",
                                                color = Color.White,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Remaining Members Waiting to Join
                            if (callSession.remainingGroupMembersCount > 0 || remainingInvitedNames.isNotEmpty()) {
                                val waitingList = if (remainingInvitedNames.isNotEmpty()) {
                                    remainingInvitedNames
                                } else {
                                    List(callSession.remainingGroupMembersCount) { idx -> "समाज सदस्य #${idx + 1}" }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "⏳ बाकी सदस्य (${callSession.remainingGroupMembersCount}):",
                                        color = Color(0xFFFFCC80),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                    ) {
                                        items(waitingList.take(24)) { waitingName ->
                                            Surface(
                                                color = Color.White.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, SoftGoldCream.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = "⏳ $waitingName",
                                                    color = SoftGoldCream,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. CENTER AVATAR / PERMISSION PROMPT / WEBRTC TELEMETRY PILL
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val showCenterAvatar = !isVideoCall ||
                    (remoteVideoEntries.isEmpty() && (!isCameraEnabled || !hasCameraPermission || localVideoTrack == null))

                if (showCenterAvatar) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(144.dp)
                                .clip(CircleShape)
                                .background(
                                    BrightGold.copy(
                                        alpha = if (engineState.connectedPeerUids.isNotEmpty()) 0.22f else 0.12f
                                    )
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
                                    .size(114.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(RoyalMaroon, DeepSaffron)))
                                    .border(2.5.dp, BrightGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = "Group Call",
                                    tint = BrightGold,
                                    modifier = Modifier.size(56.dp)
                                )
                            }
                        } else {
                            RoyalMemberAvatar(
                                initials = callSession.displayPeerTitle.firstOrNull()?.toString() ?: "ओ",
                                size = 114.dp,
                                isVerified = true,
                                photoUrl = callSession.displayPeerPhotoUrl
                            )
                        }
                    }
                }

                if (!hasAudioPermission || (isVideoCall && !hasCameraPermission)) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, BrightGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isVideoCall) {
                                    "दो-तरफ़ा वीडियो कॉल के लिए माइक्रोफोन व कैमरा अनुमति आवश्यक है"
                                } else {
                                    "दो-तरफ़ा वॉइस कॉल के लिए माइक्रोफोन अनुमति आवश्यक है"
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

                if (!engineState.lastError.isNullOrBlank()) {
                    Text(
                        text = engineState.lastError.orEmpty(),
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = buildString {
                            append("🔒 नंबर गोपनीय • ")
                            append(engineState.iceStatusLabel)
                            if (engineState.connectedPeerUids.isNotEmpty()) {
                                append(" (${engineState.connectedPeerUids.size} लाइव)")
                            }
                            if (isMuted) append(" • माइक म्यूट")
                        },
                        color = SoftGoldCream,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // 4. BOTTOM CALL CONTROLS BAR
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.68f),
                border = BorderStroke(1.2.dp, BrightGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                                label = if (callSession.isGroupCall) "जुड़ें (Join)" else "रिसीव करें",
                                containerColor = CallGreen,
                                onClick = onAcceptCall,
                                testTag = "call_accept_button"
                            )
                        }
                    } else {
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
                                icon = if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeDown,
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
                                    onClick = { webRtcEngine.switchCamera() },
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

@Composable
private fun _GroupCallCountBadge(
    label: String,
    count: Int,
    accentColor: Color,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = "$count",
            color = accentColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = SoftGoldCream,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun _WebRtcVideoRendererView(
    videoTrack: VideoTrack,
    eglBaseContext: EglBase.Context,
    mirror: Boolean,
    isOverlay: Boolean = false,
    modifier: Modifier = Modifier
) {
    var rendererRef by remember { mutableStateOf<SurfaceViewRenderer?>(null) }

    DisposableEffect(videoTrack, rendererRef) {
        val renderer = rendererRef
        if (renderer != null) {
            runCatching { videoTrack.addSink(renderer) }
        }
        onDispose {
            if (renderer != null) {
                runCatching { videoTrack.removeSink(renderer) }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { rendererRef?.release() }
            rendererRef = null
        }
    }

    AndroidView(
        factory = { ctx ->
            SurfaceViewRenderer(ctx).apply {
                runCatching {
                    init(eglBaseContext, null)
                    setEnableHardwareScaler(true)
                    setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                    setMirror(mirror)
                    if (isOverlay) {
                        setZOrderMediaOverlay(true)
                    }
                }
                rendererRef = this
                runCatching { videoTrack.addSink(this) }
            }
        },
        update = { view ->
            runCatching { view.setMirror(mirror) }
        },
        modifier = modifier
    )
}

/**
 * Floating Incoming Call Popup Dialog shown in-app whenever another member initiates a real call.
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
                if (callSession.isGroupCall) {
                    Text(
                        text = buildString {
                            if (callSession.callerName.isNotBlank()) {
                                append("${callSession.callerName} द्वारा प्रारंभ • ")
                            }
                            append("जुड़ चुके: ${callSession.joinedMembersCount}/${callSession.resolvedTotalGroupCount}")
                        },
                        color = SoftGoldCream,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "🔒 मोबाइल नंबर गोपनीय • दो-तरफ़ा सुरक्षित ऐप कॉल",
                    color = Color(0xFFA5D6A7),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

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

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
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
                        it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                        it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                        it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                } ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
            }
            val routed = if (targetDevice != null) {
                audioManager.setCommunicationDevice(targetDevice)
            } else {
                audioManager.clearCommunicationDevice()
                false
            }
            if (!routed) {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = enableSpeaker
            }
        } else {
            @Suppress("DEPRECATION")
            if (!enableSpeaker && audioManager.isBluetoothScoAvailableOffCall) {
                runCatching {
                    audioManager.startBluetoothSco()
                    audioManager.isBluetoothScoOn = true
                }
            } else {
                runCatching {
                    if (audioManager.isBluetoothScoOn) {
                        audioManager.stopBluetoothSco()
                        audioManager.isBluetoothScoOn = false
                    }
                }
            }
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = enableSpeaker
        }
    }
}
