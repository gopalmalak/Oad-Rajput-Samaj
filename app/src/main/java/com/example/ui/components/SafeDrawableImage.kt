package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import com.example.R
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

sealed interface SafePainterSource {
    data class ResourceId(val resId: Int) : SafePainterSource
    data class BitmapDrawableFallback(val imageBitmap: ImageBitmap) : SafePainterSource
    data object IconFallback : SafePainterSource
}

/**
 * Validates that a resource ID is safe for Jetpack Compose `painterResource(...)`
 * (PNG/JPG/WEBP or `<vector>` XML) and rasterizes non-vector XML drawables such as
 * `<adaptive-icon>`, `<layer-list>`, or `<shape>` instead of throwing
 * `IllegalArgumentException: Only VectorDrawables and rasterized asset types are supported`.
 */
fun resolveSafePainterSource(
    context: Context,
    @DrawableRes resId: Int?,
    @DrawableRes fallbackResId: Int? = R.drawable.ic_oad_rajput_logo
): SafePainterSource {
    val candidateIds = listOfNotNull(
        resId?.takeIf { it > 0 },
        fallbackResId?.takeIf { it > 0 }
    ).distinct()

    for (candidateId in candidateIds) {
        val resolved = tryResolveSingleResource(context, candidateId)
        if (resolved != null) return resolved
    }
    return SafePainterSource.IconFallback
}

private fun tryResolveSingleResource(context: Context, resId: Int): SafePainterSource? {
    val resources = context.resources
    val typedValue = TypedValue()
    val hasValue = runCatching {
        resources.getValue(resId, typedValue, true)
        true
    }.getOrDefault(false)
    if (!hasValue) return null

    val assetPath = typedValue.string?.toString().orEmpty().lowercase(Locale.US)
    val isRasterAsset = assetPath.endsWith(".png") ||
        assetPath.endsWith(".jpg") ||
        assetPath.endsWith(".jpeg") ||
        assetPath.endsWith(".webp")
    if (isRasterAsset) {
        return SafePainterSource.ResourceId(resId)
    }

    if (assetPath.endsWith(".xml")) {
        val rootTag = runCatching {
            val parser = resources.getXml(resId)
            try {
                var tag: String? = null
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG) {
                        tag = parser.name
                        break
                    }
                    event = parser.next()
                }
                tag
            } finally {
                parser.close()
            }
        }.getOrNull()

        if (rootTag.equals("vector", ignoreCase = true)) {
            return SafePainterSource.ResourceId(resId)
        }
    }

    // Fallback for <adaptive-icon>, <layer-list>, <shape>, or opaque drawable references:
    // render safely into a Bitmap so Compose never hits painterResource's asset-type crash.
    return runCatching {
        val drawable = ContextCompat.getDrawable(context, resId) ?: return@runCatching null
        val width = drawable.intrinsicWidth.takeIf { it in 1..1024 } ?: 192
        val height = drawable.intrinsicHeight.takeIf { it in 1..1024 } ?: 192
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        SafePainterSource.BitmapDrawableFallback(bitmap.asImageBitmap())
    }.getOrNull()
}

@Composable
fun rememberSafeDrawablePainter(
    @DrawableRes resId: Int?,
    @DrawableRes fallbackResId: Int? = R.drawable.ic_oad_rajput_logo
): Painter? {
    val context = LocalContext.current
    val source = remember(context, resId, fallbackResId) {
        resolveSafePainterSource(context = context, resId = resId, fallbackResId = fallbackResId)
    }
    return when (source) {
        is SafePainterSource.ResourceId -> painterResource(id = source.resId)
        is SafePainterSource.BitmapDrawableFallback -> remember(source) { BitmapPainter(source.imageBitmap) }
        SafePainterSource.IconFallback -> null
    }
}

@Composable
fun SafeDrawableImage(
    @DrawableRes resId: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackResId: Int? = R.drawable.ic_oad_rajput_logo,
    fallbackIcon: ImageVector = Icons.Default.BrokenImage,
    fallbackIconTint: Color = LocalContentColor.current,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = DefaultAlpha,
    colorFilter: ColorFilter? = null
) {
    val painter = rememberSafeDrawablePainter(resId = resId, fallbackResId = fallbackResId)
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = modifier,
            alignment = alignment,
            contentScale = contentScale,
            alpha = alpha,
            colorFilter = colorFilter
        )
    } else {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = contentDescription,
            tint = fallbackIconTint,
            modifier = modifier
        )
    }
}
