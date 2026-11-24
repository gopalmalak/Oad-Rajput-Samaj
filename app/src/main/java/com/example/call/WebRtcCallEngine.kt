package com.example.call

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.model.CallSignalMessage
import com.example.model.CallType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.MediaStreamTrack
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.audio.JavaAudioDeviceModule
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class WebRtcCallState(
    val isInitialized: Boolean = false,
    val hasLocalAudioTrack: Boolean = false,
    val remoteAudioPeerUids: Set<String> = emptySet(),
    val localVideoTrack: VideoTrack? = null,
    val remoteVideoTracks: Map<String, VideoTrack> = emptyMap(),
    val connectedPeerUids: Set<String> = emptySet(),
    val iceStatusLabel: String = "कॉल तैयार हो रही है...",
    val isUsingFrontCamera: Boolean = true,
    val isMicMuted: Boolean = false,
    val isVideoEnabled: Boolean = false,
    val lastError: String? = null
)

/**
 * Production Two-Way WebRTC Audio & Video Call Engine for Oad Rajput Samaj.
 *
 * Key guarantees:
 * - Single-threaded sequential signaling executor eliminates SDP/ICE concurrency races.
 * - Clean UNIFIED_PLAN transceiver & track management (zero duplicate empty audio m-lines).
 * - Proper JavaAudioDeviceModule with VOICE_COMMUNICATION source/attributes + AEC/NS + explicit unmute.
 * - Strict 1-on-1 caller-only offer initiation + Group Call deterministic UID mesh + Perfect Negotiation glare rollback.
 * - Dynamic mid-call microphone/camera attachment & renegotiation if runtime permission is granted during the call.
 * - STUN + public TURN relay fallback + automatic ICE restart for Indian 4G/5G carrier NATs.
 */
