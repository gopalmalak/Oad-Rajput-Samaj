package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WebSocketConnectionStatus
import com.example.data.WebSocketUiSnapshot
import com.example.model.AppLanguage
import com.example.model.LocalizedUiStrings
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown

/**
 * Compact Language Switcher pill placed cleanly at the top of Home/Dashboard and TopAppBar.
 * Lets users switch state/region language in 1 tap with immediate live UI update.
 */
@Composable
fun QuickLanguageSelectorPill(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDarkSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (onDarkSurface) Color.White.copy(alpha = 0.16f) else SoftGoldCream,
            border = BorderStroke(1.dp, if (onDarkSurface) BrightGold.copy(alpha = 0.75f) else HeritageGold),
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable { expanded = true }
                .testTag("quick_language_selector_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Change Language",
                    tint = if (onDarkSurface) BrightGold else DeepSaffron,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = selectedLanguage.shortCode,
                    color = if (onDarkSurface) Color.White else RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (onDarkSurface) BrightGold else RoyalMaroon,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardPureWhite)
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == selectedLanguage
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lang.nativeName} (${lang.englishName})",
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) RoyalMaroon else TextDarkBrown,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = lang.regionTag,
                                    color = TextMutedBrown,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = PrivacyGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectLanguage(lang)
                    }
                )
            }
        }
    }
}

/**
 * Compact Real-Time WebSocket + Firestore Live Sync Status Badge.
 */
@Composable
fun RealtimeLiveStatusPill(
    wsSnapshot: WebSocketUiSnapshot,
    strings: LocalizedUiStrings,
    onClickSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLive = wsSnapshot.isLiveChannelReady || wsSnapshot.status == WebSocketConnectionStatus.CONNECTED
    val dotColor = when {
        wsSnapshot.isWebSocketTransportActive -> Color(0xFF00C853)
        isLive -> Color(0xFF2E7D32)
        wsSnapshot.status == WebSocketConnectionStatus.CONNECTING ||
            wsSnapshot.status == WebSocketConnectionStatus.RECONNECTING -> Color(0xFFF57C00)
        else -> Color(0xFFC62828)
    }
    val label = when {
        wsSnapshot.isWebSocketTransportActive -> strings.liveSyncConnected
        isLive -> strings.liveSyncConnected
        wsSnapshot.status == WebSocketConnectionStatus.CONNECTING -> strings.liveSyncConnecting
        wsSnapshot.status == WebSocketConnectionStatus.RECONNECTING -> strings.liveSyncReconnecting
        else -> wsSnapshot.status.hindiLabel
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PrivacyGreenTint,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.55f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClickSync)
            .testTag("realtime_websocket_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                color = PrivacyGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = strings.refreshNow,
                tint = PrivacyGreen,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

/**
 * All India Male / Female Count ONLY Card.
 *
 * Strictly displays ONLY live aggregate numbers from Firestore (Total Members, Total Male, Total Female).
 * NEVER displays any individual names, phone numbers, addresses, or private bio-data.
 */
@Composable
fun AllIndiaGenderCountOnlyCard(
    totalMembers: Int,
    maleCount: Int,
    femaleCount: Int,
    strings: LocalizedUiStrings,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("all_india_gender_count_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Royal Header Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = strings.allIndiaOverviewTitle,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.allIndiaOverviewSubtitle,
                                color = SoftGoldCream,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "LIVE",
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Three Live Count Boxes: Total | Male | Female
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                _CountStatTile(
                    icon = Icons.Default.Groups,
                    count = totalMembers,
                    label = strings.totalMembersLabel,
                    accentColor = RoyalMaroon,
                    bgColor = SoftGoldCream,
                    testTag = "all_india_total_count",
                    modifier = Modifier.weight(1f)
                )
                _CountStatTile(
                    icon = Icons.Default.Man,
                    count = maleCount,
                    label = strings.maleCountLabel,
                    accentColor = Color(0xFF1565C0),
                    bgColor = Color(0xFFE3F2FD),
                    testTag = "all_india_male_count",
                    modifier = Modifier.weight(1f)
                )
                _CountStatTile(
                    icon = Icons.Default.Woman,
                    count = femaleCount,
                    label = strings.femaleCountLabel,
                    accentColor = Color(0xFFAD1457),
                    bgColor = Color(0xFFFCE4EC),
                    testTag = "all_india_female_count",
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrivacyGreenTint.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = PrivacyGreen,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = strings.allIndiaCountOnlyNotice,
                    color = PrivacyGreen,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun _CountStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    label: String,
    accentColor: Color,
    bgColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = count.toString(),
                color = accentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                color = TextDarkBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
