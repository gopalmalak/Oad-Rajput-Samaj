package com.example.ui.components

import android.content.Context
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.BrightGold
import kotlin.math.roundToInt

/**
 * Payload representing a member profile photo opened in [FullScreenProfileImageDialog].
 */
data class ProfileImageViewerPayload(
    val imageUrl: String,
    val userName: String = ""
)

private val RAW_BASE64_REGEX = Regex("^[A-Za-z0-9+/=\\r\\n\\s]+$")

private fun decodeBase64ImageBytes(input: String): ByteArray? {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return null

    if (trimmed.startsWith("data:image", ignoreCase = true)) {
        val commaIndex = trimmed.indexOf(',')
        if (commaIndex <= 0 || commaIndex >= trimmed.length - 1) return null
        val payload = trimmed.substring(commaIndex + 1).replace("\\s+".toRegex(), "")
        return runCatching {
            Base64.decode(payload, Base64.DEFAULT).takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("content://", ignoreCase = true) ||
        trimmed.startsWith("file://", ignoreCase = true) ||
        trimmed.startsWith("android.resource://", ignoreCase = true)
    ) {
        return null
    }

    val compact = trimmed.replace("\\s+".toRegex(), "")
    if (compact.length < 32 || !RAW_BASE64_REGEX.matches(compact)) return null
    val decoded = runCatching {
        Base64.decode(compact, Base64.DEFAULT)
    }.getOrNull()?.takeIf { it.isNotEmpty() } ?: return null

    return decoded.takeIf { hasKnownImageSignature(it) }
}

private fun hasKnownImageSignature(bytes: ByteArray): Boolean {
    if (bytes.size < 4) return false
    val b0 = bytes[0].toInt() and 0xFF
    val b1 = bytes[1].toInt() and 0xFF
    val b2 = bytes[2].toInt() and 0xFF
    val b3 = bytes[3].toInt() and 0xFF
    val isJpeg = b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF
    val isPng = b0 == 0x89 && b1 == 0x50 && b2 == 0x4E && b3 == 0x47
    val isGif = b0 == 0x47 && b1 == 0x49 && b2 == 0x46 && b3 == 0x38
    val isWebp = bytes.size >= 12 &&
        b0 == 0x52 && b1 == 0x49 && b2 == 0x46 && b3 == 0x46 &&
        (bytes[8].toInt() and 0xFF) == 0x57 &&
        (bytes[9].toInt() and 0xFF) == 0x45 &&
        (bytes[10].toInt() and 0xFF) == 0x42 &&
        (bytes[11].toInt() and 0xFF) == 0x50
    val isBmp = b0 == 0x42 && b1 == 0x4D
    val isHeicOrAvif = bytes.size >= 12 &&
        (bytes[4].toInt() and 0xFF) == 0x66 &&
        (bytes[5].toInt() and 0xFF) == 0x74 &&
        (bytes[6].toInt() and 0xFF) == 0x79 &&
        (bytes[7].toInt() and 0xFF) == 0x70
    return isJpeg || isPng || isGif || isWebp || isBmp || isHeicOrAvif
}

private fun isDisplayableProfileImage(value: String): Boolean {
    val clean = value.trim()
    if (clean.isBlank()) return false
    return isRenderableMediaUrl(clean) || decodeBase64ImageBytes(clean) != null
}

/**
 * Safely opens the full-screen profile image viewer when [imageUrl] is a valid renderable URL
 * or Base64 image string (`data:image...;base64,...` or raw Base64).
 * Otherwise shows a brief Hindi toast without opening an empty screen or crashing.
 */
fun openProfileImageViewer(
    context: Context,
    imageUrl: String?,
    userName: String? = null,
    onOpen: (ProfileImageViewerPayload) -> Unit
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    if (cleanUrl.isNotBlank() && isDisplayableProfileImage(cleanUrl)) {
        onOpen(
            ProfileImageViewerPayload(
                imageUrl = cleanUrl,
                userName = userName?.trim().orEmpty()
            )
        )
    } else {
        Toast.makeText(context, "प्रोफ़ाइल फ़ोटो उपलब्ध नहीं है", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Reusable full-screen zoomable profile image viewer dialog.
 * - Full-screen black backdrop (`Color.Black.copy(alpha = 0.95f)`).
 * - Loads normal URLs and Base64 images (`data:image...;base64,...` or raw Base64) via Coil
 *   (`AsyncImage` with `ContentScale.Fit`) with loading spinner & error fallback.
 * - Supports pinch-to-zoom (`1f..4f`), drag/pan while zoomed, and double-tap to zoom/reset.
 * - Top bar shows the user's name (when available) and a 48.dp Close (`X`) button; dismisses on Back press.
 */
@Composable
fun FullScreenProfileImageDialog(
    imageUrl: String?,
    userName: String? = null,
    onDismiss: () -> Unit
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    val decodedBase64Bytes = remember(cleanUrl) { decodeBase64ImageBytes(cleanUrl) }
    if (cleanUrl.isBlank() || (!isRenderableMediaUrl(cleanUrl) && decodedBase64Bytes == null)) {
        onDismiss()
        return
    }

    val context = LocalContext.current
    var scale by remember(cleanUrl) { mutableFloatStateOf(1f) }
    var offset by remember(cleanUrl) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var isLoading by remember(cleanUrl) { mutableStateOf(true) }
    var isError by remember(cleanUrl) { mutableStateOf(false) }

    val imageModel = decodedBase64Bytes ?: cleanUrl
    val imageRequest = remember(cleanUrl, decodedBase64Bytes, context) {
        ImageRequest.Builder(context)
            .data(imageModel)
            .crossfade(true)
            .apply {
                if (decodedBase64Bytes != null) {
                    val cacheKey = "profile_fullscreen_${cleanUrl.length}_${cleanUrl.hashCode()}"
                    memoryCacheKey(cacheKey)
                    diskCacheKey(cacheKey)
                }
            }
            .build()
    }

    fun clampOffset(candidate: Offset, targetScale: Float): Offset {
        if (targetScale <= 1.01f || containerSize.width <= 0 || containerSize.height <= 0) {
            return Offset.Zero
        }
        val maxX = ((targetScale - 1f) * containerSize.width) / 2f
        val maxY = ((targetScale - 1f) * containerSize.height) / 2f
        return Offset(
            x = candidate.x.coerceIn(-maxX, maxX),
            y = candidate.y.coerceIn(-maxY, maxY)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .onSizeChanged { containerSize = it }
                .testTag("fullscreen_profile_image_dialog")
        ) {
            // Zoomable & pannable image canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(cleanUrl) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                    offset = Offset.Zero
                                }
                            }
                        )
                    }
                    .pointerInput(cleanUrl) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            val updatedOffset = if (newScale > 1.01f) {
                                clampOffset(offset + pan, newScale)
                            } else {
                                Offset.Zero
                            }
                            scale = newScale
                            offset = updatedOffset
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = if (!userName.isNullOrBlank()) "$userName की प्रोफ़ाइल फ़ोटो" else "प्रोफ़ाइल फ़ोटो",
                    contentScale = ContentScale.Fit,
                    onLoading = {
                        isLoading = true
                        isError = false
                    },
                    onSuccess = {
                        isLoading = false
                        isError = false
                    },
                    onError = {
                        isLoading = false
                        isError = true
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                        .testTag("fullscreen_profile_image_view")
                )

                if (isLoading && !isError) {
                    CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 3.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("fullscreen_profile_image_loading")
                    )
                }

                if (isError) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(24.dp)
                            .testTag("fullscreen_profile_image_error")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "प्रोफ़ाइल फ़ोटो उपलब्ध नहीं है",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "फ़ोटो लोड नहीं हो सकी",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Top bar with subtle gradient scrim, user name, zoom badge & Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.78f),
                                Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (!userName.isNullOrBlank()) {
                        Text(
                            text = userName.trim(),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("fullscreen_profile_image_username")
                        )
                    }
                    if (scale > 1.05f) {
                        Text(
                            text = "${(scale * 100f).roundToInt()}% ज़ूम",
                            color = BrightGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .testTag("fullscreen_profile_image_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "फ़ोटो बंद करें",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Subtle bottom gesture hint while unzoomed
            if (!isError && scale <= 1.05f) {
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp)
                        .clickable {
                            scale = 2.5f
                            offset = Offset.Zero
                        }
                ) {
                    Text(
                        text = "ज़ूम करने के लिए डबल-टैप या पिंच करें",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
