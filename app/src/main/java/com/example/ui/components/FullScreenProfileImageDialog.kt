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

/**
 * Safely opens the full-screen profile image viewer when [imageUrl] is a valid renderable URL or Base64 image.
 */
fun openProfileImageViewer(
    context: Context,
    imageUrl: String?,
    userName: String? = null,
    onOpen: (ProfileImageViewerPayload) -> Unit
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    if (cleanUrl.isNotBlank() && (isRenderableMediaUrl(cleanUrl) || isLikelyBase64Image(cleanUrl))) {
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

private fun isLikelyBase64Image(raw: String): Boolean {
    if (raw.startsWith("data:image", ignoreCase = true) && raw.contains("base64,", ignoreCase = true)) {
        return true
    }
    return raw.length > 100 && !raw.contains("://")
}

private fun resolveProfileImageData(raw: String): Any {
    val trimmed = raw.trim()
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("content://", ignoreCase = true) ||
        trimmed.startsWith("file://", ignoreCase = true) ||
        trimmed.startsWith("android.resource://", ignoreCase = true)
    ) {
        return trimmed
    }

    val base64Part = when {
        trimmed.startsWith("data:image", ignoreCase = true) && trimmed.contains("base64,", ignoreCase = true) ->
            trimmed.substringAfter("base64,")
        trimmed.length > 100 && !trimmed.contains("://") ->
            trimmed
        else -> null
    }

    if (base64Part != null) {
        val cleaned = base64Part.replace("\\s".toRegex(), "")
        val decoded = runCatching { Base64.decode(cleaned, Base64.DEFAULT) }.getOrNull()
        if (decoded != null && decoded.isNotEmpty()) {
            return decoded
        }
    }

    return trimmed
}

@Composable
fun FullScreenProfileImageDialog(
    imageUrl: String?,
    userName: String? = null,
    onDismiss: () -> Unit
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    if (cleanUrl.isBlank() || (!isRenderableMediaUrl(cleanUrl) && !isLikelyBase64Image(cleanUrl))) {
        onDismiss()
        return
    }

    val context = LocalContext.current
    var scale by remember(cleanUrl) { mutableFloatStateOf(1f) }
    var offset by remember(cleanUrl) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var isLoading by remember(cleanUrl) { mutableStateOf(true) }
    var isError by remember(cleanUrl) { mutableStateOf(false) }

    val imageData = remember(cleanUrl) { resolveProfileImageData(cleanUrl) }
    val imageRequest = remember(imageData, context) {
        ImageRequest.Builder(context)
            .data(imageData)
            .crossfade(true)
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
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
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
                    .statusBars
