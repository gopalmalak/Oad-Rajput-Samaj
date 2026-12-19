package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextMutedBrown

/**
 * Instagram-style visual filter presets supported across Photos, Videos, Reels, and Stories.
 */
enum class MediaVisualFilter(
    val id: String,
    val labelHindi: String,
    val swatchColors: List<Color>
) {
    ORIGINAL(
        id = "ORIGINAL",
        labelHindi = "ओरिजिनल",
        swatchColors = listOf(Color(0xFF3E2723), Color(0xFF795548))
    ),
    ROYAL_GOLD(
        id = "ROYAL_GOLD",
        labelHindi = "रॉयल गोल्ड",
        swatchColors = listOf(Color(0xFFD4AF37), Color(0xFF8D5B15))
    ),
    WARM_SUNSET(
        id = "WARM_SUNSET",
        labelHindi = "वॉर्म",
        swatchColors = listOf(Color(0xFFFF7043), Color(0xFFFFB74D))
    ),
    COOL_OCEAN(
        id = "COOL_OCEAN",
        labelHindi = "कूल",
        swatchColors = listOf(Color(0xFF0288D1), Color(0xFF4DD0E1))
    ),
    VINTAGE(
        id = "VINTAGE",
        labelHindi = "विंटेज",
        swatchColors = listOf(Color(0xFF8D6E63), Color(0xFFD7CCC8))
    ),
    MONO(
        id = "MONO",
        labelHindi = "B&W",
        swatchColors = listOf(Color(0xFF212121), Color(0xFF9E9E9E))
    ),
    VIVID(
        id = "VIVID",
        labelHindi = "विविड",
        swatchColors = listOf(Color(0xFFE91E63), Color(0xFFFF9800))
    ),
    DRAMATIC(
        id = "DRAMATIC",
        labelHindi = "ड्रामेटिक",
        swatchColors = listOf(Color(0xFF1A0B12), Color(0xFF6A1B2A))
    );

    fun toColorFilter(): ColorFilter? = when (this) {
        ORIGINAL -> null
        ROYAL_GOLD -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0.04f, 0f, 0f, 10f,
                    0.02f, 1.08f, 0f, 0f, 6f,
                    0f, 0f, 0.88f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        WARM_SUNSET -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.18f, 0.05f, 0f, 0f, 12f,
                    0f, 1.03f, 0f, 0f, 4f,
                    0f, 0f, 0.86f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        COOL_OCEAN -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.90f, 0f, 0f, 0f, -6f,
                    0f, 1.03f, 0.03f, 0f, 4f,
                    0f, 0.04f, 1.18f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        VINTAGE -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.82f, 0.34f, 0.14f, 0f, 8f,
                    0.24f, 0.72f, 0.12f, 0f, 4f,
                    0.16f, 0.24f, 0.54f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        MONO -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0f) }
        )
        VIVID -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(1.42f) }
        )
        DRAMATIC -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.22f, 0f, 0f, 0f, -24f,
                    0f, 1.18f, 0f, 0f, -24f,
                    0f, 0f, 1.24f, 0f, -20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    /**
     * Translucent visual tint overlay for ExoPlayer video views (and subtle finish for stylized cards).
     */
    fun toVideoOverlayBrush(): Brush? = when (this) {
        ORIGINAL -> null
        ROYAL_GOLD -> Brush.verticalGradient(
            listOf(Color(0x38FFD700), Color(0x18FF8F00), Color(0x2E4A2500))
        )
        WARM_SUNSET -> Brush.linearGradient(
            listOf(Color(0x38FF6D00), Color(0x22FFAB40))
        )
        COOL_OCEAN -> Brush.linearGradient(
            listOf(Color(0x3600B0FF), Color(0x24004D40))
        )
        VINTAGE -> Brush.verticalGradient(
            listOf(Color(0x3D795548), Color(0x2ED7CCC8), Color(0x3D4E342E))
        )
        MONO -> Brush.verticalGradient(
            listOf(Color(0x52121212), Color(0x40212121), Color(0x52000000))
        )
        VIVID -> Brush.linearGradient(
            listOf(Color(0x2CE91E63), Color(0x24FF9100))
        )
        DRAMATIC -> Brush.verticalGradient(
            listOf(Color(0x48000000), Color(0x18000000), Color(0x5A000000))
        )
    }

    companion object {
        fun fromId(id: String?): MediaVisualFilter =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: ORIGINAL
    }
}

