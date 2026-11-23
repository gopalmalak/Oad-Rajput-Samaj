package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        lower.contains(".webm") ||
        lower.contains(".3gp") ||
        lower.contains(".mov") ||
        lower.contains(".mkv") ||
        lower.contains("/video/") ||
        lower.contains("%2fvideo%2f") ||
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
    contentScale: ContentScale = ContentScale.Crop
) {
    val model = androidx.compose.runtime.remember(url) { toCoilImageModel(url) }
    coil.compose.SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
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

@Composable
fun InAppVideoPlayerBox(
    videoUrl: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    loop: Boolean = true,
    showControls: Boolean = true
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isPrepared by androidx.compose.runtime.remember(videoUrl) { androidx.compose.runtime.mutableStateOf(false) }
    var isPlaying by androidx.compose.runtime.remember(videoUrl, autoPlay) { androidx.compose.runtime.mutableStateOf(autoPlay) }
    var isMuted by androidx.compose.runtime.remember(videoUrl) { androidx.compose.runtime.mutableStateOf(false) }
    var hasError by androidx.compose.runtime.remember(videoUrl) { androidx.compose.runtime.mutableStateOf(false) }
    var mediaPlayerRef by androidx.compose.runtime.remember(videoUrl) {
        androidx.compose.runtime.mutableStateOf<android.media.MediaPlayer?>(null)
    }
    var videoViewRef by androidx.compose.runtime.remember(videoUrl) {
        androidx.compose.runtime.mutableStateOf<android.widget.VideoView?>(null)
    }

    androidx.compose.runtime.LaunchedEffect(autoPlay, isPrepared) {
        val vv = videoViewRef ?: return@LaunchedEffect
        if (isPrepared) {
            if (autoPlay && isPlaying) {
                runCatching { if (!vv.isPlaying) vv.start() }
            } else {
                runCatching { if (vv.isPlaying) vv.pause() }
            }
        }
    }

    androidx.compose.runtime.DisposableEffect(videoUrl) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            mediaPlayerRef = null
            videoViewRef = null
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (!hasError) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    android.widget.VideoView(ctx).apply {
                        videoViewRef = this
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = loop
                            val vol = if (isMuted) 0f else 1f
                            runCatching { mp.setVolume(vol, vol) }
                            isPrepared = true
                            if (autoPlay) {
                                isPlaying = true
                                runCatching { start() }
                            } else {
                                seekTo(100)
                            }
                        }
                        setOnErrorListener { _, _, _ ->
                            hasError = true
                            isPrepared = false
                            true
                        }
                        runCatching {
                            setVideoURI(android.net.Uri.parse(videoUrl))
                        }.onFailure {
                            hasError = true
                        }
                    }
                },
                update = { vv ->
                    videoViewRef = vv
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (!isPrepared && !hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A070A)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 2.8.dp,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "वीडियो लोड हो रहा है...",
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(DeepMaroon, Color(0xFF140608))))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    text = "🎬 वीडियो प्लेबैक त्रुटि",
                    color = BrightGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "यह वीडियो सीधे बाहरी प्लेयर में खोला जा सकता है।",
                    color = SoftGoldCream,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.material3.Button(
                    onClick = {
                        runCatching {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                setDataAndType(android.net.Uri.parse(videoUrl), "video/*")
                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("वीडियो खोलें", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        if (showControls && !hasError) {
            // Center play/pause tap overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        val vv = videoViewRef ?: return@clickable
                        if (!isPrepared) return@clickable
                        if (vv.isPlaying) {
                            runCatching { vv.pause() }
                            isPlaying = false
                        } else {
                            runCatching { vv.start() }
                            isPlaying = true
                        }
                    }
            )

            if (isPrepared && !isPlaying) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    border = BorderStroke(1.5.dp, BrightGold),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "▶",
                            color = BrightGold,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Mute/unmute pill at bottom-end
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clickable {
                        isMuted = !isMuted
                        val vol = if (isMuted) 0f else 1f
                        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
                    }
            ) {
                Text(
                    text = if (isMuted) "🔇 म्यूट" else "🔊 ध्वनि",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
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
