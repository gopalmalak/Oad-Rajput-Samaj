package com.example.call

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.model.CallSignalMessage
import com.example.model.CallType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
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
import java.util.concurrent.atomic.AtomicBoolean

data class WebRtcCallState(
    val isInitialized: Boolean = false,
    val localVideoTrack: VideoTrack? = null,
    val remoteVideoTracks: Map<String, VideoTrack> = emptyMap(),
    val connectedPeerUids: Set<String> = emptySet(),
    val iceStatusLabel: String = "तैयार हो रहा है...",
    val isUsingFrontCamera: Boolean = true,
    val isMicMuted: Boolean = false,
    val isVideoEnabled: Boolean = false,
    val lastError: String? = null
)

/**
 * Production Two-Way WebRTC Audio & Video Call Engine for Oad Rajput Samaj.
 *
 * - Uses real org.webrtc PeerConnection + JavaAudioDeviceModule (hardware AEC + NS) for crisp two-way voice.
 * - Uses real Camera2Enumerator + Hardware VideoEncoder/VideoDecoder for live two-way video.
 * - Supports both 1-on-1 calls and multi-peer mesh State/District group calls over Firestore signaling.
 */
class WebRtcCallEngine(
    context: Context,
    private val localUid: String,
    private val localUserName: String,
    private val callType: CallType,
    private val onSendSignal: (CallSignalMessage) -> Unit
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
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
    private val pendingIceCandidates = ConcurrentHashMap<String, MutableList<IceCandidate>>()
    private val remoteDescriptionApplied = ConcurrentHashMap<String, Boolean>()
    private val offeredPeers = ConcurrentHashMap.newKeySet<String>()
    private val processedSignalIds = ConcurrentHashMap.newKeySet<String>()

    private val iceServers: List<PeerConnection.IceServer> = listOf(
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun2.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun3.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun4.l.google.com:19302").createIceServer()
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

    @Synchronized
    fun startLocalMedia() {
        if (released.get()) return
        if (peerConnectionFactory == null) {
            ensureFactoryGlobals(appContext)
            try {
                val useHardwareAec = JavaAudioDeviceModule.isBuiltInAcousticEchoCancelerSupported()
                val useHardwareNs = JavaAudioDeviceModule.isBuiltInNoiseSuppressorSupported()

                val adm = JavaAudioDeviceModule.builder(appContext)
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
                localAudioSource = factory.createAudioSource(audioConstraints)
                localAudioTrack = factory.createAudioTrack("ARDAMSa0_$localUid", localAudioSource).apply {
                    setEnabled(!_state.value.isMicMuted)
                }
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

        // Attach newly created tracks to any existing PeerConnections
        peerConnections.values.forEach { pc ->
            attachLocalTracksToPeerConnection(pc)
        }

        _state.update {
            it.copy(
                isInitialized = true,
                iceStatusLabel = if (peerConnections.isEmpty()) "कॉल कनेक्ट हो रही है..." else it.iceStatusLabel
            )
        }
    }

    fun setMicrophoneMuted(muted: Boolean) {
        _state.update { it.copy(isMicMuted = muted) }
        runCatching { localAudioTrack?.setEnabled(!muted) }
    }

    fun setVideoEnabled(enabled: Boolean) {
        _state.update { it.copy(isVideoEnabled = enabled) }
        runCatching { localVideoTrack?.setEnabled(enabled) }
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
     * Uses deterministic UID ordering (`localUid < remoteUid`) or explicit `forceInitiate` for 1-on-1 caller.
     */
    fun syncActivePeers(remotePeerUids: Collection<String>, forceInitiateForOneToOne: Boolean = false) {
        if (released.get()) return
        val distinctRemotes = remotePeerUids.filter { it.isNotBlank() && it != localUid }.distinct()

        // Close stale peer connections for participants who left
        val currentKeys = peerConnections.keys.toList()
        currentKeys.forEach { uid ->
            if (uid !in distinctRemotes) {
                closePeerConnection(uid)
            }
        }

        // Establish connections with active remote peers
        distinctRemotes.forEach { remoteUid ->
            val shouldOffer = forceInitiateForOneToOne || localUid < remoteUid
            if (shouldOffer && offeredPeers.add(remoteUid)) {
                val pc = getOrCreatePeerConnection(remoteUid) ?: return@forEach
                createAndSendOffer(remoteUid, pc)
            } else {
                // Ensure PC exists and is ready for incoming offer
                getOrCreatePeerConnection(remoteUid)
            }
        }
    }

    /**
     * Processes incoming Firestore signaling messages (OFFER, ANSWER, ICE) targeted at this device.
     */
    fun handleIncomingSignals(signals: List<CallSignalMessage>) {
        if (released.get()) return
        signals.forEach { signal ->
            if (signal.senderUid.isBlank() || signal.senderUid == localUid) return@forEach
            if (signal.targetUid.isNotBlank() && signal.targetUid != localUid) return@forEach
            val key = signal.id.ifBlank { "${signal.senderUid}_${signal.signalType}_${signal.createdAtMillis}_${signal.candidate.hashCode()}" }
            if (!processedSignalIds.add(key)) return@forEach

            scope.launch {
                processSignal(signal)
            }
        }
    }

    private fun processSignal(signal: CallSignalMessage) {
        if (released.get()) return
        val remoteUid = signal.senderUid
        val pc = getOrCreatePeerConnection(remoteUid) ?: return

        when (signal.signalType.uppercase()) {
            "OFFER" -> {
                if (signal.sdp.isBlank()) return
                val offerDesc = SessionDescription(SessionDescription.Type.OFFER, signal.sdp)
                pc.setRemoteDescription(object : SimpleSdpObserver("setRemoteOffer") {
                    override fun onSetSuccess() {
                        remoteDescriptionApplied[remoteUid] = true
                        drainPendingIce(remoteUid, pc)
                        createAndSendAnswer(remoteUid, pc)
                    }
                }, offerDesc)
            }

            "ANSWER" -> {
                if (signal.sdp.isBlank()) return
                val answerDesc = SessionDescription(SessionDescription.Type.ANSWER, signal.sdp)
                pc.setRemoteDescription(object : SimpleSdpObserver("setRemoteAnswer") {
                    override fun onSetSuccess() {
                        remoteDescriptionApplied[remoteUid] = true
                        drainPendingIce(remoteUid, pc)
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

    @Synchronized
    private fun getOrCreatePeerConnection(remoteUid: String): PeerConnection? {
        if (released.get()) return null
        peerConnections[remoteUid]?.let { return it }

        if (peerConnectionFactory == null) {
            startLocalMedia()
        }
        val factory = peerConnectionFactory ?: return null

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            iceTransportsType = PeerConnection.IceTransportsType.ALL
            bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
            rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
            tcpCandidatePolicy = PeerConnection.TcpCandidatePolicy.ENABLED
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
                        _state.update { s ->
                            s.copy(
                                connectedPeerUids = s.connectedPeerUids + remoteUid,
                                iceStatusLabel = "ऑडियो/वीडियो लाइव कनेक्टेड ✓"
                            )
                        }
                    }

                    PeerConnection.IceConnectionState.CHECKING -> {
                        _state.update { s ->
                            if (s.connectedPeerUids.isEmpty()) s.copy(iceStatusLabel = "दो-तरफ़ा मीडिया कनेक्ट हो रहा है...") else s
                        }
                    }

                    PeerConnection.IceConnectionState.DISCONNECTED,
                    PeerConnection.IceConnectionState.FAILED,
                    PeerConnection.IceConnectionState.CLOSED -> {
                        _state.update { s ->
                            val remaining = s.connectedPeerUids - remoteUid
                            s.copy(
                                connectedPeerUids = remaining,
                                iceStatusLabel = if (remaining.isEmpty()) "नेटवर्क पुनः जुड़ रहा है..." else "ऑडियो/वीडियो लाइव कनेक्टेड ✓"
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
                stream?.audioTracks?.forEach { it.setEnabled(true) }
                stream?.videoTracks?.firstOrNull()?.let { vTrack ->
                    vTrack.setEnabled(true)
                    _state.update { s -> s.copy(remoteVideoTracks = s.remoteVideoTracks + (remoteUid to vTrack)) }
                }
            }

            override fun onRemoveStream(stream: MediaStream?) {
                _state.update { s -> s.copy(remoteVideoTracks = s.remoteVideoTracks - remoteUid) }
            }

            override fun onSignalingChange(newState: PeerConnection.SignalingState?) = Unit
            override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
            override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) = Unit
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
            override fun onDataChannel(dataChannel: DataChannel?) = Unit
            override fun onRenegotiationNeeded() = Unit
        }) ?: return null

        // Add explicit UNIFIED_PLAN transceivers for two-way audio and video
        val hasAudioTransceiver = pc.transceivers.any { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO }
        if (!hasAudioTransceiver) {
            runCatching {
                pc.addTransceiver(
                    MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
                    RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
                )
            }
        }
        if (callType == CallType.VIDEO) {
            val hasVideoTransceiver = pc.transceivers.any { it.mediaType == MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO }
            if (!hasVideoTransceiver) {
                runCatching {
                    pc.addTransceiver(
                        MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO,
                        RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
                    )
                }
            }
        }

        attachLocalTracksToPeerConnection(pc)
        peerConnections[remoteUid] = pc
        return pc
    }

    private fun attachLocalTracksToPeerConnection(pc: PeerConnection) {
        val streamIds = listOf("ARDAMS_$localUid")
        localAudioTrack?.let { audio ->
            val existingSender = pc.senders.firstOrNull { it.track()?.kind() == "audio" }
            if (existingSender != null) {
                runCatching { existingSender.setTrack(audio, true) }
            } else {
                val existingTrackIds = runCatching { pc.senders.mapNotNull { it.track()?.id() }.toSet() }.getOrDefault(emptySet())
                if (audio.id() !in existingTrackIds) {
                    runCatching { pc.addTrack(audio, streamIds) }
                }
            }
        }
        localVideoTrack?.let { video ->
            val existingSender = pc.senders.firstOrNull { it.track()?.kind() == "video" }
            if (existingSender != null) {
                runCatching { existingSender.setTrack(video, true) }
            } else {
                val existingTrackIds = runCatching { pc.senders.mapNotNull { it.track()?.id() }.toSet() }.getOrDefault(emptySet())
                if (video.id() !in existingTrackIds) {
                    runCatching { pc.addTrack(video, streamIds) }
                }
            }
        }
    }

    private fun attachRemoteTrack(remoteUid: String, track: MediaStreamTrack) {
        when (track) {
            is AudioTrack -> {
                runCatching {
                    track.setEnabled(true)
                    track.setVolume(1.0)
                }
            }

            is VideoTrack -> {
                runCatching { track.setEnabled(true) }
                _state.update { s ->
                    s.copy(remoteVideoTracks = s.remoteVideoTracks + (remoteUid to track))
                }
            }
        }
    }

    private fun createAndSendOffer(remoteUid: String, pc: PeerConnection) {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(
                MediaConstraints.KeyValuePair(
                    "OfferToReceiveVideo",
                    if (callType == CallType.VIDEO) "true" else "false"
                )
            )
        }
        pc.createOffer(object : SimpleSdpObserver("createOffer") {
            override fun onCreateSuccess(desc: SessionDescription?) {
                if (desc == null || released.get()) return
                pc.setLocalDescription(object : SimpleSdpObserver("setLocalOffer") {
                    override fun onSetSuccess() {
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
                }, desc)
            }
        }, constraints)
    }

    private fun createAndSendAnswer(remoteUid: String, pc: PeerConnection) {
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
            override fun onCreateSuccess(desc: SessionDescription?) {
                if (desc == null || released.get()) return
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

    private fun drainPendingIce(remoteUid: String, pc: PeerConnection) {
        val queued = pendingIceCandidates.remove(remoteUid) ?: return
        queued.forEach { ice ->
            runCatching { pc.addIceCandidate(ice) }
        }
    }

    private fun closePeerConnection(remoteUid: String) {
        peerConnections.remove(remoteUid)?.let { pc ->
            runCatching { pc.close() }
            runCatching { pc.dispose() }
        }
        remoteDescriptionApplied.remove(remoteUid)
        pendingIceCandidates.remove(remoteUid)
        offeredPeers.remove(remoteUid)
        _state.update { s ->
            s.copy(
                remoteVideoTracks = s.remoteVideoTracks - remoteUid,
                connectedPeerUids = s.connectedPeerUids - remoteUid
            )
        }
    }

    @Synchronized
    fun release() {
        if (!released.compareAndSet(false, true)) return
        scope.cancel()
        peerConnections.keys.toList().forEach { uid ->
            peerConnections.remove(uid)?.let { pc ->
                runCatching { pc.close() }
                runCatching { pc.dispose() }
            }
        }
        pendingIceCandidates.clear()
        remoteDescriptionApplied.clear()
        offeredPeers.clear()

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
