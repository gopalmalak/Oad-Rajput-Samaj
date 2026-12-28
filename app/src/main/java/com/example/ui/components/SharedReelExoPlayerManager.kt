package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

data class SharedReelPlayerState(
    val activeUrl: String = "",
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val hasRenderedFirstFrame: Boolean = false,
    val hasError: Boolean = false,
    val errorMessageHindi: String? = null
)

/**
 * Instagram जैसा एक ही साझा (Single Shared) Media3 ExoPlayer प्रबंधक।
 * हर रील के लिए नया प्लेयर बनाने के बजाय स्क्रॉल पर पुराना रोककर नया https:// वीडियो चलाता है।
 */
@OptIn(UnstableApi::class)
object SharedReelExoPlayerManager {
    private const val TAG = "SharedReelPlayer"

    private val _state = MutableStateFlow(SharedReelPlayerState())
    val state: StateFlow<SharedReelPlayerState> = _state.asStateFlow()

    @Volatile
    private var exoPlayer: ExoPlayer? = null

    @Volatile
    private var attachedViewRef: WeakReference<PlayerView>? = null

    @Volatile
    private var currentUrl: String = ""

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = exoPlayer
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _state.value = _state.value.copy(
                        isBuffering = true,
                        hasError = false
                    )
                }
                Player.STATE_READY -> {
                    val hasVideoFrame = player != null && player.videoSize.width > 0 && player.videoSize.height > 0
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        hasError = false,
                        errorMessageHindi = null,
                        hasRenderedFirstFrame = _state.value.hasRenderedFirstFrame || hasVideoFrame
                    )
                }
                Player.STATE_ENDED -> {
                    _state.value = _state.value.copy(isBuffering = false)
                }
                Player.STATE_IDLE -> {
                    _state.value = _state.value.copy(isBuffering = false)
                }
            }
        }

        override fun onRenderedFirstFrame() {
            _state.value = _state.value.copy(
                isBuffering = false,
                hasRenderedFirstFrame = true,
                hasError = false,
                errorMessageHindi = null
            )
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0 && exoPlayer?.playbackState == Player.STATE_READY) {
                _state.value = _state.value.copy(
                    hasRenderedFirstFrame = true,
                    isBuffering = false
                )
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.value = _state.value.copy(isPlaying = isPlaying)
        }

        override fun onPlayerError(error: PlaybackException) {
            val realDetail = "url=$currentUrl code=${error.errorCodeName}(${error.errorCode}) msg=${error.message}"
            Log.e(TAG, "रील वीडियो प्लेबैक त्रुटि: $realDetail", error)
            runCatching {
                FirebaseCrashlytics.getInstance().apply {
                    log("SharedReelPlayer error: $realDetail")
                    recordException(error)
                }
            }
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                hasRenderedFirstFrame = false,
                hasError = true,
                errorMessageHindi = "वीडियो लोड नहीं हो सका। कृपया इंटरनेट जाँच कर दोबारा कोशिश करें।"
            )
        }
    }

    @Synchronized
    fun getOrCreatePlayer(context: Context): ExoPlayer? {
        exoPlayer?.let { return it }
        return runCatching {
            val appContext = context.applicationContext ?: context
            val httpFactory = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(15_000)
                .setUserAgent("OadRajputSamaj-Android/1.0")
            val dataSourceFactory = DefaultDataSource.Factory(appContext, httpFactory)
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    /* minBufferMs = */ 2_500,
                    /* maxBufferMs = */ 12_000,
                    /* bufferForPlaybackMs = */ 500,
                    /* bufferForPlaybackAfterRebufferMs = */ 1_000
                )
                .setTargetBufferBytes(5 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(false)
                .build()
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()

            ExoPlayer.Builder(appContext)
                .setMediaSourceFactory(mediaSourceFactory)
                .setLoadControl(loadControl)
                .setAudioAttributes(audioAttrs, false)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
                    addListener(listener)
                }
                .also { exoPlayer = it }
        }.onFailure { t ->
            Log.e(TAG, "ExoPlayer बनाने में त्रुटि: ${t.message}", t)
            runCatching { FirebaseCrashlytics.getInstance().recordException(t) }
        }.getOrNull()
    }

    @Synchronized
    fun switchToMedia(
        context: Context,
        httpsUrl: String,
        loop: Boolean = true,
        playWhenReady: Boolean = true,
        isMuted: Boolean = false
    ) {
        val cleanUrl = httpsUrl.trim()
        if (!cleanUrl.startsWith("https://", ignoreCase = true) ||
            !com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(cleanUrl)
        ) {
            Log.w(TAG, "अमान्य या खाली रील URL छोड़ा गया: $cleanUrl")
            stopPlayback()
            _state.value = SharedReelPlayerState(
                activeUrl = cleanUrl,
                hasError = true,
                errorMessageHindi = "वीडियो लोड नहीं हो सका। लिंक उपलब्ध नहीं है।"
            )
            return
        }

        val player = getOrCreatePlayer(context) ?: run {
            _state.value = SharedReelPlayerState(
                activeUrl = cleanUrl,
                hasError = true,
                errorMessageHindi = "वीडियो प्लेयर शुरू नहीं हो सका।"
            )
            return
        }

        runCatching {
            player.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            player.volume = if (isMuted) 0f else 1f
            if (currentUrl == cleanUrl && !_state.value.hasError && player.mediaItemCount > 0) {
                player.playWhenReady = playWhenReady
                if (playWhenReady && player.playbackState == Player.STATE_IDLE) {
                    player.prepare()
                }
                if (playWhenReady) player.play() else player.pause()
                return
            }

            // स्क्रॉल पर पुराना वीडियो बंद करके नया https:// URL चलाएँ
            player.stop()
            player.clearMediaItems()
            currentUrl = cleanUrl
            _state.value = SharedReelPlayerState(
                activeUrl = cleanUrl,
                isBuffering = true,
                isPlaying = false,
                hasRenderedFirstFrame = false,
                hasError = false,
                errorMessageHindi = null
            )
            player.setMediaItem(MediaItem.fromUri(Uri.parse(cleanUrl)))
            player.playWhenReady = playWhenReady
            player.prepare()
            if (playWhenReady) player.play()
        }.onFailure { t ->
            Log.e(TAG, "वीडियो बदलने में त्रुटि ($cleanUrl): ${t.message}", t)
            runCatching { FirebaseCrashlytics.getInstance().recordException(t) }
            _state.value = SharedReelPlayerState(
                activeUrl = cleanUrl,
                hasError = true,
                errorMessageHindi = "वीडियो लोड नहीं हो सका। कृपया दोबारा कोशिश करें।"
            )
        }
    }

    @Synchronized
    fun reloadCurrent(
        context: Context,
        fallbackUrl: String = currentUrl,
        loop: Boolean = true,
        isMuted: Boolean = false
    ) {
        val candidate = fallbackUrl.trim()
        val target = when {
            candidate.startsWith("https://", ignoreCase = true) &&
                com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(candidate) -> candidate
            currentUrl.startsWith("https://", ignoreCase = true) &&
                com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(currentUrl) -> currentUrl
            else -> ""
        }
        if (target.isBlank()) {
            stopPlayback()
            _state.value = SharedReelPlayerState(
                activeUrl = candidate,
                isBuffering = false,
                hasError = true,
                errorMessageHindi = "वीडियो लोड नहीं हो सका। लिंक उपलब्ध नहीं है।"
            )
            return
        }
        val player = getOrCreatePlayer(context) ?: return
        runCatching {
            player.stop()
            player.clearMediaItems()
            currentUrl = target
            _state.value = SharedReelPlayerState(
                activeUrl = target,
                isBuffering = true,
                isPlaying = false,
                hasRenderedFirstFrame = false,
                hasError = false,
                errorMessageHindi = null
            )
            player.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            player.volume = if (isMuted) 0f else 1f
            player.setMediaItem(MediaItem.fromUri(Uri.parse(target)))
            player.playWhenReady = true
            player.prepare()
            player.play()
        }.onFailure { t ->
            Log.e(TAG, "वीडियो रीलोड त्रुटि ($target): ${t.message}", t)
            runCatching { FirebaseCrashlytics.getInstance().recordException(t) }
            _state.value = _state.value.copy(
                isBuffering = false,
                hasError = true,
                errorMessageHindi = "वीडियो लोड नहीं हो सका। कृपया इंटरनेट जाँच कर दोबारा कोशिश करें।"
            )
        }
    }

    @Synchronized
    fun attachToPlayerView(playerView: PlayerView, context: Context) {
        val player = getOrCreatePlayer(context) ?: return
        val previous = attachedViewRef?.get()
        if (previous != null && previous !== playerView) {
            runCatching { previous.player = null }
        }
        if (playerView.player !== player) {
            playerView.player = player
        }
        attachedViewRef = WeakReference(playerView)
    }

    @Synchronized
    fun detachPlayerView(playerView: PlayerView) {
        if (attachedViewRef?.get() === playerView) {
            attachedViewRef = null
        }
        if (playerView.player != null) {
            runCatching { playerView.player = null }
        }
    }

    @Synchronized
    fun setMuted(muted: Boolean) {
        runCatching { exoPlayer?.volume = if (muted) 0f else 1f }
    }

    @Synchronized
    fun togglePlayPause(): Boolean {
        val player = exoPlayer ?: return false
        return runCatching {
            val nextPlay = !player.isPlaying
            player.playWhenReady = nextPlay
            if (nextPlay) player.play() else player.pause()
            nextPlay
        }.getOrDefault(false)
    }

    @Synchronized
    fun pause() {
        runCatching {
            exoPlayer?.playWhenReady = false
            exoPlayer?.pause()
        }
    }

    @Synchronized
    fun stopPlayback() {
        runCatching {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        }
        currentUrl = ""
        _state.value = SharedReelPlayerState()
    }

    @Synchronized
    fun release() {
        runCatching {
            attachedViewRef?.get()?.player = null
            attachedViewRef = null
            exoPlayer?.removeListener(listener)
            exoPlayer?.stop()
            exoPlayer?.clearVideoSurface()
            exoPlayer?.release()
        }
        exoPlayer = null
        currentUrl = ""
        _state.value = SharedReelPlayerState()
    }
}