data class MediaCreativeOverlayConfig(
    val mediaFilterId: String = MediaVisualFilter.ORIGINAL.id,
    val overlayText: String = "",
    val overlayEmoji: String = "",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlayPosition: String = "CENTER",
    val audioTrackName: String = "",
    val audioArtistName: String = "",
    val audioPreviewUrl: String = "",
    val audioArtworkUrl: String = ""
)

private val EDITOR_EMOJI_PALETTE = listOf(
    "🙏", "🚩", "❤️", "🔥", "✨", "🎉", "👑", "🌺",
    "💪", "😍", "🙌", "📸", "🎵", "🕉️", "🌅", "👏"
)

private val EDITOR_TEXT_COLOR_SWATCHES = listOf(
    "#FFFFFF" to Color(0xFFFFFFFF),
    "#FFD700" to Color(0xFFFFD700),
    "#FF6D00" to Color(0xFFFF6D00),
    "#FF3D57" to Color(0xFFFF3D57),
    "#00E676" to Color(0xFF00E676),
    "#40C4FF" to Color(0xFF40C4FF),
    "#1A1A1A" to Color(0xFF1A1A1A)
)

fun parseOverlayColorHex(hex: String?): Color {
    val clean = hex?.trim().orEmpty()
    return EDITOR_TEXT_COLOR_SWATCHES.firstOrNull { it.first.equals(clean, ignoreCase = true) }?.second
        ?: runCatching {
            Color(android.graphics.Color.parseColor(clean))
        }.getOrDefault(Color.White)
}

/**
 * Reusable Instagram-style visual filter tint + Text sticker + Emoji sticker overlay layer.
 * Used identically across Editor Preview, Feed Post, Reels Player, Story Viewer, and Profile Details.
 */
