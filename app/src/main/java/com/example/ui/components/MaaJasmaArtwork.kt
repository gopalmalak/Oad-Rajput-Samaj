package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.KesariyaSaffron
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream

/**
 * Royal Rajputi Golden Arch Frame (महल झरोखा) displaying the actual temple shrine photograph of
 * Sati Shiromani Maa Jasma Odan (R.drawable.img_maa_jasma_shrine) on both the Home/Knowledge Hub
 * banner and the Mobile OTP Login screen.
 */
@Composable
fun MaaJasmaDivinePortraitFrame(
    modifier: Modifier = Modifier,
    frameWidth: Dp = 164.dp,
    frameHeight: Dp = 196.dp,
    showCaptionBanner: Boolean = true
) {
    val archShape = RoundedCornerShape(
        topStart = 88.dp,
        topEnd = 88.dp,
        bottomStart = 20.dp,
        bottomEnd = 20.dp
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(frameWidth)
                .height(frameHeight)
                .clip(archShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF4A0A14),
                            Color(0xFF8B1E24),
                            Color(0xFFE65100)
                        )
                    )
                )
                .border(
                    width = 3.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(BrightGold, HeritageGold, SoftGoldCream, HeritageGold)
                    ),
                    shape = archShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Actual Temple Shrine Photograph of Sati Shiromani Maa Jasma Odan
            Image(
                painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                contentDescription = "सती शिरोमणि माता जसमा ओडन",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(archShape)
            )

            // Subtle Inner Golden Rim Highlight
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .border(
                        width = 1.dp,
                        color = BrightGold.copy(alpha = 0.65f),
                        shape = archShape
                    )
            )

            // Bottom Caption Overlay inside the frame
            if (showCaptionBanner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    DeepMaroon.copy(alpha = 0.88f),
                                    DeepMaroon
                                )
                            )
                        )
                        .padding(vertical = 6.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "सती माता जसमा ओडन",
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun RoyalSectionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(SoftGoldCream)
                        .border(1.dp, HeritageGold, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = DeepSaffron,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.8.dp,
                color = HeritageGold.copy(alpha = 0.55f)
            )
            content()
        }
    }
}

