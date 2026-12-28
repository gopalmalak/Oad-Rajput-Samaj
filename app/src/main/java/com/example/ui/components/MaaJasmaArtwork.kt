package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import java.io.File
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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

fun isVideoMediaUrl(
    url: String?,
    mediaType: String? = null,
    context: android.content.Context? = null
): Boolean {
    val clean = url?.trim().orEmpty()
    val lower = clean.lowercase()
    if (lower.startsWith("data:image/")) return false

    val hasExplicitVideoExt = lower.contains(".mp4") ||
        lower.contains(".m4v") ||
        lower.contains(".webm") ||
        lower.contains(".3gp") ||
        lower.contains(".mov") ||
        lower.contains(".mkv") ||
        lower.contains(".m3u8")

    if (mediaType.equals("VIDEO", ignoreCase = true)) return true
    if (mediaType.equals("IMAGE", ignoreCase = true)) return hasExplicitVideoExt
    if (clean.isBlank()) return false

    if (context != null && (clean.startsWith("content://", ignoreCase = true) || clean.startsWith("file://", ignoreCase = true))) {
        val mimeType = runCatching { context.contentResolver.getType(Uri.parse(clean)) }.getOrNull()
        if (!mimeType.isNullOrBlank()) {
            if (mimeType.startsWith("video/", ignoreCase = true)) return true
            if (mimeType.startsWith("image/", ignoreCase = true)) return false
        }
    }

    if (hasExplicitVideoExt ||
        lower.contains("/video/") ||
        lower.contains("%2fvideo%2f") ||
        lower.contains("media_vid_") ||
        lower.contains("content://media/external/video") ||
        lower.contains("video%3a")
    ) {
        return true
    }

    if (context != null && (clean.startsWith("content://", ignoreCase = true) || clean.startsWith("file://", ignoreCase = true))) {
        val hasVideoTrack = runCatching {
            val retriever = android.media.MediaMetadataRetriever()
            try {
                retriever.setDataSource(context.applicationContext, Uri.parse(clean))
                retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes"
            } finally {
                runCatching { retriever.release() }
            }
        }.getOrDefault(false)
        if (hasVideoTrack) return true
    }

    return false
}

/**
 * Memory-bounded LRU cache for extracted video thumbnail frames (max 4 MB).
 * Cleared automatically on low memory / trim memory from [com.example.SamajApplication].
 */
object VideoThumbnailCache {
    private const val MAX_CACHE_BYTES = 4 * 1024 * 1024

    private val cache = object : android.util.LruCache<String, android.graphics.Bitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: android.graphics.Bitmap): Int {
            return value.allocationByteCount.coerceAtLeast(1)
        }
    }

    fun get(key: String): android.graphics.Bitmap? = synchronized(cache) {
        cache.get(key)?.takeIf { !it.isRecycled }
    }

    fun put(key: String, bitmap: android.graphics.Bitmap) {
        if (bitmap.isRecycled) return
        synchronized(cache) {
            cache.put(key, bitmap)
        }
    }

    fun clear() {
        synchronized(cache) {
            cache.evictAll()
        }
    }
}

/**
 * Safely extracts a scaled real frame from a local (content://, file://) or remote (http/https)
 * video URI/URL on a background thread, bounded to [maxSizePx] to keep bitmap RSS low.
 */
