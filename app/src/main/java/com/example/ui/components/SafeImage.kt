package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.example.R

/**
 * Universal robust SafeImage component.
 * Prevents IllegalArgumentException and crashes on invalid URLs, empty strings,
 * or non-vector drawables, falling back gracefully to initials or app logo drawable.
 */
@Composable
fun SafeImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackResId: Int = R.drawable.ic_oad_rajput_logo,
    initials: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    shape: androidx.compose.ui.graphics.Shape? = null
) {
    val cleanModel = remember(model) {
        when (model) {
            is String -> model.trim().takeIf { it.isNotBlank() }
            else -> model
        }
    }

    var hasError by remember(cleanModel) { mutableStateOf(false) }
    val showAsync = cleanModel != null && !hasError

    val effectiveModifier = if (shape != null) {
        modifier.clip(shape)
    } else {
        modifier
    }

    Box(
        modifier = effectiveModifier,
        contentAlignment = Alignment.Center
    ) {
        if (showAsync) {
            AsyncImage(
                model = cleanModel,
                contentDescription = contentDescription,
                contentScale = contentScale,
                onError = { hasError = true },
                modifier = Modifier.fillMaxSize()
            )
            if (hasError) {
                SafeImageFallbackContent(
                    fallbackResId = fallbackResId,
                    initials = initials,
                    contentDescription = contentDescription
                )
            }
        } else {
            SafeImageFallbackContent(
                fallbackResId = fallbackResId,
                initials = initials,
                contentDescription = contentDescription
            )
        }
    }
}

@Composable
private fun SafeImageFallbackContent(
    @DrawableRes fallbackResId: Int,
    initials: String?,
    contentDescription: String?
) {
    val cleanInitials = remember(initials) { initials?.trim()?.takeIf { it.isNotBlank() } }
    if (cleanInitials != null) {
        val firstChar = cleanInitials.take(1).uppercase()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF8E24AA), Color(0xFFD4AF37), Color(0xFFB71C1C))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = firstChar,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    } else {
        SafeDrawableImage(
            resId = fallbackResId,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