@Composable
fun MediaCreativeOverlayLayer(
    mediaFilterId: String,
    overlayText: String,
    overlayEmoji: String,
    overlayTextColorHex: String = "#FFFFFF",
    overlayPosition: String = "CENTER",
    applyVideoTintOverlay: Boolean = false,
    modifier: Modifier = Modifier,
    topPaddingDp: Int = 14,
    bottomPaddingDp: Int = 14
) {
    val filter = remember(mediaFilterId) { MediaVisualFilter.fromId(mediaFilterId) }
    val cleanText = overlayText.trim()
    val cleanEmoji = overlayEmoji.trim()
    val textColor = remember(overlayTextColorHex) { parseOverlayColorHex(overlayTextColorHex) }
    val contentAlignment = when (overlayPosition.uppercase()) {
        "TOP" -> Alignment.TopCenter
        "BOTTOM" -> Alignment.BottomCenter
        else -> Alignment.Center
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Apply visual filter brush overlay for video players (and subtle atmospheric finish when requested)
        val tintBrush = if (applyVideoTintOverlay) filter.toVideoOverlayBrush() else null
        if (tintBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tintBrush)
            )
        }

        if (cleanEmoji.isNotBlank() || cleanText.isNotBlank()) {
            Column(
                modifier = Modifier
                    .align(contentAlignment)
                    .padding(
                        start = 18.dp,
                        end = 18.dp,
                        top = topPaddingDp.dp,
                        bottom = bottomPaddingDp.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cleanEmoji.isNotBlank()) {
                    Text(
                        text = cleanEmoji,
                        fontSize = 32.sp,
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.55f),
                                offset = Offset(0f, 3f),
                                blurRadius = 8f
                            )
                        )
                    )
                }

                if (cleanText.isNotBlank()) {
                    val isDarkText = overlayTextColorHex.equals("#1A1A1A", ignoreCase = true)
                    Surface(
                        color = if (isDarkText) {
                            Color.White.copy(alpha = 0.88f)
                        } else {
                            Color.Black.copy(alpha = 0.56f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = textColor.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = cleanText,
                            color = textColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                shadow = if (isDarkText) null else Shadow(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Instagram-style Interactive Media Studio Editor for Post, Reel, and Story creation:
 * - Live preview of picked Photo / Video / Maa Jasma / Theme background
 * - Live Visual Filter strip (Original, Royal Gold, Warm, Cool, Vintage, B&W, Vivid, Dramatic)
 * - Emoji sticker bar (tap to add/combine emojis on media)
 * - On-Media Text sticker input with 7 color swatches & Top/Center/Bottom placement
 */
@Composable
fun InstagramStyleMediaEditorSection(
    mediaUri: String?,
    useMaaJasmaPhoto: Boolean,
    previewAspectRatio: Float,
    config: MediaCreativeOverlayConfig,
    onConfigChange: (MediaCreativeOverlayConfig) -> Unit,
    onPickMediaClick: () -> Unit,
    onRemoveMediaClick: (() -> Unit)? = null,
    enableMusicPicker: Boolean = false,
    testTagPrefix: String = "media_editor"
) {
    var activeToolTab by remember { mutableIntStateOf(0) } // 0 = Filters, 1 = Emoji, 2 = Text
    var showMusicPickerDialog by remember { mutableStateOf(false) }
    var isPreviewMusicMuted by remember { mutableStateOf(false) }
    var isVideoPreviewPlaying by remember { mutableStateOf(true) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val hasMedia = !mediaUri.isNullOrBlank()
    val isPickedVideo = remember(mediaUri, context) { isVideoMediaUrl(mediaUri, null, context) }
    val hasAttachedMusic = enableMusicPicker && config.audioPreviewUrl.isNotBlank()
    val activeFilter = remember(config.mediaFilterId) { MediaVisualFilter.fromId(config.mediaFilterId) }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            com.example.SamajApplication.releaseMemoryCaches(context, clearAds = false)
        }
    }

    // Stream selected music track directly in preview (paused automatically while Music Picker dialog is open)
    if (hasAttachedMusic) {
        BackgroundMusicStreamPlayer(
            audioUrl = config.audioPreviewUrl,
            isPlaying = !showMusicPickerDialog && (!isPickedVideo || isVideoPreviewPlaying),
            isMuted = isPreviewMusicMuted,
            loop = true
        )
    }

    var detectedMediaAspectRatio by remember(mediaUri) { mutableFloatStateOf(previewAspectRatio) }
    LaunchedEffect(mediaUri, isPickedVideo) {
        val raw = mediaUri?.trim().orEmpty()
        if (raw.isBlank()) {
            detectedMediaAspectRatio = previewAspectRatio
            return@LaunchedEffect
        }
        val ratio = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val uri = android.net.Uri.parse(raw)
                if (isPickedVideo) {
                    val retriever = android.media.MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, uri)
                        val w = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toFloatOrNull() ?: 0f
                        val h = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toFloatOrNull() ?: 0f
                        val rot = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                        if (w > 0f && h > 0f) {
                            if (rot == 90 || rot == 270) h / w else w / h
                        } else null
                    } finally {
                        runCatching { retriever.release() }
                    }
                } else {
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        android.graphics.BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    var w = bounds.outWidth.toFloat()
                    var h = bounds.outHeight.toFloat()
                    if (w > 0f && h > 0f) {
                        val orientation = runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                android.media.ExifInterface(stream).getAttributeInt(
                                    android.media.ExifInterface.TAG_ORIENTATION,
                                    android.media.ExifInterface.ORIENTATION_NORMAL
                                )
                            }
                        }.getOrNull()
                        if (orientation == android.media.ExifInterface.ORIENTATION_ROTATE_90 ||
                            orientation == android.media.ExifInterface.ORIENTATION_ROTATE_270 ||
                            orientation == android.media.ExifInterface.ORIENTATION_TRANSPOSE ||
                            orientation == android.media.ExifInterface.ORIENTATION_TRANSVERSE
                        ) {
                            val tmp = w
                            w = h
                            h = tmp
                        }
                        w / h
                    } else null
                }
            }.getOrNull()
        }
        if (ratio != null && ratio.isFinite() && ratio > 0f) {
            detectedMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
        }
    }

    val effectivePreviewAspectRatio = if (hasMedia) detectedMediaAspectRatio else previewAspectRatio

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. LIVE STUDIO PREVIEW STAGE (Preserves original media aspect ratio without cropping)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 460.dp)
                .aspectRatio(effectivePreviewAspectRatio)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .border(1.2.dp, HeritageGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .testTag("${testTagPrefix}_preview_stage")
        ) {
            if (!mediaUri.isNullOrBlank()) {
                if (isPickedVideo) {
                    androidx.compose.runtime.key(mediaUri) {
                        InAppVideoPlayerBox(
                            videoUrl = mediaUri,
                            autoPlay = !showMusicPickerDialog,
                            loop = true,
                            showControls = true,
                            muteButtonAtTopStart = true,
                            forceMuteOriginalAudio = hasAttachedMusic,
                            resizeModeFit = true,
                            onPlayStateChanged = { isVideoPreviewPlaying = it },
                            onVideoAspectRatioChanged = { ratio ->
                                if (ratio.isFinite() && ratio > 0f) {
                                    detectedMediaAspectRatio = ratio.coerceIn(0.5625f, 1.91f)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    val previewRequest = remember(mediaUri) {
                        buildBoundedImageRequest(context, mediaUri, maxWidthPx = 960, maxHeightPx = 960)
                    }
                    AsyncImage(
                        model = previewRequest,
                        contentDescription = "मीडिया प्रीव्यू",
                        contentScale = ContentScale.Fit,
                        colorFilter = activeFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else if (useMaaJasmaPhoto) {
                Image(
                    painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                    contentDescription = "माता जसमा दर्शन प्रीव्यू",
                    contentScale = ContentScale.Fit,
                    colorFilter = activeFilter.toColorFilter(),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF2D0A10), DeepMaroon, DeepSaffron.copy(alpha = 0.72f))
                            )
                        )
                        .clickable { onPickMediaClick() },
                    contentAlignment = Alignment.Center
                ) {
                    if (config.overlayText.isBlank() && config.overlayEmoji.isBlank()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = CircleShape,
                                modifier = Modifier.size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "फोटो या वीडियो चुनें",
                                        tint = BrightGold,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                text = "फोटो / वीडियो चुनें",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Live filter tint (for video / gradient bg) + live emoji & text sticker overlay
            MediaCreativeOverlayLayer(
                mediaFilterId = config.mediaFilterId,
                overlayText = config.overlayText,
                overlayEmoji = config.overlayEmoji,
                overlayTextColorHex = config.overlayTextColorHex,
                overlayPosition = config.overlayPosition,
                applyVideoTintOverlay = isPickedVideo || (!hasMedia && !useMaaJasmaPhoto),
                topPaddingDp = 48,
                bottomPaddingDp = 42
            )

            // Active Filter Name Pill (Top-Start, only when filter != ORIGINAL and not overlapping mute button)
            if (activeFilter != MediaVisualFilter.ORIGINAL && !isPickedVideo) {
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "✨ ${activeFilter.labelHindi}",
                        color = BrightGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Top-Right Media Picker / Remove Controls
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clickable { onPickMediaClick() }
                        .testTag("${testTagPrefix}_pick_media_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "मीडिया चुनें",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (hasMedia) "बदलें" else "गैलरी",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (hasMedia && onRemoveMediaClick != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = CircleShape,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(30.dp)
                            .clickable { onRemoveMediaClick() }
                            .testTag("${testTagPrefix}_remove_media_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "मीडिया हटाएं",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Floating Attached Music Pill at bottom of preview (for Reel & Story)
            if (hasAttachedMusic) {
                AttachedMusicBadgePill(
                    trackName = config.audioTrackName.ifBlank { "म्यूज़िक" },
                    artistName = config.audioArtistName,
                    artworkUrl = config.audioArtworkUrl,
                    isMuted = isPreviewMusicMuted,
                    onToggleMute = { isPreviewMusicMuted = !isPreviewMusicMuted },
                    onClick = { showMusicPickerDialog = true },
                    onRemove = {
                        onConfigChange(
                            config.copy(
                                audioTrackName = "",
                                audioArtistName = "",
                                audioPreviewUrl = "",
                                audioArtworkUrl = ""
                            )
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${testTagPrefix}_attached_music_pill")
                )
            }
        }

        // 2. INSTAGRAM-STYLE STUDIO TOOL BAR (फ़िल्टर | इमोजी | टेक्स्ट | म्यूज़िक)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1F0C10))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val toolTabs = listOf(
                Triple(0, "फ़िल्टर", Icons.Default.AutoAwesome),
                Triple(1, "इमोजी", Icons.Default.EmojiEmotions),
                Triple(2, "टेक्स्ट", Icons.Default.TextFields)
            )
            toolTabs.forEach { (idx, label, icon) ->
                val isSelected = activeToolTab == idx
                val hasActiveBadge = when (idx) {
                    0 -> config.mediaFilterId != MediaVisualFilter.ORIGINAL.id
                    1 -> config.overlayEmoji.isNotBlank()
                    else -> config.overlayText.isNotBlank()
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) SaffronPrimary else Color.Transparent)
                        .clickable { activeToolTab = idx }
                        .padding(vertical = 9.dp)
                        .testTag("${testTagPrefix}_tool_tab_$idx"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.White else BrightGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasActiveBadge && !isSelected) "$label •" else label,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            if (enableMusicPicker) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (hasAttachedMusic) Color(0xFF2E7D32) else Color(0xFF33151B))
                        .clickable { showMusicPickerDialog = true }
                        .padding(vertical = 9.dp)
                        .testTag("${testTagPrefix}_music_picker_btn"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "म्यूज़िक जोड़ें",
                        tint = if (hasAttachedMusic) Color.White else BrightGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasAttachedMusic) "गाना ✓" else "म्यूज़िक",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        if (enableMusicPicker && showMusicPickerDialog) {
            InstagramMusicPickerDialog(
                selectedPreviewUrl = config.audioPreviewUrl,
                selectedTrackName = config.audioTrackName,
                onSelectTrack = { track ->
                    isPreviewMusicMuted = false
                    onConfigChange(
                        config.copy(
                            audioTrackName = track.title,
                            audioArtistName = track.artist,
                            audioPreviewUrl = track.previewUrl,
                            audioArtworkUrl = track.artworkUrl
                        )
                    )
                },
                onClearMusic = {
                    onConfigChange(
                        config.copy(
                            audioTrackName = "",
                            audioArtistName = "",
                            audioPreviewUrl = "",
                            audioArtworkUrl = ""
                        )
                    )
                },
                onDismiss = { showMusicPickerDialog = false }
            )
        }

        // 3. TOOL PANEL CONTENT
        AnimatedContent(
            targetState = activeToolTab,
            label = "media_editor_tool_panel"
        ) { tab ->
            when (tab) {
                0 -> {
                    // FILTER STRIP WITH LIVE THUMBNAIL PREVIEWS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MediaVisualFilter.entries.forEach { filter ->
                            val isSelected = activeFilter == filter
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(66.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onConfigChange(config.copy(mediaFilterId = filter.id))
                                    }
                                    .testTag("${testTagPrefix}_filter_${filter.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) SaffronPrimary else HeritageGold.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .background(Brush.linearGradient(filter.swatchColors)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!mediaUri.isNullOrBlank() && isPickedVideo) {
                                        VideoFrameThumbnailImage(
                                            videoUrl = mediaUri,
                                            contentDescription = filter.labelHindi,
                                            contentScale = ContentScale.Crop,
                                            colorFilter = filter.toColorFilter(),
                                            maxSizePx = 160,
                                            showPlayIconOverlay = false,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (!mediaUri.isNullOrBlank()) {
                                        val context = androidx.compose.ui.platform.LocalContext.current
                                        val thumbRequest = remember(mediaUri) {
                                            buildBoundedImageRequest(context, mediaUri, maxWidthPx = 160, maxHeightPx = 160)
                                        }
                                        AsyncImage(
                                            model = thumbRequest,
                                            contentDescription = filter.labelHindi,
                                            contentScale = ContentScale.Crop,
                                            colorFilter = filter.toColorFilter(),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (useMaaJasmaPhoto) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_maa_jasma_shrine),
                                            contentDescription = filter.labelHindi,
                                            contentScale = ContentScale.Crop,
                                            colorFilter = filter.toColorFilter(),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(SaffronPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = filter.labelHindi,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSelected) SaffronPrimary else RoyalMaroon,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // EMOJI STICKER BAR
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EDITOR_EMOJI_PALETTE.forEach { emoji ->
                                val isIncluded = config.overlayEmoji.contains(emoji)
                                Surface(
                                    color = if (isIncluded) SoftGoldCream else CardPureWhite,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = if (isIncluded) 1.8.dp else 1.dp,
                                        color = if (isIncluded) SaffronPrimary else HeritageGold.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clickable {
                                            val updated = if (isIncluded) {
                                                config.overlayEmoji.replace(emoji, "").trim()
                                            } else {
                                                val current = config.overlayEmoji.trim()
                                                if (current.length < 16) "$current$emoji" else current
                                            }
                                            onConfigChange(config.copy(overlayEmoji = updated))
                                        }
                                        .testTag("${testTagPrefix}_emoji_$emoji")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = emoji, fontSize = 22.sp)
                                    }
                                }
                            }
                        }

                        if (config.overlayEmoji.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "चुने गए इमोजी: ${config.overlayEmoji}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RoyalMaroon
                                )
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable {
                                        onConfigChange(config.copy(overlayEmoji = ""))
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "हटाएं",
                                            tint = Color(0xFFC62828),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "साफ़ करें",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC62828)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // ON-MEDIA TEXT STICKER + COLOR SWATCHES + POSITION SELECTOR
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = config.overlayText,
                            onValueChange = { text ->
                                if (text.length <= 120) {
                                    onConfigChange(config.copy(overlayText = text))
                                }
                            },
                            placeholder = { Text("फोटो / वीडियो पर टेक्स्ट लिखें...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("${testTagPrefix}_overlay_text_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = false,
                            maxLines = 2,
                            trailingIcon = {
                                if (config.overlayText.isNotBlank()) {
                                    IconButton(onClick = { onConfigChange(config.copy(overlayText = "")) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMutedBrown)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = HeritageGold.copy(alpha = 0.55f),
                                focusedContainerColor = CardPureWhite,
                                unfocusedContainerColor = CardPureWhite
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Color Swatches
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                EDITOR_TEXT_COLOR_SWATCHES.forEach { (hex, color) ->
                                    val isSelected = config.overlayTextColorHex.equals(hex, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.2.dp,
                                                color = if (isSelected) SaffronPrimary else Color.Gray.copy(alpha = 0.5f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onConfigChange(config.copy(overlayTextColorHex = hex))
                                            }
                                            .testTag("${testTagPrefix}_text_color_$hex")
                                    )
                                }
                            }

                            // Placement Toggle (Top / Center / Bottom)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                val positions = listOf(
                                    "TOP" to "ऊपर",
                                    "CENTER" to "बीच",
                                    "BOTTOM" to "नीचे"
                                )
                                positions.forEach { (posKey, posLabel) ->
                                    val isSelected = config.overlayPosition.equals(posKey, ignoreCase = true)
                                    Surface(
                                        color = if (isSelected) SaffronPrimary else CardPureWhite,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isSelected) SaffronPrimary else HeritageGold.copy(alpha = 0.5f)),
                                        modifier = Modifier.clickable {
                                            onConfigChange(config.copy(overlayPosition = posKey))
                                        }
                                    ) {
                                        Text(
                                            text = posLabel,
                                            color = if (isSelected) Color.White else RoyalMaroon,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
}