suspend fun loadVideoThumbnailBitmap(
    context: android.content.Context,
    videoUrl: String,
    maxSizePx: Int = 480
): android.graphics.Bitmap? {
    val cleanUrl = videoUrl.trim()
    if (cleanUrl.isBlank()) return null
    val targetMaxPx = maxSizePx.coerceIn(64, 480)
    val cacheKey = "${cleanUrl}|$targetMaxPx"
    VideoThumbnailCache.get(cacheKey)?.let { return it }

    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        VideoThumbnailCache.get(cacheKey)?.let { return@withContext it }
        val appContext = context.applicationContext
        val retriever = android.media.MediaMetadataRetriever()
        try {
            if (cleanUrl.startsWith("content://", ignoreCase = true) ||
                cleanUrl.startsWith("file://", ignoreCase = true)
            ) {
                retriever.setDataSource(appContext, Uri.parse(cleanUrl))
            } else if (cleanUrl.startsWith("http://", ignoreCase = true) ||
                cleanUrl.startsWith("https://", ignoreCase = true)
            ) {
                val headersSet = runCatching {
                    retriever.setDataSource(
                        cleanUrl,
                        mapOf("User-Agent" to "OadRajputSamaj-Android/1.0")
                    )
                }
                if (headersSet.isFailure) {
                    retriever.setDataSource(cleanUrl, emptyMap())
                }
            } else {
                return@withContext null
            }

            fun extractFrame(timeUs: Long): android.graphics.Bitmap? {
                return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        timeUs,
                        android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        targetMaxPx,
                        targetMaxPx
                    )
                } else {
                    retriever.getFrameAtTime(
                        timeUs,
                        android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                }
            }

            // Try 0.5s, 1s, 0s, then any available sync frame to avoid black fade-ins
            val rawFrame = runCatching { extractFrame(500_000L) }.getOrNull()
                ?: runCatching { extractFrame(1_000_000L) }.getOrNull()
                ?: runCatching { extractFrame(0L) }.getOrNull()
                ?: runCatching { retriever.getFrameAtTime(-1L) }.getOrNull()
                ?: return@withContext null

            val scaledBitmap = if (rawFrame.width > targetMaxPx || rawFrame.height > targetMaxPx) {
                val scale = targetMaxPx.toFloat() / maxOf(rawFrame.width, rawFrame.height).toFloat()
                val targetW = (rawFrame.width * scale).toInt().coerceAtLeast(1)
                val targetH = (rawFrame.height * scale).toInt().coerceAtLeast(1)
                val resized = android.graphics.Bitmap.createScaledBitmap(rawFrame, targetW, targetH, true)
                if (resized !== rawFrame) rawFrame.recycle()
                resized
            } else {
                rawFrame
            }

            val compactBitmap = if (scaledBitmap.config != android.graphics.Bitmap.Config.RGB_565) {
                val converted = runCatching {
                    scaledBitmap.copy(android.graphics.Bitmap.Config.RGB_565, false)
                }.getOrNull()
                if (converted != null) {
                    if (converted !== scaledBitmap) scaledBitmap.recycle()
                    converted
                } else {
                    scaledBitmap
                }
            } else {
                scaledBitmap
            }

            VideoThumbnailCache.put(cacheKey, compactBitmap)
            compactBitmap
        } catch (t: Throwable) {
            Log.w("VideoThumbnailLoader", "Could not extract video frame for ${cleanUrl.take(80)}: ${t.message}")
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}

/**
 * Displays a real extracted video thumbnail frame for Profile Grids, inactive Reel Feed pages,
 * Editor Filter thumbnails, and Player first-frame backdrops (replacing static text placeholders).
 */
