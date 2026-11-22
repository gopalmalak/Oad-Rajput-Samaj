package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