class WebRtcCallEngine(
    context: Context,
    private val localUid: String,
    private val localUserName: String,
    private val callType: CallType,
    private val onSendSignal: (CallSignalMessage) -> Unit,
    private val onPeerConnected: () -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val signalExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SamajWebRtcSignalThread").apply { isDaemon = true }
    }
    private val signalDispatcher = signalExecutor.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + signalDispatcher)
    private val released = AtomicBoolean(false)

    val eglBase: EglBase = EglBase.create()

    private val _state = MutableStateFlow(
        WebRtcCallState(isVideoEnabled = callType == CallType.VIDEO)
    )
    val state: StateFlow<WebRtcCallState> = _state.asStateFlow()

    private var peerConnectionFactory: PeerConnectionFactory? = null
    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var localAudioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private var localVideoSource: VideoSource? = null
    private var localVideoTrack: VideoTrack? = null
    private var videoCapturer: CameraVideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null

    private val peerConnections = ConcurrentHashMap<String, PeerConnection>()
    private val remoteAudioTracks = ConcurrentHashMap<String, AudioTrack>()
    private val pendingIceCandidates = ConcurrentHashMap<String, MutableList<IceCandidate>>()
    private val remoteDescriptionApplied = ConcurrentHashMap<String, Boolean>()
    private val offeredPeers = ConcurrentHashMap.newKeySet<String>()
    private val makingOfferPeers = ConcurrentHashMap.newKeySet<String>()
    private val iceRestartAttemptedPeers = ConcurrentHashMap.newKeySet<String>()
    private val processedSignalIds = ConcurrentHashMap.newKeySet<String>()

    private val iceServers: List<PeerConnection.IceServer> = listOf(
        // Direct STUN servers (low-latency P2P when NAT allows)
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun2.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun.relay.metered.ca:80").createIceServer(),
        // Public TURN relay fallback (UDP + TCP + TLS 443 for strict mobile 4G/5G carrier symmetric NATs)
        PeerConnection.IceServer.builder("turn:openrelay.metered.ca:80")
            .setUsername("openrelayproject")
            .setPassword("openrelayproject")
            .createIceServer(),
        PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443")
            .setUsername("openrelayproject")
            .setPassword("openrelayproject")
            .createIceServer(),
        PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443?transport=tcp")
            .setUsername("openrelayproject")
            .setPassword("openrelayproject")
            .createIceServer(),
        PeerConnection.IceServer.builder("turns:openrelay.metered.ca:443?transport=tcp")
            .setUsername("openrelayproject")
            .setPassword("openrelayproject")
            .createIceServer()
    )

    companion object {
        private const val TAG = "WebRtcCallEngine"
        private val factoryGlobalsInitialized = AtomicBoolean(false)

        private fun ensureFactoryGlobals(context: Context) {
            if (factoryGlobalsInitialized.compareAndSet(false, true)) {
                runCatching {
                    val initOptions = PeerConnectionFactory.InitializationOptions.builder(context)
                        .setEnableInternalTracer(false)
                        .createInitializationOptions()
                    PeerConnectionFactory.initialize(initOptions)
                }.onFailure {
                    factoryGlobalsInitialized.set(false)
                    Log.e(TAG, "PeerConnectionFactory.initialize failed: ${it.message}")
                }
            }
        }
    }

    /**
     * Initializes PeerConnectionFactory and starts/attaches local audio & video tracks
     * based on currently granted runtime permissions. Safe to call repeatedly (e.g., after
     * RECORD_AUDIO or CAMERA permission is granted mid-call).
     */
    fun startLocalMedia() {
        if (released.get()) return
        scope.launch {
            startLocalMediaInternal()
        }
    }

    private fun startLocalMediaInternal() {
        if (released.get()) return
        if (peerConnectionFactory == null) {
            ensureFactoryGlobals(appContext)
            try {
                val useHardwareAec = JavaAudioDeviceModule.isBuiltInAcousticEchoCancelerSupported()
                val useHardwareNs = JavaAudioDeviceModule.isBuiltInNoiseSuppressorSupported()
                val voiceAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()

                val adm = JavaAudioDeviceModule.builder(appContext)
                    .setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                    .setAudioAttributes(voiceAttributes)
                    .setUseHardwareAcousticEchoCanceler(useHardwareAec)
                    .setUseHardwareNoiseSuppressor(useHardwareNs)
                    .setAudioRecordErrorCallback(object : JavaAudioDeviceModule.AudioRecordErrorCallback {
                        override fun onWebRtcAudioRecordInitError(errorMessage: String?) {
                            Log.e(TAG, "Audio record init error: $errorMessage")
                        }

                        override fun onWebRtcAudioRecordStartError(
                            errorCode: JavaAudioDeviceModule.AudioRecordStartErrorCode?,
                            errorMessage: String?
                        ) {
                            Log.e(TAG, "Audio record start error: $errorCode: $errorMessage")
                        }

                        override fun onWebRtcAudioRecordError(errorMessage: String?) {
                            Log.e(TAG, "Audio record error: $errorMessage")
                        }
                    })
                    .setAudioTrackErrorCallback(object : JavaAudioDeviceModule.AudioTrackErrorCallback {
                        override fun onWebRtcAudioTrackInitError(errorMessage: String?) {
                            Log.e(TAG, "Audio track init error: $errorMessage")
                        }

                        override fun onWebRtcAudioTrackStartError(
                            errorCode: JavaAudioDeviceModule.AudioTrackStartErrorCode?,
                            errorMessage: String?
                        ) {
                            Log.e(TAG, "Audio track start error: $errorCode: $errorMessage")
                        }

                        override fun onWebRtcAudioTrackError(errorMessage: String?) {
                            Log.e(TAG, "Audio track error: $errorMessage")
                        }
                    })
                    .createAudioDeviceModule()
                runCatching {
                    adm.setSpeakerMute(false)
                    adm.setMicrophoneMute(_state.value.isMicMuted)
                }
                audioDeviceModule = adm

                val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
                val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)

                peerConnectionFactory = PeerConnectionFactory.builder()
                    .setAudioDeviceModule(adm)
                    .setVideoEncoderFactory(encoderFactory)
                    .setVideoDecoderFactory(decoderFactory)
                    .createPeerConnectionFactory()
            } catch (t: Throwable) {
                Log.e(TAG, "Failed creating PeerConnectionFactory: ${t.message}")
                _state.update { it.copy(lastError = "ऑडियो/वीडियो इंजन प्रारंभ नहीं हो सका।") }
                return
            }
        }

        val factory = peerConnectionFactory ?: return
        var newlyCreatedAudio = false
        var newlyCreatedVideo = false

        // 1. Local Microphone AudioTrack
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPerm && localAudioTrack == null) {
            runCatching {
                val audioConstraints = MediaConstraints().apply {
                    mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                    mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
                    mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                    mandatory.add(MediaConstraints.KeyValuePair("googHighpassFilter", "true"))
                }
                val aSource = factory.createAudioSource(audioConstraints)
                val aTrack = factory.createAudioTrack("ARDAMSa0_$localUid", aSource).apply {
                    setEnabled(!_state.value.isMicMuted)
                }
                localAudioSource = aSource
                localAudioTrack = aTrack
                newlyCreatedAudio = true
                runCatching { audioDeviceModule?.setMicrophoneMute(_state.value.isMicMuted) }
                runCatching { audioDeviceModule?.setSpeakerMute(false) }
                Log.i(TAG, "Local microphone AudioTrack created & enabled=${!_state.value.isMicMuted}")
            }.onFailure {
                Log.w(TAG, "Local audio track creation failed: ${it.message}")
            }
        }

        // 2. Local Camera VideoTrack (only for VIDEO calls when CAMERA granted)
        val hasCameraPerm = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (callType == CallType.VIDEO && hasCameraPerm && localVideoTrack == null) {
            runCatching {
                val enumerator = Camera2Enumerator(appContext)
                val deviceNames = enumerator.deviceNames
                val frontCam = deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
                val backCam = deviceNames.firstOrNull { enumerator.isBackFacing(it) }
                val chosenName = frontCam ?: backCam ?: deviceNames.firstOrNull()
                if (chosenName != null) {
                    val capturer = enumerator.createCapturer(chosenName, null)
                    if (capturer != null) {
                        videoCapturer = capturer
                        val texHelper = SurfaceTextureHelper.create("SamajCaptureThread", eglBase.eglBaseContext)
                        surfaceTextureHelper = texHelper
                        val vSource = factory.createVideoSource(capturer.isScreencast)
                        localVideoSource = vSource
                        capturer.initialize(texHelper, appContext, vSource.capturerObserver)
                        capturer.startCapture(640, 480, 24)
                        val vTrack = factory.createVideoTrack("ARDAMSv0_$localUid", vSource).apply {
                            setEnabled(_state.value.isVideoEnabled)
                        }
                        localVideoTrack = vTrack
                        newlyCreatedVideo = true
                        _state.update {
                            it.copy(
                                localVideoTrack = vTrack,
                                isUsingFrontCamera = chosenName == frontCam,
                                lastError = null
                            )
                        }
                    }
                }
            }.onFailure {
                Log.w(TAG, "Local camera capture start failed: ${it.message}")
                _state.update { s -> s.copy(lastError = "कैमरा उपलब्ध नहीं है — वॉइस कॉल जारी है।") }
            }
        }

        // Attach newly created tracks to any existing PeerConnections and renegotiate if needed
        if (newlyCreatedAudio || newlyCreatedVideo) {
            peerConnections.forEach { (remoteUid, pc) ->
                val needsRenegotiation = attachLocalTracksToPeerConnection(pc)
                if (needsRenegotiation && pc.signalingState() == PeerConnection.SignalingState.STABLE) {
                    Log.i(TAG, "Triggering mid-call renegotiation for newly granted media with $remoteUid")
                    createAndSendOffer(remoteUid, pc, iceRestart = false)
                }
            }
        }

        _state.update {
            it.copy(
                isInitialized = true,
                hasLocalAudioTrack = localAudioTrack != null,
                iceStatusLabel = if (peerConnections.isEmpty()) "कॉल कनेक्ट हो रही है..." else it.iceStatusLabel
            )
        }
    }

    fun setMicrophoneMuted(muted: Boolean) {
        _state.update { it.copy(isMicMuted = muted) }
        scope.launch {
            runCatching { localAudioTrack?.setEnabled(!muted) }
            runCatching { audioDeviceModule?.setMicrophoneMute(muted) }
        }
    }

    fun setVideoEnabled(enabled: Boolean) {
        _state.update { it.copy(isVideoEnabled = enabled) }
        scope.launch {
            runCatching { localVideoTrack?.setEnabled(enabled) }
        }
    }

    fun switchCamera() {
        runCatching {
            videoCapturer?.switchCamera(object : CameraVideoCapturer.CameraSwitchHandler {
                override fun onCameraSwitchDone(isFrontCamera: Boolean) {
                    _state.update { it.copy(isUsingFrontCamera = isFrontCamera) }
                }

                override fun onCameraSwitchError(errorDescription: String?) {
                    Log.w(TAG, "Camera switch error: $errorDescription")
                }
            })
        }
    }

    /**
     * Ensures WebRTC peer connections exist for every active remote participant.
     * - 1-on-1 calls (`!isGroupCall`): ONLY the caller (`isCallerForOneToOne == true`) initiates the offer;
     *   the receiver creates its PeerConnection and waits cleanly for the caller's offer (zero offer glare!).
     * - Group calls (`isGroupCall == true`): deterministic UID ordering (`localUid < remoteUid`) selects
     *   exactly one offerer per pair in the mesh.
     */
    fun syncActivePeers(
        remotePeerUids: Collection<String>,
        isGroupCall: Boolean,
        isCallerForOneToOne: Boolean
    ) {
        if (released.get()) return
        val distinctRemotes = remotePeerUids.filter { it.isNotBlank() && it != localUid }.distinct()
        scope.launch {
            if (released.get()) return@launch
            if (peerConnectionFactory == null) {
                startLocalMediaInternal()
            }

            // Close stale peer connections for participants who left
            val currentKeys = peerConnections.keys.toList()
            currentKeys.forEach { uid ->
                if (uid !in distinctRemotes) {
                    closePeerConnectionInternal(uid)
                }
            }

            // Establish connections with active remote peers
            distinctRemotes.forEach { remoteUid ->
                val shouldOffer = if (isGroupCall) {
                    localUid < remoteUid
                } else {
                    isCallerForOneToOne
                }
                val pc = getOrCreatePeerConnectionInternal(remoteUid) ?: return@forEach
                if (shouldOffer && offeredPeers.add(remoteUid)) {
                    createAndSendOffer(remoteUid, pc, iceRestart = false)
                }
            }
        }
    }

    /**
     * Processes incoming Firestore signaling messages (OFFER, ANSWER, ICE) targeted at this device
     * sequentially on the dedicated signaling thread.
     */
    fun handleIncomingSignals(signals: List<CallSignalMessage>) {
        if (released.get() || signals.isEmpty()) return
        val ordered = signals.sortedWith(
            compareBy<CallSignalMessage> { it.createdAtMillis }
                .thenBy { signalOrderPriority(it.signalType) }
        )
        scope.launch {
            if (released.get()) return@launch
            ordered.forEach { signal ->
                if (signal.senderUid.isBlank() || signal.senderUid == localUid) return@forEach
                if (signal.targetUid.isNotBlank() && signal.targetUid != localUid) return@forEach
                val key = signal.id.ifBlank {
                    "${signal.senderUid}_${signal.signalType}_${signal.createdAtMillis}_${signal.candidate.hashCode()}"
                }
                if (!processedSignalIds.add(key)) return@forEach
                processSignalInternal(signal)
            }
        }
    }

    private fun signalOrderPriority(type: String): Int = when (type.uppercase()) {
        "OFFER" -> 0
        "ANSWER" -> 1
        else -> 2
    }

    private fun processSignalInternal(signal: CallSignalMessage) {
        if (released.get()) return
        val remoteUid = signal.senderUid
        val pc = getOrCreatePeerConnectionInternal(remoteUid) ?: return

        when (signal.signalType.uppercase()) {
            "OFFER" -> {
                if (signal.sdp.isBlank()) return
                val offerDesc = SessionDescription(SessionDescription.Type.OFFER, signal.sdp)
                val sigState = pc.signalingState()
                val isOfferCollision = makingOfferPeers.contains(remoteUid) ||
                    sigState != PeerConnection.SignalingState.STABLE

                if (isOfferCollision) {
                    val isPolite = localUid > remoteUid
                    if (!isPolite) {
                        Log.d(TAG, "Ignoring colliding OFFER from $remoteUid (impolite peer)")
                        return
                    }
                    Log.d(TAG, "Rolling back local offer for colliding OFFER from $remoteUid (polite peer)")
                    pc.setLocalDescription(object : SimpleSdpObserver("rollbackLocalOffer") {
                        override fun onSetSuccess() {
                            scope.launch {
                                if (!released.get()) {
                                    applyRemoteOfferAndAnswer(remoteUid, pc, offerDesc)
                                }
                            }
                        }

                        override fun onSetFailure(error: String?) {
                            super.onSetFailure(error)
                            scope.launch {
                                if (!released.get()) {
                                    applyRemoteOfferAndAnswer(remoteUid, pc, offerDesc)
                                }
                            }
                        }
                    }, SessionDescription(SessionDescription.Type.ROLLBACK, ""))
                } else {
                    applyRemoteOfferAndAnswer(remoteUid, pc, offerDesc)
                }
            }

            "ANSWER" -> {
                if (signal.sdp.isBlank()) return
                if (pc.signalingState() != PeerConnection.SignalingState.HAVE_LOCAL_OFFER) {
                    Log.d(TAG, "Skipping ANSWER from $remoteUid in state ${pc.signalingState()}")
                    return
                }
                val answerDesc = SessionDescription(SessionDescription.Type.ANSWER, signal.sdp)
                pc.setRemoteDescription(object : SimpleSdpObserver("setRemoteAnswer") {
                    override fun onSetSuccess() {
                        scope.launch {
                            if (released.get()) return@launch
                            remoteDescriptionApplied[remoteUid] = true
                            makingOfferPeers.remove(remoteUid)
                            ensureAllTransceiversActive(pc)
                            drainPendingIceInternal(remoteUid, pc)
                        }
                    }
                }, answerDesc)
            }

            "ICE" -> {
                if (signal.candidate.isBlank()) return
                val mid = signal.sdpMid.takeIf { it.isNotBlank() }
                val ice = IceCandidate(mid, signal.sdpMLineIndex, signal.candidate)
                if (remoteDescriptionApplied[remoteUid] == true) {
                    runCatching { pc.addIceCandidate(ice) }
                } else {
                    pendingIceCandidates.getOrPut(remoteUid) { mutableListOf() }.add(ice)
                }
            }
        }
    }

    private fun applyRemoteOfferAndAnswer(
        remoteUid: String,
        pc: PeerConnection,
        offerDesc: SessionDescription
    ) {
        pc.setRemoteDescription(object : SimpleSdpObserver("setRemoteOffer") {
            override fun onSetSuccess() {
                scope.launch {
                    if (released.get()) return@launch
                    remoteDescriptionApplied[remoteUid] = true
                    makingOfferPeers.remove(remoteUid)
                    // Ensure local audio & video tracks are attached to the negotiated transceivers BEFORE createAnswer!
                    attachLocalTracksToPeerConnection(pc)
                    ensureAllTransceiversActive(pc)
                    drainPendingIceInternal(remoteUid, pc)
                    createAndSendAnswer(remoteUid, pc)
                }
            }
        }, offerDesc)
    }

    private fun getOrCreatePeerConnectionInternal(remoteUid: String): PeerConnection? {
        if (released.get()) return null
        peerConnections[remoteUid]?.let { return it }

        if (peerConnectionFactory == null) {
            startLocalMediaInternal()
        }
        val factory = peerConnectionFactory ?: return null

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            iceTransportsType = PeerConnection.IceTransportsType.ALL
            bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
            rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
            tcpCandidatePolicy = PeerConnection.TcpCandidatePolicy.ENABLED
            iceCandidatePoolSize = 8
        }

        val pc = factory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onIceCandidate(candidate: IceCandidate?) {
                if (candidate == null || released.get()) return
                onSendSignal(
                    CallSignalMessage(
                        senderUid = localUid,
                        senderName = localUserName,
                        targetUid = remoteUid,
                        signalType = "ICE",
                        sdpMid = candidate.sdpMid ?: "0",
                        sdpMLineIndex = candidate.sdpMLineIndex,
                        candidate = candidate.sdp ?: ""
                    )
                )
            }

            override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState?) {
                Log.d(TAG, "ICE state [$remoteUid] -> $newState")
                when (newState) {
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED -> {
                        iceRestartAttemptedPeers.remove(remoteUid)
                        // Re-assert audio playback & mic enablement once media path is live
                        runCatching {
                            audioDeviceModule?.setSpeakerMute(false)
                            audioDeviceModule?.setMicrophoneMute(_state.value.isMicMuted)
                            localAudioTrack?.setEnabled(!_state.value.isMicMuted)
                            remoteAudioTracks[remoteUid]?.apply {
                                setEnabled(true)
                                setVolume(1.0)
                            }
                        }
                        _state.update { s ->
                            s.copy(
                                connectedPeerUids = s.connectedPeerUids + remoteUid,
                                iceStatusLabel = "दो-तरफ़ा ऑडियो लाइव कनेक्टेड ✓"
                            )
                        }
                        onPeerConnected()
                    }

                    PeerConnection.IceConnectionState.CHECKING -> {
                        _state.update { s ->
                            if (s.connectedPeerUids.isEmpty()) {
                                s.copy(iceStatusLabel = "दो-तरफ़ा मीडिया कनेक्ट हो रहा है...")
                            } else s
                        }
                    }

                    PeerConnection.IceConnectionState.FAILED -> {
                        _state.update { s ->
                            val remaining = s.connectedPeerUids - remoteUid
                            s.copy(
                                connectedPeerUids = remaining,
                                iceStatusLabel = if (remaining.isEmpty()) "नेटवर्क पुनः जुड़ रहा है..." else "दो-तरफ़ा ऑडियो लाइव कनेक्टेड ✓"
                            )
                        }
                        // Attempt automatic ICE restart once on transient mobile network failure
                        scope.launch {
                            if (!released.get() && iceRestartAttemptedPeers.add(remoteUid)) {
                                val currentPc = peerConnections[remoteUid] ?: return@launch
                                if (currentPc.signalingState() == PeerConnection.SignalingState.STABLE) {
                                    Log.i(TAG, "ICE failed for $remoteUid — triggering ICE restart")
                                    runCatching { currentPc.restartIce() }
                                    if (offeredPeers.contains(remoteUid) || localUid < remoteUid) {
                                        createAndSendOffer(remoteUid, currentPc, iceRestart = true)
                                    }
                                }
                            }
                        }
                    }

                    PeerConnection.IceConnectionState.DISCONNECTED,
                    PeerConnection.IceConnectionState.CLOSED -> {
                        _state.update { s ->
                            val remaining = s.connectedPeerUids - remoteUid
                            s.copy(
                                connectedPeerUids = remaining,
                                iceStatusLabel = if (remaining.isEmpty()) "नेटवर्क पुनः जुड़ रहा है..." else "दो-तरफ़ा ऑडियो लाइव कनेक्टेड ✓"
                            )
                        }
                    }

                    else -> Unit
                }
            }

            override fun onTrack(transceiver: RtpTransceiver?) {
                val track = transceiver?.receiver?.track() ?: return
                attachRemoteTrack(remoteUid, track)
            }

            override fun onAddTrack(receiver: RtpReceiver?, mediaStreams: Array<out MediaStream>?) {
                val track = receiver?.track() ?: return
                attachRemoteTrack(remoteUid, track)
            }

            override fun onAddStream(stream: MediaStream?) {
                stream?.audioTracks?.forEach { aTrack ->
                    attachRemoteTrack(remoteUid, aTrack)
                }
                stream?.videoTracks?.firstOrNull()?.let { vTrack ->
                    attachRemoteTrack(remoteUid, vTrack)
                }
            }

            override fun onRemoveStream(stream: MediaStream?) {
                remoteAudioTracks.remove(remoteUid)
                _state.update { s ->
                    s.copy(
                        remoteVideoTracks = s.remoteVideoTracks - remoteUid,
                        remoteAudioPeerUids = s.remoteAudioPeerUids - remoteUid
                    )
                }
            }

            override fun onSignalingChange(newState: PeerConnection.SignalingState?) = Unit
            override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
            override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) = Unit
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
            override fun onDataChannel(dataChannel: DataChannel?) = Unit
            override fun onRenegotiationNeeded() = Unit
        }) ?: return null

        // Attach local tracks cleanly (or create a single RECV/SEND_RECV transceiver if track not yet created)
        attachLocalTracksToPeerConnection(pc)
        ensureBaseTransceiversPresent(pc)

        peerConnections[remoteUid] = pc
        return pc
    }

    /**
     * Ensures at least one audio (and for video calls, one video) transceiver exists even if
     * local microphone/camera permission is still pending, WITHOUT duplicating transceivers.
     */
    private fun ensureBaseTransceiversPresent(pc: PeerConnection) {
        val hasAudio = runCatching {
            pc.transceivers.any { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO }
        }.getOrDefault(false)
        if (!hasAudio) {
            runCatching {
                pc.addTransceiver(
                    MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
                    RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
                )
            }
        }
        if (callType == CallType.VIDEO) {
            val hasVideo = runCatching {
                pc.transceivers.any { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO }
            }.getOrDefault(false)
            if (!hasVideo) {
                runCatching {
                    pc.addTransceiver(
                        MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO,
                        RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
                    )
                }
            }
        }
    }

    private fun ensureAllTransceiversActive(pc: PeerConnection) {
        runCatching {
            pc.transceivers.forEach { transceiver ->
                if (transceiver.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO) {
                    if (localAudioTrack != null) {
                        transceiver.direction = RtpTransceiver.RtpTransceiverDirection.SEND_RECV
                    } else if (transceiver.direction == RtpTransceiver.RtpTransceiverDirection.INACTIVE) {
                        transceiver.direction = RtpTransceiver.RtpTransceiverDirection.RECV_ONLY
                    }
                } else if (callType == CallType.VIDEO && transceiver.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO) {
                    if (localVideoTrack != null) {
                        transceiver.direction = RtpTransceiver.RtpTransceiverDirection.SEND_RECV
                    }
                }
            }
        }
    }

    /**
     * Attaches local audio & video tracks to existing UNIFIED_PLAN transceivers (avoiding duplicate
     * empty m-lines!). Returns `true` if a track was added/upgraded on an already-negotiated PC
     * that requires SDP renegotiation.
     */
    private fun attachLocalTracksToPeerConnection(pc: PeerConnection): Boolean {
        val streamIds = listOf("ARDAMS_$localUid")
        var needsRenegotiation = false

        localAudioTrack?.let { audio ->
            audio.setEnabled(!_state.value.isMicMuted)
            val audioTransceiver = runCatching {
                pc.transceivers.firstOrNull { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO }
            }.getOrNull()

            if (audioTransceiver != null) {
                val currentTrack = audioTransceiver.sender.track()
                if (currentTrack == null || currentTrack.id() != audio.id()) {
                    runCatching {
                        audioTransceiver.sender.setTrack(audio, false)
                        audioTransceiver.direction = RtpTransceiver.RtpTransceiverDirection.SEND_RECV
                    }
                    val curDir = runCatching { audioTransceiver.currentDirection }.getOrNull()
                    if (curDir != null && curDir != RtpTransceiver.RtpTransceiverDirection.SEND_RECV && curDir != RtpTransceiver.RtpTransceiverDirection.SEND_ONLY) {
                        needsRenegotiation = true
                    }
                } else {
                    runCatching {
                        if (audioTransceiver.direction != RtpTransceiver.RtpTransceiverDirection.SEND_RECV) {
                            audioTransceiver.direction = RtpTransceiver.RtpTransceiverDirection.SEND_RECV
                            needsRenegotiation = true
                        }
                    }
                }
            } else {
                val existingTrackIds = runCatching {
                    pc.senders.mapNotNull { it.track()?.id() }.toSet()
                }.getOrDefault(emptySet())
                if (audio.id() !in existingTrackIds) {
                    runCatching { pc.addTrack(audio, streamIds) }
                    if (pc.remoteDescription != null) {
                        needsRenegotiation = true
                    }
                }
            }
        }

        localVideoTrack?.let { video ->
            video.setEnabled(_state.value.isVideoEnabled)
            val videoTransceiver = runCatching {
                pc.transceivers.firstOrNull { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO }
            }.getOrNull()

            if (videoTransceiver != null) {
                val currentTrack = videoTransceiver.sender.track()
                if (currentTrack == null || currentTrack.id() != video.id()) {
                    runCatching {
                        videoTransceiver.sender.setTrack(video, false)
                        videoTransceiver.direction = RtpTransceiver.RtpTransceiverDirection.SEND_RECV
                    }
                    val curDir = runCatching { videoTransceiver.currentDirection }.getOrNull()
                    if (curDir != null && curDir != RtpTransceiver.RtpTransceiverDirection.SEND_RECV && curDir != RtpTransceiver.RtpTransceiverDirection.SEND_ONLY) {
                        needsRenegotiation = true
                    }
                }
            } else {
                val existingTrackIds = runCatching {
                    pc.senders.mapNotNull { it.track()?.id() }.toSet()
                }.getOrDefault(emptySet())
                if (video.id() !in existingTrackIds) {
                    runCatching { pc.addTrack(video, streamIds) }
                    if (pc.remoteDescription != null) {
                        needsRenegotiation = true
                    }
                }
            }
        }

        return needsRenegotiation
    }

    private fun attachRemoteTrack(remoteUid: String, track: MediaStreamTrack) {
        when (track) {
            is AudioTrack -> {
                remoteAudioTracks[remoteUid] = track
                runCatching {
                    track.setEnabled(true)
                    track.setVolume(1.0)
                    audioDeviceModule?.setSpeakerMute(false)
                }
                _state.update { s ->
                    s.copy(remoteAudioPeerUids = s.remoteAudioPeerUids + remoteUid)
                }
                Log.i(TAG, "Remote AudioTrack attached & playing from $remoteUid")
            }

            is VideoTrack -> {
                runCatching { track.setEnabled(true) }
                _state.update { s ->
                    s.copy(remoteVideoTracks = s.remoteVideoTracks + (remoteUid to track))
                }
            }
        }
    }

    private fun createAndSendOffer(remoteUid: String, pc: PeerConnection, iceRestart: Boolean) {
        if (released.get()) return
        attachLocalTracksToPeerConnection(pc)
        ensureBaseTransceiversPresent(pc)
        ensureAllTransceiversActive(pc)
        makingOfferPeers.add(remoteUid)

        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(
                MediaConstraints.KeyValuePair(
                    "OfferToReceiveVideo",
                    if (callType == CallType.VIDEO) "true" else "false"
                )
            )
            if (iceRestart) {
                mandatory.add(MediaConstraints.KeyValuePair("IceRestart", "true"))
            }
        }
        pc.createOffer(object : SimpleSdpObserver("createOffer") {
            override fun onCreateSuccess(sessionDescription: SessionDescription?) {
                val desc = sessionDescription ?: run {
                    makingOfferPeers.remove(remoteUid)
                    return
                }
                if (released.get()) return
                pc.setLocalDescription(object : SimpleSdpObserver("setLocalOffer") {
                    override fun onSetSuccess() {
                        makingOfferPeers.remove(remoteUid)
                        onSendSignal(
                            CallSignalMessage(
                                senderUid = localUid,
                                senderName = localUserName,
                                targetUid = remoteUid,
                                signalType = "OFFER",
                                sdp = desc.description
                            )
                        )
                    }

                    override fun onSetFailure(error: String?) {
                        makingOfferPeers.remove(remoteUid)
                        super.onSetFailure(error)
                    }
                }, desc)
            }

            override fun onCreateFailure(error: String?) {
                makingOfferPeers.remove(remoteUid)
                super.onCreateFailure(error)
            }
        }, constraints)
    }

    private fun createAndSendAnswer(remoteUid: String, pc: PeerConnection) {
        if (released.get()) return
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(
                MediaConstraints.KeyValuePair(
                    "OfferToReceiveVideo",
                    if (callType == CallType.VIDEO) "true" else "false"
                )
            )
        }
        pc.createAnswer(object : SimpleSdpObserver("createAnswer") {
            override fun onCreateSuccess(sessionDescription: SessionDescription?) {
                val desc = sessionDescription ?: return
                if (released.get()) return
                pc.setLocalDescription(object : SimpleSdpObserver("setLocalAnswer") {
                    override fun onSetSuccess() {
                        onSendSignal(
                            CallSignalMessage(
                                senderUid = localUid,
                                senderName = localUserName,
                                targetUid = remoteUid,
                                signalType = "ANSWER",
                                sdp = desc.description
                            )
                        )
                    }
                }, desc)
            }
        }, constraints)
    }

    private fun drainPendingIceInternal(remoteUid: String, pc: PeerConnection) {
        val queued = pendingIceCandidates.remove(remoteUid) ?: return
        queued.forEach { ice ->
            runCatching { pc.addIceCandidate(ice) }
        }
    }

    private fun closePeerConnectionInternal(remoteUid: String) {
        peerConnections.remove(remoteUid)?.let { pc ->
            runCatching { pc.close() }
            runCatching { pc.dispose() }
        }
        remoteAudioTracks.remove(remoteUid)
        remoteDescriptionApplied.remove(remoteUid)
        pendingIceCandidates.remove(remoteUid)
        offeredPeers.remove(remoteUid)
        makingOfferPeers.remove(remoteUid)
        iceRestartAttemptedPeers.remove(remoteUid)
        _state.update { s ->
            s.copy(
                remoteVideoTracks = s.remoteVideoTracks - remoteUid,
                remoteAudioPeerUids = s.remoteAudioPeerUids - remoteUid,
                connectedPeerUids = s.connectedPeerUids - remoteUid
            )
        }
    }

    fun release() {
        if (!released.compareAndSet(false, true)) return
        scope.cancel()
        runCatching {
            signalExecutor.execute {
                peerConnections.keys.toList().forEach { uid ->
                    peerConnections.remove(uid)?.let { pc ->
                        runCatching { pc.close() }
                        runCatching { pc.dispose() }
                    }
                }
                remoteAudioTracks.clear()
                pendingIceCandidates.clear()
                remoteDescriptionApplied.clear()
                offeredPeers.clear()
                makingOfferPeers.clear()
                iceRestartAttemptedPeers.clear()

                runCatching { videoCapturer?.stopCapture() }
                runCatching { videoCapturer?.dispose() }
                videoCapturer = null

                runCatching { localVideoTrack?.setEnabled(false) }
                runCatching { localVideoTrack?.dispose() }
                localVideoTrack = null

                runCatching { localVideoSource?.dispose() }
                localVideoSource = null

                runCatching { surfaceTextureHelper?.dispose() }
                surfaceTextureHelper = null

                runCatching { localAudioTrack?.setEnabled(false) }
                runCatching { localAudioTrack?.dispose() }
                localAudioTrack = null

                runCatching { localAudioSource?.dispose() }
                localAudioSource = null

                runCatching { peerConnectionFactory?.dispose() }
                peerConnectionFactory = null

                runCatching { audioDeviceModule?.release() }
                audioDeviceModule = null

                runCatching { eglBase.release() }
                runCatching { signalDispatcher.close() }
                runCatching { signalExecutor.shutdown() }
            }
        }
        _state.value = WebRtcCallState()
    }

    private open class SimpleSdpObserver(private val tagName: String) : SdpObserver {
        override fun onCreateSuccess(sessionDescription: SessionDescription?) = Unit
        override fun onSetSuccess() = Unit
        override fun onCreateFailure(error: String?) {
            Log.w(TAG, "$tagName createFailure: $error")
        }

        override fun onSetFailure(error: String?) {
            Log.w(TAG, "$tagName setFailure: $error")
        }
    }
}