@Composable
fun VideoFrameThumbnailImage(
    videoUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    thumbnailUrl: String = "",
    contentScale: ContentScale = ContentScale.Crop,
    colorFilter: androidx.compose.ui.graphics.ColorFilter? = null,
    maxSizePx: Int = 480,
    showPlayIconOverlay: Boolean = false
) {
    val context = LocalContext.current
    val cleanThumbUrl = remember(thumbnailUrl) { thumbnailUrl.trim() }
    val hasRemoteThumb = remember(cleanThumbUrl) { isRenderableMediaUrl(cleanThumbUrl) }
    var thumbLoadFailed by remember(cleanThumbUrl) { mutableStateOf(false) }

    val cleanUrl = remember(videoUrl) { videoUrl.trim() }
    val cacheKey = remember(cleanUrl, maxSizePx) { "$cleanUrl|$maxSizePx" }
    val useRemoteThumb = hasRemoteThumb && !thumbLoadFailed

    var frameBitmap by remember(cacheKey) { mutableStateOf(VideoThumbnailCache.get(cacheKey)) }
    var isLoading by remember(cacheKey, useRemoteThumb) {
        mutableStateOf(!useRemoteThumb && frameBitmap == null && cleanUrl.isNotBlank())
    }

    androidx.compose.runtime.DisposableEffect(cacheKey) {
        onDispose {
            frameBitmap = null
        }
    }

    LaunchedEffect(cacheKey, useRemoteThumb) {
        if (useRemoteThumb) {
            isLoading = false
            return@LaunchedEffect
        }
        if (cleanUrl.isBlank()) {
            frameBitmap = null
            isLoading = false
            return@LaunchedEffect
        }
        val cached = VideoThumbnailCache.get(cacheKey)
        if (cached != null) {
            frameBitmap = cached
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        val extracted = loadVideoThumbnailBitmap(context, cleanUrl, maxSizePx)
        frameBitmap = extracted
        isLoading = false
    }

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val currentBitmap = frameBitmap?.takeIf { !it.isRecycled }
        if (useRemoteThumb) {
            val req = remember(cleanThumbUrl, maxSizePx) {
                buildBoundedImageRequest(
                    context = context,
                    url = cleanThumbUrl,
                    maxWidthPx = maxSizePx,
                    maxHeightPx = maxSizePx,
                    preferRgb565 = true
                )
            }
            AsyncImage(
                model = req,
                contentDescription = contentDescription,
                contentScale = contentScale,
                colorFilter = colorFilter,
                onError = { thumbLoadFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else if (isLoading) {
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.85f),
                strokeWidth = 2.2.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = contentDescription,
                tint = BrightGold.copy(alpha = 0.72f),
                modifier = Modifier.size(34.dp)
            )
        }

        if (showPlayIconOverlay && (useRemoteThumb || currentBitmap != null)) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Memory-bounded LRU cache for decoded Base64 image byte arrays (max 8 MB) so scrolling
 * Profile, Directory, and Chat lists never re-decodes Base64 images on the Main thread.
 */
object Base64ImageBytesCache {
    private const val MAX_CACHE_BYTES = 8 * 1024 * 1024

    private val cache = object : android.util.LruCache<String, ByteArray>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size.coerceAtLeast(1)
    }

    fun keyFor(trimmed: String): String = "b64_${trimmed.hashCode()}_${trimmed.length}"

    fun get(key: String): ByteArray? = synchronized(cache) { cache.get(key) }

    fun put(key: String, bytes: ByteArray) {
        if (bytes.isEmpty() || bytes.size > MAX_CACHE_BYTES / 2) return
        synchronized(cache) { cache.put(key, bytes) }
    }

    fun clear() {
        synchronized(cache) { cache.evictAll() }
    }
}

fun toCoilImageModel(url: String): Any {
    val trimmed = url.trim()
    if (trimmed.startsWith("data:image/", ignoreCase = true)) {
        val cacheKey = Base64ImageBytesCache.keyFor(trimmed)
        Base64ImageBytesCache.get(cacheKey)?.let { return it }
        val commaIndex = trimmed.indexOf(',')
        if (commaIndex > 0 && commaIndex < trimmed.length - 1) {
            val base64Part = trimmed.substring(commaIndex + 1)
            val decoded = runCatching {
                android.util.Base64.decode(base64Part, android.util.Base64.DEFAULT)
            }.getOrNull()
            if (decoded != null && decoded.isNotEmpty()) {
                Base64ImageBytesCache.put(cacheKey, decoded)
                return decoded
            }
        }
    }
    return trimmed
}

/**
 * Decodes Base64 data:image URIs on [kotlinx.coroutines.Dispatchers.Default] with LRU caching.
 * Network/content URLs return immediately without background work.
 */
suspend fun resolveCoilImageModelAsync(url: String): Any {
    val trimmed = url.trim()
    if (!trimmed.startsWith("data:image/", ignoreCase = true)) {
        return trimmed
    }
    val cacheKey = Base64ImageBytesCache.keyFor(trimmed)
    Base64ImageBytesCache.get(cacheKey)?.let { return it }
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        Base64ImageBytesCache.get(cacheKey)?.let { return@withContext it }
        val commaIndex = trimmed.indexOf(',')
        if (commaIndex > 0 && commaIndex < trimmed.length - 1) {
            val base64Part = trimmed.substring(commaIndex + 1)
            val decoded = runCatching {
                android.util.Base64.decode(base64Part, android.util.Base64.DEFAULT)
            }.getOrNull()
            if (decoded != null && decoded.isNotEmpty()) {
                Base64ImageBytesCache.put(cacheKey, decoded)
                return@withContext decoded
            }
        }
        trimmed
    }
}

/**
 * Builds a memory-safe, bounded Coil [coil.request.ImageRequest] using an already-resolved
 * data model (e.g., cached ByteArray from [resolveCoilImageModelAsync] or URL string).
 */
fun buildBoundedImageRequestWithModel(
    context: android.content.Context,
    rawUrl: String,
    dataModel: Any,
    maxWidthPx: Int = 1080,
    maxHeightPx: Int = 1080,
    preferRgb565: Boolean = true
): coil.request.ImageRequest {
    val trimmed = rawUrl.trim()
    val safeWidth = maxWidthPx.coerceIn(48, 1080)
    val safeHeight = maxHeightPx.coerceIn(48, 1080)
    val builder = coil.request.ImageRequest.Builder(context.applicationContext)
        .data(dataModel)
        .size(safeWidth, safeHeight)
        .precision(coil.size.Precision.INEXACT)
        .scale(coil.size.Scale.FIT)
        .allowRgb565(preferRgb565)
        .bitmapConfig(
            if (preferRgb565) android.graphics.Bitmap.Config.RGB_565
            else android.graphics.Bitmap.Config.ARGB_8888
        )
        .crossfade(150)

    if (trimmed.startsWith("data:image/", ignoreCase = true)) {
        val cacheKey = "data_img_${trimmed.hashCode()}_${trimmed.length}_${safeWidth}x${safeHeight}"
        builder.memoryCacheKey(cacheKey)
    }
    return builder.build()
}

/**
 * Builds a memory-safe, bounded Coil [coil.request.ImageRequest] that caps decoded bitmap
 * dimensions (preventing full-resolution multi-megapixel bitmap allocations in anonymous RSS/swap),
 * prefers RGB_565 when transparency is unnecessary, and assigns a stable memoryCacheKey for
 * Base64 data:image URIs so scrolling never decodes duplicate bitmaps.
 */
fun buildBoundedImageRequest(
    context: android.content.Context,
    url: String,
    maxWidthPx: Int = 1080,
    maxHeightPx: Int = 1080,
    preferRgb565: Boolean = true
): coil.request.ImageRequest {
    val trimmed = url.trim()
    val dataModel = toCoilImageModel(trimmed)
    return buildBoundedImageRequestWithModel(
        context = context,
        rawUrl = trimmed,
        dataModel = dataModel,
        maxWidthPx = maxWidthPx,
        maxHeightPx = maxHeightPx,
        preferRgb565 = preferRgb565
    )
}

@Composable
fun RobustRemoteMediaImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    colorFilter: androidx.compose.ui.graphics.ColorFilter? = null,
    maxImagePx: Int = 1080,
    onAspectRatioResolved: ((Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val currentOnAspectRatioResolved by rememberUpdatedState(onAspectRatioResolved)
    val trimmedUrl = remember(url) { url.trim() }
    val isDataUri = remember(trimmedUrl) { trimmedUrl.startsWith("data:image/", ignoreCase = true) }
    val resolvedModel by androidx.compose.runtime.produceState<Any?>(
        initialValue = if (isDataUri) Base64ImageBytesCache.get(Base64ImageBytesCache.keyFor(trimmedUrl)) else trimmedUrl,
        key1 = trimmedUrl
    ) {
        value = resolveCoilImageModelAsync(trimmedUrl)
    }
    val request = androidx.compose.runtime.remember(trimmedUrl, resolvedModel, maxImagePx) {
        resolvedModel?.let { model ->
            buildBoundedImageRequestWithModel(
                context = context,
                rawUrl = trimmedUrl,
                dataModel = model,
                maxWidthPx = maxImagePx,
                maxHeightPx = maxImagePx,
                preferRgb565 = true
            )
        }
    }
    coil.compose.SubcomposeAsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        colorFilter = colorFilter,
        onSuccess = { state ->
            val d = state.result.drawable
            val w = d.intrinsicWidth
            val h = d.intrinsicHeight
            if (w > 0 && h > 0) {
                currentOnAspectRatioResolved?.invoke(w.toFloat() / h.toFloat())
            }
        },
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

private fun resolvePlayableVideoUri(context: Context, rawUrl: String): Uri? {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return null
    return runCatching {
        if (trimmed.startsWith("data:") || isBase64String(trimmed)) {
            val hash = Math.abs(trimmed.hashCode()).toString()
            val cacheFile = File(context.cacheDir, "reel_video_cache_$hash.mp4")
            if (!cacheFile.exists() || cacheFile.length() <= 0L) {
                val base64Data = if (trimmed.contains(",")) trimmed.substringAfter(",") else trimmed
                val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                if (bytes.isNotEmpty()) {
                    cacheFile.writeBytes(bytes)
                }
            }
            if (cacheFile.exists() && cacheFile.length() > 0L) {
                return@runCatching Uri.fromFile(cacheFile)
            }
        }
        Uri.parse(trimmed)
    }.getOrNull()
}

private fun isBase64String(s: String): Boolean {
    if (s.length < 100 || s.contains("://") || s.contains(" ")) return false
    return runCatching {
        android.util.Base64.decode(s.take(200), android.util.Base64.DEFAULT)
        true
    }.getOrDefault(false)
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun InAppVideoPlayerBox(
    videoUrl: String,
    modifier: Modifier = Modifier,
    thumbnailUrl: String = "",
    autoPlay: Boolean = true,
    loop: Boolean = true,
    showControls: Boolean = true,
    muteButtonAtTopStart: Boolean = false,
    muteButtonStartOffsetDp: Int = 14,
    forceMuteOriginalAudio: Boolean = false,
    resizeModeFit: Boolean = true,
    onPlayStateChanged: ((Boolean) -> Unit)? = null,
    onBufferingChanged: ((Boolean) -> Unit)? = null,
    onVideoAspectRatioChanged: ((Float) -> Unit)? = null,
    errorReasonOverride: String? = null,
    onPlaybackErrorRefreshRequested: ((attempt: Int, reason: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val cleanUrl = remember(videoUrl) { videoUrl.trim() }
    val currentOnPlayStateChanged by rememberUpdatedState(onPlayStateChanged)
    val currentOnBufferingChanged by rememberUpdatedState(onBufferingChanged)
    val currentOnVideoAspectRatioChanged by rememberUpdatedState(onVideoAspectRatioChanged)
    val currentOnPlaybackErrorRefreshRequested by rememberUpdatedState(onPlaybackErrorRefreshRequested)

    var retryAttempt by remember(cleanUrl) { mutableStateOf(0) }
    var silentAutoRetryUsed by remember(cleanUrl) { mutableStateOf(false) }
    var errorReasonHindi by remember(cleanUrl, retryAttempt) { mutableStateOf<String?>(null) }
    var isBuffering by remember(cleanUrl, retryAttempt) { mutableStateOf(cleanUrl.isNotBlank()) }
    var isPlayerReady by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var isStalled by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var hasRenderedFirstFrame by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var isUserPaused by remember(cleanUrl) { mutableStateOf(!autoPlay) }
    var isMuted by remember(cleanUrl) { mutableStateOf(false) }
    var hasError by remember(cleanUrl, retryAttempt) { mutableStateOf(false) }
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED))
    }
    var playerViewRef by remember(cleanUrl, retryAttempt) { mutableStateOf<PlayerView?>(null) }

    val isHttpScheme = cleanUrl.startsWith("http://", ignoreCase = true) ||
        cleanUrl.startsWith("https://", ignoreCase = true)
    val isLocalOrEmbeddedUri = cleanUrl.startsWith("content://", ignoreCase = true) ||
        cleanUrl.startsWith("file://", ignoreCase = true) ||
        cleanUrl.startsWith("data:", ignoreCase = true)
    val isUrlStructurallyValid = remember(cleanUrl) {
        when {
            cleanUrl.isBlank() -> false
            isHttpScheme -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(cleanUrl)
            isLocalOrEmbeddedUri -> true
            else -> false
        }
    }

    // Keep play/pause synced when pager page or modal visibility toggles autoPlay
    LaunchedEffect(autoPlay, cleanUrl) {
        isUserPaused = !autoPlay
    }

    // IMPORTANT: Allow tapping Play even when autoPlay = false (e.g. Post feed cards)!
    val shouldPlay = !isUserPaused && isLifecycleResumed && !hasError

    val targetResizeMode = if (resizeModeFit) {
        AspectRatioFrameLayout.RESIZE_MODE_FIT
    } else {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }
    val targetScalingMode = if (resizeModeFit) {
        androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT
    } else {
        androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
    }

    // Build memory-bounded ExoPlayer with applicationContext to avoid Activity leaks & excessive buffer RSS
    val exoPlayer: ExoPlayer? = remember(cleanUrl, retryAttempt) {
        runCatching {
            val appContext = context.applicationContext ?: context
            val httpFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(15_000)
                .setUserAgent("OadRajputSamaj-Android/1.0")
            val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(appContext, httpFactory)
            val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(dataSourceFactory)
            val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    /* minBufferMs = */ 2_500,
                    /* maxBufferMs = */ 10_000,
                    /* bufferForPlaybackMs = */ 500,
                    /* bufferForPlaybackAfterRebufferMs = */ 1_000
                )
                .setTargetBufferBytes(4 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(false)
                .build()
            val audioAttrs = androidx.media3.common.AudioAttributes.Builder()
                .setUsage(androidx.media3.common.C.USAGE_MEDIA)
                .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()

            ExoPlayer.Builder(appContext)
                .setMediaSourceFactory(mediaSourceFactory)
                .setLoadControl(loadControl)
                .setAudioAttributes(audioAttrs, false)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .apply {
                    repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                    videoScalingMode = targetScalingMode
                    volume = if (isMuted || forceMuteOriginalAudio) 0f else 1f
                    playWhenReady = !isUserPaused && isLifecycleResumed
                    if (isUrlStructurallyValid) {
                        val parsedUri = resolvePlayableVideoUri(appContext, cleanUrl)
                        if (parsedUri != null) {
                            setMediaItem(MediaItem.fromUri(parsedUri))
                            prepare()
                        }
                    }
                }
        }.onFailure { t ->
            Log.w("InAppVideoPlayerBox", "ExoPlayer init failed safely: ${t.message}")
        }.getOrNull()
    }

    LaunchedEffect(exoPlayer, isUrlStructurallyValid, cleanUrl) {
        if (!isUrlStructurallyValid) {
            val reason = "वीडियो लिंक अमान्य या अधूरा है।"
            errorReasonHindi = reason
            isBuffering = false
            hasError = true
            if (!silentAutoRetryUsed) {
                silentAutoRetryUsed = true
                currentOnPlaybackErrorRefreshRequested?.invoke(1, reason)
            }
        } else if (exoPlayer == null && cleanUrl.isNotBlank()) {
            errorReasonHindi = "वीडियो प्लेयर प्रारंभ नहीं हो सका।"
            hasError = true
            isBuffering = false
        }
    }

    DisposableEffect(exoPlayer, loop) {
        val player = exoPlayer
        if (player == null) {
            return@DisposableEffect onDispose {}
        }
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val bufferingNow = playbackState == Player.STATE_BUFFERING
                isBuffering = bufferingNow
                currentOnBufferingChanged?.invoke(bufferingNow)
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    isBuffering = false
                    isPlayerReady = true
                    isStalled = false
                    currentOnBufferingChanged?.invoke(false)
                    if (player.videoSize.width > 0 && player.videoSize.height > 0) {
                        hasRenderedFirstFrame = true
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    if (loop) {
                        isUserPaused = false
                        runCatching {
                            player.seekTo(0L)
                            player.playWhenReady = isLifecycleResumed
                            if (isLifecycleResumed) {
                                player.play()
                            }
                        }
                    } else {
                        isUserPaused = true
                        currentOnPlayStateChanged?.invoke(false)
                    }
                } else if (playbackState == Player.STATE_IDLE) {
                    isPlayerReady = false
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                isPlayerReady = true
                isBuffering = false
                isStalled = false
                hasError = false
                currentOnBufferingChanged?.invoke(false)
            }

            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val ratio = (videoSize.width * videoSize.pixelWidthHeightRatio) / videoSize.height.toFloat()
                    if (ratio.isFinite() && ratio > 0f) {
                        currentOnVideoAspectRatioChanged?.invoke(ratio)
                    }
                    if (player.playbackState == Player.STATE_READY) {
                        hasRenderedFirstFrame = true
                        isPlayerReady = true
                        isBuffering = false
                        isStalled = false
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                currentOnPlayStateChanged?.invoke(playing)
                if (playing && player.playbackState == Player.STATE_READY) {
                    isBuffering = false
                    isPlayerReady = true
                    if (player.videoSize.width > 0 && player.videoSize.height > 0) {
                        hasRenderedFirstFrame = true
                    }
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val reason = when (error.errorCode) {
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                        "इंटरनेट कनेक्शन कमजोर है या नेटवर्क उपलब्ध नहीं है।"
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED ->
                        "वीडियो लिंक समाप्त या सर्वर पर उपलब्ध नहीं है।"
                    androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                    androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FAILED,
                    androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ->
                        "इस वीडियो फ़ॉर्मेट को चलाने में समस्या आई।"
                    androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
                    androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
                    androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ->
                        "वीडियो फ़ाइल अधूरी या क्षतिग्रस्त है।"
                    else -> "नेटवर्क या वीडियो सर्वर अस्थायी रूप से अनुपलब्ध है।"
                }
                Log.w("InAppVideoPlayerBox", "ExoPlayer playback error (${error.errorCodeName}): ${error.message}")
                errorReasonHindi = reason
                hasError = true
                isPlayerReady = false
                isBuffering = false
                hasRenderedFirstFrame = false
                currentOnBufferingChanged?.invoke(false)
                currentOnPlayStateChanged?.invoke(false)
            }
        }
        runCatching {
            player.addListener(listener)
            val currentState = player.playbackState
            if (currentState == Player.STATE_READY) {
                hasError = false
                isPlayerReady = true
                isBuffering = false
                if (player.videoSize.width > 0 && player.videoSize.height > 0) {
                    hasRenderedFirstFrame = true
                }
            } else if (currentState == Player.STATE_ENDED && loop) {
                player.seekTo(0L)
                player.playWhenReady = !isUserPaused && isLifecycleResumed
                if (!isUserPaused && isLifecycleResumed) {
                    player.play()
                }
            }
        }

        onDispose {
            runCatching { player.removeListener(listener) }
            runCatching {
                playerViewRef?.player = null
                playerViewRef = null
                player.stop()
                player.clearVideoSurface()
                player.release()
            }
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val player = exoPlayer
        if (player == null) {
            return@DisposableEffect onDispose {}
        }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START,
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    isLifecycleResumed = true
                    runCatching {
                        playerViewRef?.let { pv ->
                            if (pv.player !== player) {
                                pv.player = player
                            }
                            pv.onResume()
                        }
                        if (player.playbackState == Player.STATE_IDLE && cleanUrl.isNotBlank() && !hasError) {
                            player.prepare()
                        } else if (player.playbackState == Player.STATE_ENDED && loop && !isUserPaused && !hasError) {
                            player.seekTo(0)
                        }
                        if (!isUserPaused && !hasError && event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            player.playWhenReady = true
                            player.play()
                        }
                    }
                }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> {
                    isLifecycleResumed = false
                    runCatching {
                        player.playWhenReady = false
                        player.pause()
                        playerViewRef?.onPause()
                    }
                }
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    isLifecycleResumed = false
                    runCatching {
                        player.playWhenReady = false
                        player.pause()
                        playerViewRef?.onPause()
                    }
                }
                else -> Unit
            }
        }
        runCatching { lifecycleOwner.lifecycle.addObserver(observer) }
        onDispose {
            runCatching { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    LaunchedEffect(exoPlayer, shouldPlay) {
        val player = exoPlayer ?: return@LaunchedEffect
        runCatching {
            player.playWhenReady = shouldPlay
            if (shouldPlay) {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0)
                    player.prepare()
                } else if (player.playbackState == Player.STATE_IDLE && cleanUrl.isNotBlank()) {
                    if (player.mediaItemCount == 0) {
                        val parsedUri = resolvePlayableVideoUri(context.applicationContext ?: context, cleanUrl)
                        if (parsedUri != null) {
                            player.setMediaItem(MediaItem.fromUri(parsedUri))
                        }
                    }
                    player.prepare()
                }
                player.play()
            } else {
                player.pause()
            }
        }
    }

    LaunchedEffect(exoPlayer, loop) {
        runCatching { exoPlayer?.repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF }
    }

    LaunchedEffect(exoPlayer, targetScalingMode) {
        runCatching { exoPlayer?.videoScalingMode = targetScalingMode }
    }

    LaunchedEffect(exoPlayer, isMuted, forceMuteOriginalAudio) {
        runCatching { exoPlayer?.volume = if (isMuted || forceMuteOriginalAudio) 0f else 1f }
    }

    // Detect prolonged buffering stalls so users always get a visible Reload option
    LaunchedEffect(cleanUrl, retryAttempt, shouldPlay, isBuffering, isPlayerReady, hasRenderedFirstFrame, hasError) {
        if (!hasError && cleanUrl.isNotBlank() && shouldPlay && isBuffering && !isPlayerReady && !hasRenderedFirstFrame) {
            kotlinx.coroutines.delay(10_000L)
            if (!hasError && shouldPlay && isBuffering && !isPlayerReady && !hasRenderedFirstFrame) {
                isStalled = true
            }
        } else {
            isStalled = false
        }
    }

    // पहली प्लेबैक विफलता पर एक बार मूक रीफ्रेश/रीट्राई करें (पहले Firestore से ताज़ा URL लाएँ)
    LaunchedEffect(hasError, cleanUrl, silentAutoRetryUsed, isLifecycleResumed) {
        if (hasError && isLifecycleResumed && !silentAutoRetryUsed && isUrlStructurallyValid) {
            silentAutoRetryUsed = true
            val reason = errorReasonHindi ?: "वीडियो लोड नहीं हो सका।"
            currentOnPlaybackErrorRefreshRequested?.invoke(1, reason)
            kotlinx.coroutines.delay(1_200L)
            if (hasError && isLifecycleResumed) {
                hasError = false
                isPlayerReady = false
                isBuffering = true
                isStalled = false
                hasRenderedFirstFrame = false
                retryAttempt += 1
            }
        }
    }

    val triggerManualReload = {
        hasError = false
        errorReasonHindi = null
        isPlayerReady = false
        isBuffering = true
        isStalled = false
        hasRenderedFirstFrame = false
        isUserPaused = false
        currentOnPlaybackErrorRefreshRequested?.invoke(retryAttempt + 1, "manual_reload")
        runCatching {
            exoPlayer?.let { player ->
                player.stop()
                player.seekTo(0)
            }
        }
        retryAttempt += 1
    }

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Real decoded video thumbnail backdrop shown only until the video first frame renders
        // (or on error) so scrolling never flashes a dark frame or static text card.
        if (cleanUrl.isNotBlank() && (!hasRenderedFirstFrame || hasError)) {
            VideoFrameThumbnailImage(
                videoUrl = cleanUrl,
                thumbnailUrl = thumbnailUrl,
                contentDescription = null,
                contentScale = if (resizeModeFit) ContentScale.Fit else ContentScale.Crop,
                maxSizePx = 720,
                showPlayIconOverlay = false,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (!hasError && cleanUrl.isNotBlank() && exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    val inflated = runCatching {
                        android.view.LayoutInflater.from(ctx)
                            .inflate(com.example.R.layout.view_reel_player_texture, null) as PlayerView
                    }.onFailure { err ->
                        Log.w("InAppVideoPlayerBox", "TextureView PlayerView inflate fallback: ${err.message}")
                    }.getOrElse {
                        runCatching {
                            val themedCtx = android.view.ContextThemeWrapper(ctx, com.example.R.style.Theme_MyApplication)
                            android.view.LayoutInflater.from(themedCtx)
                                .inflate(com.example.R.layout.view_reel_player_texture, null) as PlayerView
                        }.getOrElse {
                            PlayerView(ctx)
                        }
                    }
                    inflated.apply {
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        useController = false
                        setKeepContentOnPlayerReset(true)
                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        resizeMode = targetResizeMode
                        keepScreenOn = shouldPlay
                        player = exoPlayer
                        playerViewRef = this
                    }
                },
                update = { pv ->
                    playerViewRef = pv
                    if (pv.player !== exoPlayer) {
                        pv.player = exoPlayer
                    }
                    if (pv.resizeMode != targetResizeMode) {
                        pv.resizeMode = targetResizeMode
                    }
                    pv.keepScreenOn = shouldPlay
                },
                onRelease = { pv ->
                    if (playerViewRef === pv) {
                        playerViewRef = null
                    }
                    pv.player = null
                    pv.keepScreenOn = false
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val showLoadingSpinner = !hasError && cleanUrl.isNotBlank() &&
            shouldPlay && isBuffering && !isPlayerReady && !hasRenderedFirstFrame
        if (showLoadingSpinner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reel_loading_spinner"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.8.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    if (isStalled) {
                        Button(
                            onClick = triggerManualReload,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary.copy(alpha = 0.92f)),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("reel_stall_reload_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "रीलोड करें",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }

        if (hasError || !isUrlStructurallyValid) {
            val displayReason = errorReasonOverride?.takeIf { it.isNotBlank() }
                ?: errorReasonHindi?.takeIf { it.isNotBlank() }
                ?: if (cleanUrl.isBlank()) "वीडियो लिंक अभी उपलब्ध नहीं है।" else "नेटवर्क या वीडियो लिंक की समस्या के कारण प्लेबैक रुक गया।"
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB3140608))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "वीडियो लोड नहीं हो सका",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = displayReason,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = triggerManualReload,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("reel_error_retry_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reload / Dobara chalayein",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    if (isUrlStructurallyValid && isHttpScheme) {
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
                        val player = exoPlayer ?: return@clickable
                        val wasEnded = player.playbackState == Player.STATE_ENDED
                        val wasIdle = player.playbackState == Player.STATE_IDLE
                        val nextPaused = if (wasEnded || wasIdle) false else !isUserPaused
                        isUserPaused = nextPaused
                        runCatching {
                            if (nextPaused) {
                                player.playWhenReady = false
                                player.pause()
                                currentOnPlayStateChanged?.invoke(false)
                            } else {
                                if (wasEnded) {
                                    player.seekTo(0)
                                }
                                if (wasIdle || wasEnded) {
                                    if (player.mediaItemCount == 0 && cleanUrl.isNotBlank()) {
                                        val parsedUri = resolvePlayableVideoUri(context.applicationContext ?: context, cleanUrl)
                                        if (parsedUri != null) {
                                            player.setMediaItem(MediaItem.fromUri(parsedUri))
                                        }
                                    }
                                    player.prepare()
                                }
                                isStalled = false
                                player.playWhenReady = true
                                player.play()
                                currentOnPlayStateChanged?.invoke(true)
                            }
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

            // Compact Mute & Reload controls (48.dp touch targets with compact 36.dp translucent circles)
            val controlsContainerModifier = if (muteButtonAtTopStart) {
                Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = muteButtonStartOffsetDp.dp, top = 8.dp)
            } else {
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            }
            Row(
                modifier = controlsContainerModifier,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!forceMuteOriginalAudio) {
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.testTag("reel_mute_toggle_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.52f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = triggerManualReload,
                    modifier = Modifier.testTag("reel_manual_reload_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload Video",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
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
                val context = LocalContext.current
                val isDataUri = remember(validPhotoUrl) { validPhotoUrl.startsWith("data:image/", ignoreCase = true) }
                val resolvedAvatarModel by androidx.compose.runtime.produceState<Any?>(
                    initialValue = if (isDataUri) Base64ImageBytesCache.get(Base64ImageBytesCache.keyFor(validPhotoUrl)) else validPhotoUrl,
                    key1 = validPhotoUrl
                ) {
                    value = resolveCoilImageModelAsync(validPhotoUrl)
                }
                val avatarRequest = remember(validPhotoUrl, resolvedAvatarModel) {
                    resolvedAvatarModel?.let { model ->
                        buildBoundedImageRequestWithModel(
                            context = context,
                            rawUrl = validPhotoUrl,
                            dataModel = model,
                            maxWidthPx = 256,
                            maxHeightPx = 256,
                            preferRgb565 = true
                        )
                    }
                }
                if (avatarRequest != null) {
                    AsyncImage(
                        model = avatarRequest,
                        contentDescription = "सदस्य प्रोफ़ाइल फोटो",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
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
