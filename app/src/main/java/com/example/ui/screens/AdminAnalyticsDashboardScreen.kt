package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdUnits
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnalyticsManualRecord
import com.example.model.AppHealthStatus
import com.example.ui.components.SafeAdManager
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WarningAmber = Color(0xFFE65100)
private val WarningBg = Color(0xFFFFF3E0)
private val HealthyBg = Color(0xFFE8F5E9)
private val CriticalBg = Color(0xFFFFEBEE)
private val BlueTickBlue = Color(0xFF1565C0)

@Composable
fun AdminAppHealthRevenueCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val snap = uiState.analyticsSnapshot
    val isLoading = uiState.isLoadingAnalytics
    val circuitStatuses by SafeAdManager.circuitStatusesFlow.collectAsState()

    LaunchedEffect(Unit) {
        SafeAdManager.refreshCircuitStatuses(context)
        samajViewModel.refreshAppHealthRevenueAnalytics()
    }

    DisposableEffect(Unit) {
        samajViewModel.startLiveTodayAnalyticsObserver()
        onDispose {
            samajViewModel.stopLiveTodayAnalyticsObserver()
        }
    }

    var isSavingManual by remember { mutableStateOf(false) }
    var manualSaveSuccessBanner by remember { mutableStateOf<String?>(null) }
    var manualSaveErrorBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(manualSaveSuccessBanner) {
        if (manualSaveSuccessBanner != null) {
            delay(4000)
            manualSaveSuccessBanner = null
        }
    }

    val manual = snap.manualRecord
    var bannerEcpmInput by remember(manual.lastUpdatedAtMillis, manual.bannerEcpmInr) {
        mutableStateOf(formatDecimalInput(manual.bannerEcpmInr))
    }
    var interstitialEcpmInput by remember(manual.lastUpdatedAtMillis, manual.interstitialEcpmInr) {
        mutableStateOf(formatDecimalInput(manual.interstitialEcpmInr))
    }
    var nativeEcpmInput by remember(manual.lastUpdatedAtMillis, manual.nativeEcpmInr) {
        mutableStateOf(formatDecimalInput(manual.nativeEcpmInr))
    }
    var playStoreInstallsInput by remember(manual.lastUpdatedAtMillis, manual.playStoreTotalInstalls) {
        mutableStateOf(if (manual.playStoreTotalInstalls > 0L) manual.playStoreTotalInstalls.toString() else "")
    }
    var actualPayoutInput by remember(manual.lastUpdatedAtMillis, manual.actualAdMobPayoutInr) {
        mutableStateOf(if (manual.actualAdMobPayoutInr > 0.0) formatDecimalInput(manual.actualAdMobPayoutInr) else "")
    }
    var notesInput by remember(manual.lastUpdatedAtMillis, manual.notesHindi) {
        mutableStateOf(manual.notesHindi)
    }

    val liveBannerEcpm = bannerEcpmInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: manual.bannerEcpmInr
    val liveInterstitialEcpm = interstitialEcpmInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: manual.interstitialEcpmInr
    val liveNativeEcpm = nativeEcpmInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: manual.nativeEcpmInr

    val estBannerInr = (snap.bannerImpressions / 1000.0) * liveBannerEcpm
    val estInterstitialInr = (snap.interstitialImpressions / 1000.0) * liveInterstitialEcpm
    val estNativeInr = (snap.nativeImpressions / 1000.0) * liveNativeEcpm
    val estTotalAdInr = estBannerInr + estInterstitialInr + estNativeInr
    val totalImpressions = snap.bannerImpressions + snap.interstitialImpressions + snap.nativeImpressions

    val healthColor = when (snap.healthStatus) {
        AppHealthStatus.HEALTHY -> EmeraldVerified
        AppHealthStatus.WARNING -> WarningAmber
        AppHealthStatus.CRITICAL -> AlertCrimson
    }
    val healthBg = when (snap.healthStatus) {
        AppHealthStatus.HEALTHY -> HealthyBg
        AppHealthStatus.WARNING -> WarningBg
        AppHealthStatus.CRITICAL -> CriticalBg
    }

    val resolvedCircuitStatuses = if (circuitStatuses.isNotEmpty()) {
        circuitStatuses
    } else {
        SafeAdManager.getCircuitBreakerStatuses(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_app_health_revenue_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HEADER BAR
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, BrightGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon)))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BrightGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, BrightGold),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = "Analytics",
                                    tint = BrightGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ऐप हेल्थ व रेवेन्यू एनालिटिक्स",
                                color = BrightGold,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (snap.lastRefreshedAtMillis > 0L) {
                                    "अंतिम अपडेट: ${formatTimeShort(snap.lastRefreshedAtMillis)}"
                                } else {
                                    "Firestore हल्का एग्रीगेट डैशबोर्ड (अंतिम 30 दिन)"
                                },
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            SafeAdManager.refreshCircuitStatuses(context)
                            samajViewModel.refreshAppHealthRevenueAnalytics()
                        },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("analytics_refresh_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = BrightGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "रिफ्रेश करें",
                                tint = BrightGold
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                color = RoyalMaroon,
                trackColor = SoftGoldCream,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        uiState.analyticsErrorMessage?.let { warn ->
            Surface(
                color = WarningBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarningAmber),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                    Text(warn, fontSize = 11.5.sp, color = TextDarkBrown, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 2. APP HEALTH SCORE + AD CIRCUIT BREAKER STATUS
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.4.dp, healthColor.copy(alpha = 0.8f)),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("analytics_health_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = "App Health",
                            tint = healthColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ऐप हेल्थ स्कोर (Crash-Free)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    Surface(
                        color = healthBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, healthColor)
                    ) {
                        Text(
                            text = snap.healthStatus.labelHindi,
                            color = healthColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = healthBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f%%", snap.crashFreeRatioPercent),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = healthColor
                            )
                            Text(
                                text = "क्रैश-मुक्त सेशन",
                                fontSize = 11.sp,
                                color = TextMutedBrown
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        _MiniStatRow("30-दिन सक्रिय सेशन", "${snap.totalActiveSessionsSum}")
                        _MiniStatRow("कुल क्रैश (30 दिन)", "${snap.totalCrashCount}", valueColor = if (snap.totalCrashCount > 0) AlertCrimson else EmeraldVerified)
                        _MiniStatRow("नए साइनअप (30 दिन)", "${snap.totalNewSignups}")
                    }
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.3f))
                Text(
                    text = "Ad सर्किट ब्रेकर स्थिति:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    resolvedCircuitStatuses.forEach { status ->
                        val ok = !status.isDisabledNow
                        val isSoftSkipCooldown = status.isDisabledNow && status.crashCount == 0 && status.noFillSoftSkipCount > 0
                        val badgeColor = when {
                            ok -> EmeraldVerified
                            isSoftSkipCooldown -> WarningAmber
                            else -> AlertCrimson
                        }
                        val badgeBg = when {
                            ok -> HealthyBg
                            isSoftSkipCooldown -> WarningBg
                            else -> CriticalBg
                        }
                        Surface(
                            color = badgeBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, badgeColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (ok || isSoftSkipCooldown) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = status.adType.key.replaceFirstChar { it.uppercase() },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextDarkBrown,
                                    maxLines = 1
                                )
                                Text(
                                    text = when {
                                        ok -> "OK (${status.crashCount} err)"
                                        isSoftSkipCooldown -> "No-Fill ${status.remainingMinutes}m"
                                        else -> "रुका ${status.remainingMinutes}m"
                                    },
                                    fontSize = 9.5.sp,
                                    color = badgeColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. USERS METRIC CARD
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, HeritageGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("analytics_users_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, contentDescription = "Users", tint = RoyalMaroon, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "उपयोगकर्ता आँकड़े (Users)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _MetricTile(
                        label = "कुल पंजीकृत",
                        value = "${snap.totalRegisteredUsers}",
                        accent = RoyalMaroon,
                        modifier = Modifier.weight(1f)
                    )
                    _MetricTile(
                        label = "DAU (24 घंटे)",
                        value = "${snap.dailyActiveUsers}",
                        accent = EmeraldVerified,
                        modifier = Modifier.weight(1f)
                    )
                    _MetricTile(
                        label = "WAU (7 दिन)",
                        value = "${snap.weeklyActiveUsers}",
                        accent = DeepSaffron,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (manual.playStoreTotalInstalls > 0L) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Play Store कुल इंस्टॉल (सिंक किया गया):", fontSize = 11.5.sp, color = TextDarkBrown, fontWeight = FontWeight.SemiBold)
                            Text("${manual.playStoreTotalInstalls}", fontSize = 13.sp, color = RoyalMaroon, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 4. BLUE TICK REVENUE CARD
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.3.dp, BlueTickBlue.copy(alpha = 0.7f)),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("analytics_revenue_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = "Blue Tick", tint = BlueTickBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ब्लू टिक रेवेन्यू (Blue Tick)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    Surface(
                        color = Color(0xFFE3F2FD),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${snap.activeBlueTickSubscribers} सक्रिय सदस्य",
                            color = BlueTickBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("कुल सत्यापित रेवेन्यू", fontSize = 11.5.sp, color = TextMutedBrown)
                            Text(
                                text = "₹${formatCurrencyInr(snap.totalBlueTickRevenueInr)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldVerified
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CurrencyRupee,
                            contentDescription = null,
                            tint = EmeraldVerified,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text("प्लान अनुसार विवरण (Plan Breakdown):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    snap.revenueBreakdownByPlan.forEach { tier ->
                        Surface(
                            color = WarmSandSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(tier.tierLabel, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = BlueTickBlue)
                                Text("₹${formatCurrencyInr(tier.totalInr)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDarkBrown)
                                Text("${tier.count} खरीद", fontSize = 10.sp, color = TextMutedBrown)
                            }
                        }
                    }
                }

                if (snap.recentRevenueLogs.isNotEmpty()) {
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.3f))
                    Text("हाल के सत्यापित भुगतान:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                    snap.recentRevenueLogs.take(5).forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = log.planName.ifBlank { log.planId },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextDarkBrown,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "UID: ${log.uid.take(10)}… • ${formatTimeShort(log.timestampMillis)}",
                                    fontSize = 10.sp,
                                    color = TextMutedBrown
                                )
                            }
                            Text(
                                text = "+₹${formatCurrencyInr(log.amountInr)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldVerified
                            )
                        }
                    }
                }
            }
        }

        // 5. ADMOB TRACKING, eCPM ESTIMATOR & MANUAL SYNC RECORD
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, HeritageGold),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("analytics_admob_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdUnits, contentDescription = "AdMob", tint = DeepSaffron, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AdMob ट्रैकिंग व कमाई अनुमान",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "$totalImpressions कुल दृश्य",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSaffron,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Impressions per format + estimated INR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _MetricTile(
                        label = "Banner",
                        value = "${snap.bannerImpressions}",
                        subText = "≈ ₹${formatCurrencyInr(estBannerInr)}",
                        accent = RoyalMaroon,
                        modifier = Modifier.weight(1f)
                    )
                    _MetricTile(
                        label = "Interstitial",
                        value = "${snap.interstitialImpressions}",
                        subText = "≈ ₹${formatCurrencyInr(estInterstitialInr)}",
                        accent = DeepSaffron,
                        modifier = Modifier.weight(1f)
                    )
                    _MetricTile(
                        label = "Native",
                        value = "${snap.nativeImpressions}",
                        subText = "≈ ₹${formatCurrencyInr(estNativeInr)}",
                        accent = EmeraldVerified,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    color = HealthyBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldVerified),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("अनुमानित AdMob कमाई (eCPM आधारित)", fontSize = 11.5.sp, color = TextDarkBrown, fontWeight = FontWeight.SemiBold)
                            if (manual.actualAdMobPayoutInr > 0.0) {
                                Text(
                                    text = "वास्तविक दर्ज भुगतान: ₹${formatCurrencyInr(manual.actualAdMobPayoutInr)}",
                                    fontSize = 11.sp,
                                    color = TextMutedBrown
                                )
                            }
                        }
                        Text(
                            text = "₹${formatCurrencyInr(estTotalAdInr)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldVerified
                        )
                    }
                }

                Text("eCPM दरें (₹ प्रति 1000 इंप्रेशन) बदलें:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = bannerEcpmInput,
                        onValueChange = { bannerEcpmInput = it },
                        label = { Text("Banner", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalMaroon, unfocusedBorderColor = HeritageGold),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = interstitialEcpmInput,
                        onValueChange = { interstitialEcpmInput = it },
                        label = { Text("Interstitial", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalMaroon, unfocusedBorderColor = HeritageGold),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nativeEcpmInput,
                        onValueChange = { nativeEcpmInput = it },
                        label = { Text("Native", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalMaroon, unfocusedBorderColor = HeritageGold),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))
                Text("वैकल्पिक रिकॉर्ड (Play Console व AdMob वास्तविक आंकड़े):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = playStoreInstallsInput,
                        onValueChange = { playStoreInstallsInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Play Store इंस्टॉल", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = actualPayoutInput,
                        onValueChange = { actualPayoutInput = it },
                        label = { Text("वास्तविक भुगतान (₹)", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("मासिक टिप्पणी / नोट्स (वैकल्पिक)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!manualSaveErrorBanner.isNullOrBlank()) {
                    Surface(
                        color = CriticalBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_save_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = manualSaveErrorBanner.orEmpty(),
                                color = AlertCrimson,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (!manualSaveSuccessBanner.isNullOrBlank()) {
                    Surface(
                        color = HealthyBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, EmeraldVerified),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_save_success_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = manualSaveSuccessBanner.orEmpty(),
                                color = Color(0xFF1B5E20),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        manualSaveSuccessBanner = null
                        manualSaveErrorBanner = null
                        isSavingManual = true
                        samajViewModel.saveAnalyticsManualRecord(
                            AnalyticsManualRecord(
                                playStoreTotalInstalls = playStoreInstallsInput.trim().toLongOrNull() ?: 0L,
                                actualAdMobPayoutInr = actualPayoutInput.trim().toDoubleOrNull() ?: 0.0,
                                bannerEcpmInr = liveBannerEcpm,
                                interstitialEcpmInr = liveInterstitialEcpm,
                                nativeEcpmInr = liveNativeEcpm,
                                notesHindi = notesInput.trim()
                            )
                        ) { result ->
                            isSavingManual = false
                            result.onSuccess {
                                val msg = "सेटिंग्स सफलतापूर्वक सेव हो गईं ✅"
                                manualSaveSuccessBanner = msg
                                manualSaveErrorBanner = null
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                val msg = "सेव नहीं हो सका: ${err.message ?: "कृपया फिर प्रयास करें"}"
                                manualSaveErrorBanner = msg
                                manualSaveSuccessBanner = null
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !isSavingManual,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        disabledContainerColor = SaffronPrimary.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("analytics_save_manual_btn")
                ) {
                    if (isSavingManual) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("सेव हो रहा है...", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("eCPM व वास्तविक आँकड़े सहेजें", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // 6. LAST 7 DAYS COMPACT TREND TABLE
        if (snap.dailyTrend.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, HeritageGold),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "पिछले 7 दिनों का सारांश (analytics_daily)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("दिनांक", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, modifier = Modifier.weight(1.3f))
                        Text("सक्रिय", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, modifier = Modifier.weight(0.8f))
                        Text("विज्ञापन", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, modifier = Modifier.weight(0.8f))
                        Text("नए", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, modifier = Modifier.weight(0.6f))
                        Text("क्रैश", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMutedBrown, modifier = Modifier.weight(0.6f))
                    }
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))
                    snap.dailyTrend.forEach { day ->
                        val adsTotal = day.bannerImpressions + day.interstitialImpressions + day.nativeImpressions
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text(day.dateKey, fontSize = 11.sp, color = TextDarkBrown, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                            Text("${day.activeUsers}", fontSize = 11.sp, color = EmeraldVerified, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                            Text("$adsTotal", fontSize = 11.sp, color = DeepSaffron, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                            Text("${day.newSignups}", fontSize = 11.sp, color = RoyalMaroon, modifier = Modifier.weight(0.6f))
                            Text(
                                "${day.crashCount}",
                                fontSize = 11.sp,
                                color = if (day.crashCount > 0) AlertCrimson else TextMutedBrown,
                                fontWeight = if (day.crashCount > 0) FontWeight.ExtraBold else FontWeight.Normal,
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun _MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    subText: String? = null
) {
    Surface(
        color = WarmSandSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDarkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subText.isNullOrBlank()) {
                Text(
                    text = subText,
                    fontSize = 10.sp,
                    color = EmeraldVerified,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun _MiniStatRow(
    label: String,
    value: String,
    valueColor: Color = TextDarkBrown
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.5.sp, color = TextMutedBrown)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
    }
}

private fun formatCurrencyInr(amount: Double): String =
    if (amount == amount.toLong().toDouble()) {
        amount.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", amount)
    }

private fun formatDecimalInput(value: Double): String =
    if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", value)
    }

private fun formatTimeShort(millis: Long): String {
    if (millis <= 0L) return "-"
    return runCatching {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }.getOrDefault("-")
}