@Composable
fun PhonePrivacyShieldBanner(
    text: String = "आपका मोबाइल नंबर पूरी तरह गोपनीय है। चैट में किसी को नंबर नहीं दिखता।",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = PrivacyGreenTint,
        border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Privacy Verified",
                tint = PrivacyGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    color = PrivacyGreen,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

fun isRenderableMediaUrl(url: String?): Boolean {
    val trimmed = url?.trim().orEmpty()
    if (trimmed.isBlank()) return false
    return trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("content://", ignoreCase = true) ||
        trimmed.startsWith("file://", ignoreCase = true) ||
        trimmed.startsWith("data:image/", ignoreCase = true)
}

fun isVideoMediaUrl(url: String?, mediaType: String? = null): Boolean {
    if (mediaType.equals("VIDEO", ignoreCase = true)) return true
    val lower = url?.trim()?.lowercase().orEmpty()
    if (lower.isBlank()) return false
    if (lower.startsWith("data:image/")) return false
    return lower.contains(".mp4") ||
        lower.contains(".m4v") ||
        lower.contains(".webm") ||
        lower.contains(".3gp") ||
        lower.contains(".mov") ||
        lower.contains(".mkv") ||
        lower.contains(".m3u8") ||
        lower.contains("/video/") ||
        lower.contains("%2fvideo%2f") ||
        lower.contains("reels_media") ||
        lower.contains("media_vid_") ||
        lower.contains("content://media/external/video") ||
        lower.contains("video%3a")
}

fun toCoilImageModel(url: String): Any {
    val trimmed = url.trim()
    if (trimmed.startsWith("data:image/", ignoreCase = true)) {
        val commaIndex = trimmed.indexOf(',')
        if (commaIndex > 0 && commaIndex < trimmed.length - 1) {
            val base64Part = trimmed.substring(commaIndex + 1)
            val decoded = runCatching {
                android.util.Base64.decode(base64Part, android.util.Base64.DEFAULT)
            }.getOrNull()
            if (decoded != null && decoded.isNotEmpty()) {
                return decoded
            }
        }
    }
    return trimmed
}

@Composable
fun RobustRemoteMediaImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    colorFilter: androidx.compose.ui.graphics.ColorFilter? = null
) {
    val model = androidx.compose.runtime.remember(url) { toCoilImageModel(url) }
    coil.compose.SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        colorFilter = colorFilter,
        modifier = modifier,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF3E1016), Color(0xFF6B1B22))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = BrightGold,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DeepMaroon, RoyalMaroon)
                        )
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "मीडिया लोड करने में समस्या — कृपया इंटरनेट जाँचें",
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    )
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun InAppVideoPlayerBox(
    videoUrl: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    loop: Boolean = true,
    showControls: Boolean = true,
    muteButtonAtTopStart: Boolean = false,
    muteButtonStartOffsetDp: Int = 14,
    forceMuteOriginalAudio: Boolean = false,
    onPlayStateChanged: ((Boolean) -> Unit)? = null,
    onBufferingChanged: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val cleanUrl = remember(videoUrl) { videoUrl.trim() }

    var retryAttempt by remember(cleanUrl) { mutableStateOf(0) }
    var isBuffering by remember(cleanUrl, retryAttempt) { mutableStateOf(true) }
    var hasRenderedFirstFrame by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var isUserPaused by remember(cleanUrl) { mutableStateOf(!autoPlay) }
    var isMuted by remember(cleanUrl) { mutableStateOf(false) }
    var hasError by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var isLifecycleResumed by remember { mutableStateOf(true) }

    // Whenever active page toggles in VerticalPager, auto-play when active & pause when swiped away
    LaunchedEffect(autoPlay, cleanUrl) {
        isUserPaused = !autoPlay
    }

    val shouldPlay = autoPlay && !isUserPaused && isLifecycleResumed && !hasError

    // Build ExoPlayer synchronously per URL/retry so PlayerView attaches TextureView immediately on first frame
    val exoPlayer = remember(cleanUrl, retryAttempt) {
        val httpFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent("OadRajputSamaj-Android/1.0")
        val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(context, httpFactory)
        val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(dataSourceFactory)
        val audioAttrs = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(androidx.media3.common.C.USAGE_MEDIA)
            .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttrs, false)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                videoScalingMode = androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                volume = if (isMuted || forceMuteOriginalAudio) 0f else 1f
                if (cleanUrl.isNotBlank()) {
                    setMediaItem(MediaItem.fromUri(Uri.parse(cleanUrl)))
                    prepare()
                }
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val bufferingNow = playbackState == Player.STATE_BUFFERING ||
                    (playbackState == Player.STATE_IDLE && !hasError)
                isBuffering = bufferingNow
                onBufferingChanged?.invoke(bufferingNow)
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    isBuffering = false
                    onBufferingChanged?.invoke(false)
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                isBuffering = false
                hasError = false
                onBufferingChanged?.invoke(false)
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                onPlayStateChanged?.invoke(playing)
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e("InAppVideoPlayerBox", "ExoPlayer playback error (${error.errorCodeName}): ${error.message}", error)
                hasError = true
                isBuffering = false
                onBufferingChanged?.invoke(false)
                onPlayStateChanged?.invoke(false)
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            runCatching {
                exoPlayer.stop()
                exoPlayer.clearVideoSurface()
                exoPlayer.release()
            }
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE,
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    isLifecycleResumed = false
                    runCatching { exoPlayer.pause() }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(exoPlayer, shouldPlay) {
        exoPlayer.playWhenReady = shouldPlay
        if (shouldPlay) {
            if (exoPlayer.playbackState == Player.STATE_IDLE && cleanUrl.isNotBlank()) {
                exoPlayer.prepare()
            }
            exoPlayer.play()
        } else {
            exoPlayer.pause()
        }
    }

    LaunchedEffect(exoPlayer, loop) {
        exoPlayer.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    LaunchedEffect(exoPlayer, isMuted, forceMuteOriginalAudio) {
        exoPlayer.volume = if (isMuted || forceMuteOriginalAudio) 0f else 1f
    }

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (!hasError && cleanUrl.isNotBlank()) {
            AndroidView(
                factory = { ctx ->
                    val inflated = android.view.LayoutInflater.from(ctx)
                        .inflate(com.example.R.layout.view_reel_player_texture, null) as PlayerView
                    inflated.apply {
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        keepScreenOn = shouldPlay
                        player = exoPlayer
                    }
                },
                update = { pv ->
                    if (pv.player !== exoPlayer) {
                        pv.player = exoPlayer
                    }
                    if (pv.resizeMode != AspectRatioFrameLayout.RESIZE_MODE_ZOOM) {
                        pv.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    }
                    pv.keepScreenOn = shouldPlay
                },
                onRelease = { pv ->
                    pv.player = null
                    pv.keepScreenOn = false
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val showLoadingSpinner = !hasError && cleanUrl.isNotBlank() &&
            (isBuffering || (shouldPlay && !hasRenderedFirstFrame))
        if (showLoadingSpinner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (hasRenderedFirstFrame) 0.20f else 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.6.dp,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        if (hasError || cleanUrl.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF140608))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "वीडियो लोड नहीं हो सका",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            hasError = false
                            isBuffering = true
                            hasRenderedFirstFrame = false
                            retryAttempt += 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("पुनः प्रयास", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    if (cleanUrl.isNotBlank()) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(cleanUrl), "video/*")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                        ) {
                            Text("बाहर चलाएं", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }

        if (showControls && !hasError && cleanUrl.isNotBlank()) {
            // Center play/pause tap overlay (zero visual ripple tint so video stays pure)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        val nextPaused = !isUserPaused
                        isUserPaused = nextPaused
                        if (nextPaused) {
                            exoPlayer.pause()
                            onPlayStateChanged?.invoke(false)
                        } else {
                            exoPlayer.playWhenReady = true
                            exoPlayer.play()
                            onPlayStateChanged?.invoke(true)
                        }
                    }
            )

            if (isUserPaused) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Video",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            // Minimal translucent mute toggle icon (hidden when an attached music track controls audio)
            if (!forceMuteOriginalAudio) {
                val muteModifier = if (muteButtonAtTopStart) {
                    Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = muteButtonStartOffsetDp.dp, top = 14.dp)
                } else {
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.52f),
                    modifier = muteModifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { isMuted = !isMuted }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute" else "Mute",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoyalMemberAvatar(
    initials: String,
    size: Dp = 52.dp,
    isVerified: Boolean = true,
    avatarStyleId: Int = 0,
    photoUrl: String? = null
) {
    val bgColors = when (avatarStyleId) {
        1 -> listOf(Color(0xFFB71C1C), Color(0xFFFF6F00), Color(0xFFFFCA28)) // Kesariya Royal Safa
        2 -> listOf(Color(0xFF1A237E), Color(0xFF3949AB), Color(0xFFD4AF37)) // Royal Jodhpur Indigo & Gold
        3 -> listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFFFFD54F)) // Emerald Rajputana Crest
        4 -> listOf(Color(0xFF4A148C), Color(0xFF8E24AA), Color(0xFFFFD54F)) // Custom Gallery Portrait
        else -> listOf(RoyalMaroon, DeepSaffron, KesariyaSaffron)
    }

    val validPhotoUrl = photoUrl?.trim()?.takeIf { isRenderableMediaUrl(it) }

    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = bgColors))
                .border(2.2.dp, HeritageGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (validPhotoUrl != null) {
                AsyncImage(
                    model = toCoilImageModel(validPhotoUrl),
                    contentDescription = "सदस्य प्रोफ़ाइल फोटो",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else if (avatarStyleId in 1..4) {
                // Draw a stylized royal portrait silhouette + turban/crest inside the avatar
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w / 2f

                    // Subtle golden halo
                    drawCircle(
                        color = BrightGold.copy(alpha = 0.28f),
                        radius = w * 0.38f,
                        center = Offset(cx, h * 0.42f)
                    )

                    // Shoulders / Achkan coat
                    val coatPath = Path().apply {
                        moveTo(w * 0.18f, h)
                        quadraticBezierTo(cx, h * 0.62f, w * 0.82f, h)
                        close()
                    }
                    drawPath(path = coatPath, color = DeepMaroon.copy(alpha = 0.88f))

                    // Head
                    drawCircle(
                        color = Color(0xFFFFE0B2),
                        radius = w * 0.17f,
                        center = Offset(cx, h * 0.44f)
                    )

                    // Royal Rajputi Safa / Pagdi at top
                    val safaPath = Path().apply {
                        moveTo(w * 0.26f, h * 0.38f)
                        quadraticBezierTo(cx, h * 0.14f, w * 0.74f, h * 0.36f)
                        lineTo(w * 0.68f, h * 0.42f)
                        quadraticBezierTo(cx, h * 0.28f, w * 0.32f, h * 0.42f)
                        close()
                    }
                    drawPath(
                        path = safaPath,
                        color = if (avatarStyleId == 2) BrightGold else Color(0xFFFF6F00)
                    )
                    // Safa jewel kalgi
                    drawCircle(
                        color = BrightGold,
                        radius = w * 0.04f,
                        center = Offset(cx, h * 0.27f)
                    )
                }
            } else {
                Text(
                    text = initials,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp,
                    color = SoftGoldCream
                )
            }
        }
        if (isVerified) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (avatarStyleId > 0) PrivacyGreen else SaffronPrimary)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Verified Samaj Member",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
