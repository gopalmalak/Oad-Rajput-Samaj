package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMediaType
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.TextDarkBrown

/**
 * Shared media/text safety guards:
 * 1. Prevents Base64 strings, data:image/... URIs, or raw encoded blobs from EVER being saved
 *    into or rendered inside human-readable text fields (posts, captions, chats, profile pills).
 * 2. Recovers embedded data:image/... URIs from legacy documents so they render as real images.
 * 3. Provides ExpandableSamajText for clean, compact previews with "और पढ़ें / कम दिखाएं" toggle.
 */
object MediaTextSanitizer {

    private val dataUriRegex = Regex(
        pattern = """data:(?:image|video|audio|application)/[a-zA-Z0-9.+-]+(?:;[a-zA-Z0-9=._+-]+)*;base64,[A-Za-z0-9+/=\r\n\s]+""",
        option = RegexOption.IGNORE_CASE
    )

    private val imageDataUriExtractRegex = Regex(
        pattern = """data:image/[a-zA-Z0-9.+-]+(?:;[a-zA-Z0-9=._+-]+)*;base64,[A-Za-z0-9+/=]+""",
        option = RegexOption.IGNORE_CASE
    )

    // Matches raw unbroken Base64 payload blobs (>= 100 contiguous base64 chars) while leaving normal URLs alone
    private val rawBase64BlobRegex = Regex(
        pattern = """(?<!https?://)(?<!\S)[A-Za-z0-9+/]{100,}={0,2}(?!\S)"""
    )

    private val multiBlankLinesRegex = Regex("""\n{3,}""")

    fun isDataUri(value: String?): Boolean {
        val trimmed = value?.trim().orEmpty()
        return trimmed.startsWith("data:image/", ignoreCase = true) ||
            trimmed.startsWith("data:video/", ignoreCase = true) ||
            trimmed.startsWith("data:audio/", ignoreCase = true) ||
            trimmed.startsWith("data:application/", ignoreCase = true)
    }

    fun containsRawBase64OrDataUri(raw: String?): Boolean {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return false
        if (text.contains("data:image/", ignoreCase = true) ||
            text.contains("data:video/", ignoreCase = true) ||
            text.contains(";base64,", ignoreCase = true)
        ) {
            return true
        }
        return rawBase64BlobRegex.containsMatchIn(text)
    }

    /**
     * If a legacy Firestore record accidentally stored a `data:image/...;base64,...` string inside
     * a text/caption field while `mediaUrl` is empty, extract it so Coil can render it as an image.
     */
    fun extractEmbeddedImageDataUri(raw: String?): String? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty() || !text.contains("data:image/", ignoreCase = true)) return null
        val match = imageDataUriExtractRegex.find(text) ?: return null
        return match.value.replace(Regex("""\s+"""), "")
    }

    /**
     * Strips any Base64 data URIs or raw encoded Base64 strings from human text.
     * Returns clean human-readable text (or "" if the input contained only encoded media).
     */
    fun sanitizeHumanText(raw: String?): String {
        val input = raw?.trim().orEmpty()
        if (input.isEmpty()) return ""
        if (!containsRawBase64OrDataUri(input)) {
            return input
        }
        val withoutDataUris = dataUriRegex.replace(input, " ")
        val withoutRawBlobs = rawBase64BlobRegex.replace(withoutDataUris, " ")
        return withoutRawBlobs
            .replace(multiBlankLinesRegex, "\n\n")
            .trim()
    }

    /**
     * Produces a safe, concise chat inbox preview that never leaks Base64 / raw image URIs.
     */
    fun safeChatPreviewBody(rawText: String?, mediaType: ChatMediaType = ChatMediaType.TEXT): String {
        val hadEmbeddedImage = extractEmbeddedImageDataUri(rawText) != null
        val clean = sanitizeHumanText(rawText)
        return when {
            mediaType == ChatMediaType.IMAGE || hadEmbeddedImage ->
                if (clean.isNotBlank()) "📷 $clean" else "📷 फ़ोटो भेजी गई"
            mediaType == ChatMediaType.VIDEO ->
                if (clean.isNotBlank()) "🎬 $clean" else "🎬 वीडियो भेजा गया"
            clean.isNotBlank() -> clean
            else -> "जय माता जसमा जी की!"
        }
    }

    /**
     * Returns a clean human-readable status label for Profile Photo attachment pills.
     * Never exposes raw Base64 strings, data URIs, content:// URIs, or long storage URLs.
     */
    fun safeProfilePhotoStatusText(photoStatusLabel: String?): String {
        val raw = photoStatusLabel?.trim().orEmpty()
        if (raw.isEmpty()) return ""
        if (isRenderableMediaUrl(raw) || isDataUri(raw) || containsRawBase64OrDataUri(raw)) {
            return "प्रोफ़ाइल फोटो संलग्न है (अपलोड पूर्ण)"
        }
        val clean = sanitizeHumanText(raw)
        return if (clean.isNotBlank()) {
            "फोटो संलग्न है: ${clean.take(48)}"
        } else {
            "प्रोफ़ाइल फोटो संलग्न है"
        }
    }
}

/**
 * Compact expandable text component for Feed Posts, Subtitles, Comments, Reels, and Chat Messages.
 * - Automatically strips any raw Base64 / data:image/... strings so encoded data NEVER renders as text.
 * - Keeps feed/chat items compact by default with a clean "और पढ़ें (See more)" / "कम दिखाएं (See less)" toggle.
 */
@Composable
fun ExpandableSamajText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextDarkBrown,
    fontSize: TextUnit = 13.5.sp,
    lineHeight: TextUnit = 19.5.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    collapsedMaxLines: Int = 3,
    expandLabelColor: Color = DeepSaffron,
    expandLabel: String = "और पढ़ें (See more)",
    collapseLabel: String = "कम दिखाएं (See less)",
    testTag: String? = null
) {
    val cleanText = remember(text) { MediaTextSanitizer.sanitizeHumanText(text) }
    if (cleanText.isBlank()) return

    var isExpanded by remember(cleanText) { mutableStateOf(false) }
    var isTextOverflowing by remember(cleanText) { mutableStateOf(false) }
    val estimatedOverflow = remember(cleanText, collapsedMaxLines) {
        cleanText.lines().size > collapsedMaxLines || cleanText.length > collapsedMaxLines * 72
    }
    val showToggle = isExpanded || isTextOverflowing || estimatedOverflow

    Column(modifier = modifier) {
        Text(
            text = cleanText,
            color = color,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontWeight = fontWeight,
            maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layoutResult ->
                if (!isExpanded && layoutResult.hasVisualOverflow) {
                    isTextOverflowing = true
                }
            }
        )
        if (showToggle) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (isExpanded) collapseLabel else expandLabel,
                color = expandLabelColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp)
            )
        }
    }
}
