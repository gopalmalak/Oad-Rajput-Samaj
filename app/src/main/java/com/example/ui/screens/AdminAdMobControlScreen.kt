package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdCircuitBreakerStatus
import com.example.model.AdConfigAuditEntry
import com.example.model.AdMediationDefaults
import com.example.model.AdNetwork
import com.example.model.AdType
import com.example.model.AppRuntimeConfig
import com.example.model.RemoteAdControlConfig
import com.example.ui.components.AdConfig
import com.example.ui.components.AdConfigManager
import com.example.ui.components.AppRuntimeConfigManager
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminAdMobControlCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val remoteConfig = uiState.adControlConfig
    val circuitStatuses by SafeAdManager.circuitStatusesFlow.collectAsState()
    val adapterStatuses by SafeAdManager.adapterStatusesFlow.collectAsState()
    val configSource by AdConfigManager.configSourceFlow.collectAsState()
    val auditLogs by samajViewModel.adConfigAuditLogsFlow.collectAsState()

    LaunchedEffect(context) {
        SafeAdManager.refreshCircuitStatuses(context)
        samajViewModel.refreshAdConfigAuditLogs()
    }

    // Editable AdMob / Meta / InMobi IDs (pre-filled with permanent defaults)
    var admobAppIdInput by remember(remoteConfig.admobAppId) {
        mutableStateOf(remoteConfig.effectiveAdMobAppId())
    }
    var bannerIdInput by remember(remoteConfig.bannerAdUnitId) {
        mutableStateOf(remoteConfig.effectiveBannerAdUnitId())
    }
    var interstitialIdInput by remember(remoteConfig.interstitialAdUnitId) {
        mutableStateOf(remoteConfig.effectiveInterstitialAdUnitId())
    }
    var nativeIdInput by remember(remoteConfig.nativeAdUnitId) {
        mutableStateOf(remoteConfig.effectiveNativeAdUnitId())
    }
    var metaAppIdInput by remember(remoteConfig.metaAppId) {
        mutableStateOf(remoteConfig.effectiveMetaAppId())
    }
    var inmobiAccountIdInput by remember(remoteConfig.inmobiAccountId) {
        mutableStateOf(remoteConfig.effectiveInMobiAccountId())
    }
    var inmobiAppKeyInput by remember(remoteConfig.inmobiAppKey) {
        mutableStateOf(remoteConfig.effectiveInMobiAppKey())
    }
    var inmobiBannerInput by remember(remoteConfig.inmobiBannerPlacementId) {
        mutableStateOf(remoteConfig.effectiveInMobiPlacementId(AdType.BANNER))
    }
    var inmobiInterstitialInput by remember(remoteConfig.inmobiInterstitialPlacementId) {
        mutableStateOf(remoteConfig.effectiveInMobiPlacementId(AdType.INTERSTITIAL))
    }
    var inmobiNativeInput by remember(remoteConfig.inmobiNativePlacementId) {
        mutableStateOf(remoteConfig.effectiveInMobiPlacementId(AdType.NATIVE))
    }

    // Frequency / Cooldown controls
    var cooldownMinutesInput by remember(remoteConfig.autoRecoveryCooldownMinutes) {
        mutableStateOf(remoteConfig.safeCooldownMinutes().toString())
    }
    var interstitialUseMinutes by remember(remoteConfig.interstitialCooldownSeconds) {
        val sec = remoteConfig.safeInterstitialCooldownSeconds()
        mutableStateOf(sec >= 60 && sec % 60 == 0)
    }
    var interstitialGapInput by remember(remoteConfig.interstitialCooldownSeconds) {
        val sec = remoteConfig.safeInterstitialCooldownSeconds()
        val useMin = sec >= 60 && sec % 60 == 0
        mutableStateOf(if (useMin) (sec / 60).toString() else sec.toString())
    }
    var interstitialClicksInput by remember(remoteConfig.interstitialClickThreshold) {
        mutableStateOf(remoteConfig.safeInterstitialClickThreshold().toString())
    }
    var nativeGapInput by remember(remoteConfig.nativeAdEveryNPosts) {
        mutableStateOf(remoteConfig.safeNativeAdEveryNPosts().toString())
    }
    var bannerRefreshInput by remember(remoteConfig.bannerRefreshSeconds) {
        mutableStateOf(remoteConfig.safeBannerRefreshSeconds().toString())
    }

    var validationBanner by remember { mutableStateOf<String?>(null) }
    var isSavingConfig by remember { mutableStateOf(false) }
    var saveSuccessBanner by remember { mutableStateOf<String?>(null) }
    var saveErrorBanner by remember { mutableStateOf<String?>(null) }
    var showJsonSchema by remember { mutableStateOf(false) }

    LaunchedEffect(saveSuccessBanner) {
        if (saveSuccessBanner != null) {
            delay(4000)
            saveSuccessBanner = null
        }
    }

    val isAdMobAppIdValid = AdConfig.isValidAdMobAppId(admobAppIdInput)
    val isBannerIdValid = AdConfig.isValidAdUnitId(bannerIdInput)
    val isInterstitialIdValid = AdConfig.isValidAdUnitId(interstitialIdInput)
    val isNativeIdValid = AdConfig.isValidAdUnitId(nativeIdInput)
    val isMetaAppIdValid = AdConfig.isValidNumericId(metaAppIdInput)
    val isInMobiAccountValid = AdConfig.isValidInMobiAccountId(inmobiAccountIdInput)
    val isInMobiAppKeyValid = AdConfig.isValidNumericId(inmobiAppKeyInput)
    val isInMobiBannerValid = AdConfig.isValidNumericId(inmobiBannerInput)
    val isInMobiInterstitialValid = AdConfig.isValidNumericId(inmobiInterstitialInput)
    val isInMobiNativeValid = AdConfig.isValidNumericId(inmobiNativeInput)

    val parsedCooldown = cooldownMinutesInput.trim().toIntOrNull()
    val isCooldownValid = parsedCooldown != null && parsedCooldown in 5..1440
    val rawInterstitialGap = interstitialGapInput.trim().toIntOrNull()
    val resolvedInterstitialCooldownSeconds = rawInterstitialGap?.let {
        if (interstitialUseMinutes) it * 60 else it
    }
    val isInterstitialGapValid = resolvedInterstitialCooldownSeconds != null && resolvedInterstitialCooldownSeconds in 10..7200
    val parsedClickThreshold = interstitialClicksInput.trim().toIntOrNull()
    val isClickThresholdValid = parsedClickThreshold != null && parsedClickThreshold in 1..50
    val parsedNativeGap = nativeGapInput.trim().toIntOrNull()
    val isNativeGapValid = parsedNativeGap != null && parsedNativeGap in 1..50
    val parsedBannerRefresh = bannerRefreshInput.trim().toIntOrNull()
    val isBannerRefreshValid = parsedBannerRefresh != null && parsedBannerRefresh in 15..3600

    val resolvedStatuses = if (circuitStatuses.isNotEmpty()) {
        circuitStatuses
    } else {
        SafeAdManager.getCircuitBreakerStatuses(context)
    }

    val activeChainLabel = SafeAdManager.getActiveMediationChainLabel(remoteConfig)
    val sourceLabelHindi = when (configSource) {
        "FIRESTORE_LIVE" -> "Firestore लाइव सिंक"
        "CACHE" -> "ऑफ़लाइन कैश सक्रिय"
        else -> "स्थायी डिफ़ॉल्ट कॉन्फ़िग"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_admob_control_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Remote Kill-Switch & Safe Recovery Card
        AdminRuntimeKillSwitchCard(samajViewModel = samajViewModel)

        // 1. Royal Header & Master Ads Switch
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = RoyalMaroon),
            border = BorderStroke(1.5.dp, BrightGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon)))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            color = BrightGold.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdUnits,
                                    contentDescription = "Ads Mediation Control",
                                    tint = BrightGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ads Mediation रिमोट कंट्रोल",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "$sourceLabelHindi • ${AdMediationDefaults.DEVELOPER_NAME} • $activeChainLabel",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            SafeAdManager.refreshCircuitStatuses(context)
                            samajViewModel.refreshAdConfigAuditLogs()
                        },
                        modifier = Modifier.testTag("ad_control_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Ads Status",
                            tint = BrightGold
                        )
                    }
                }

                // Master Toggle Row
                Surface(
                    color = Color.Black.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (remoteConfig.masterAdsEnabled) Color(0xFF81C784) else Color(0xFFFF8A80)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "मास्टर विज्ञापन (Master Ads)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (remoteConfig.masterAdsEnabled) {
                                    "चालू — क्रम: $activeChainLabel"
                                } else {
                                    "बंद — किसी भी नेटवर्क को विज्ञापन अनुरोध नहीं जाएगा"
                                },
                                color = if (remoteConfig.masterAdsEnabled) Color(0xFFA5D6A7) else Color(0xFFFFAB91),
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = remoteConfig.masterAdsEnabled,
                            onCheckedChange = { samajViewModel.toggleMasterAdsRemote(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldVerified
                            ),
                            modifier = Modifier.testTag("ad_control_master_switch")
                        )
                    }
                }

                // Test/Debug Mode Guard Toggle
                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "टेस्ट / डिबग मोड गार्ड (Safe Test Guard)",
                                color = BrightGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (AdConfig.isDebugBuild() || remoteConfig.testModeEnabled) {
                                    "सक्रिय — टेस्ट डिवाइस सुरक्षा चालू है"
                                } else {
                                    "प्रोडक्शन लाइव मोड"
                                },
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.5.sp
                            )
                        }
                        Switch(
                            checked = remoteConfig.testModeEnabled,
                            onCheckedChange = { samajViewModel.toggleAdTestModeRemote(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SaffronPrimary
                            ),
                            modifier = Modifier.testTag("ad_control_test_mode_switch")
                        )
                    }
                }
            }
        }

        // 2. Network-Level Toggles (AdMob, Meta Audience Network, InMobi)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ad_control_networks_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "नेटवर्क नियंत्रण (AdMob Mediation + Bidding)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "बंद नेटवर्क को शून्य अनुरोध • फ़ॉलबैक क्रम: AdMob → Meta → InMobi",
                            fontSize = 10.5.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                _NetworkToggleRow(
                    network = AdNetwork.ADMOB,
                    enabled = remoteConfig.admobEnabled,
                    masterEnabled = remoteConfig.masterAdsEnabled,
                    adapterStatus = adapterStatuses[AdNetwork.ADMOB.key].orEmpty().ifBlank { "प्रतीक्षित" },
                    subtitle = "App ID: ${remoteConfig.effectiveAdMobAppId()}",
                    onToggle = { samajViewModel.toggleAdNetworkRemote(AdNetwork.ADMOB, it) }
                )
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))
                _NetworkToggleRow(
                    network = AdNetwork.META,
                    enabled = remoteConfig.metaEnabled,
                    masterEnabled = remoteConfig.masterAdsEnabled,
                    adapterStatus = adapterStatuses[AdNetwork.META.key].orEmpty().ifBlank { "प्रतीक्षित" },
                    subtitle = "Meta App ID: ${remoteConfig.effectiveMetaAppId()} • Bidding Adapter",
                    onToggle = { samajViewModel.toggleAdNetworkRemote(AdNetwork.META, it) }
                )
                HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))
                _NetworkToggleRow(
                    network = AdNetwork.INMOBI,
                    enabled = remoteConfig.inmobiEnabled,
                    masterEnabled = remoteConfig.masterAdsEnabled,
                    adapterStatus = adapterStatuses[AdNetwork.INMOBI.key].orEmpty().ifBlank { "प्रतीक्षित" },
                    subtitle = "Account: ${remoteConfig.effectiveInMobiAccountId().take(12)}… • Key: ${remoteConfig.effectiveInMobiAppKey()}",
                    onToggle = { samajViewModel.toggleAdNetworkRemote(AdNetwork.INMOBI, it) }
                )
            }
        }

        // 3. Format-Level Controls & AdMob Unit ID Editors
        _AdTypeControlCard(
            adType = AdType.BANNER,
            enabled = remoteConfig.bannerEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled && remoteConfig.isAnyNetworkEnabled(),
            adUnitId = bannerIdInput,
            isValidId = isBannerIdValid,
            inMobiPlacementHint = inmobiBannerInput,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.BANNER },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.BANNER, it) },
            onAdUnitIdChange = {
                bannerIdInput = it
                validationBanner = null
            },
            onResetCircuit = {
                SafeAdManager.clearLastAdLoadError(AdType.BANNER)
                samajViewModel.resetAdCircuitBreakerRemote(AdType.BANNER)
            }
        )

        _AdTypeControlCard(
            adType = AdType.INTERSTITIAL,
            enabled = remoteConfig.interstitialEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled && remoteConfig.isAnyNetworkEnabled(),
            adUnitId = interstitialIdInput,
            isValidId = isInterstitialIdValid,
            inMobiPlacementHint = inmobiInterstitialInput,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.INTERSTITIAL },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.INTERSTITIAL, it) },
            onAdUnitIdChange = {
                interstitialIdInput = it
                validationBanner = null
            },
            onResetCircuit = {
                SafeAdManager.clearLastAdLoadError(AdType.INTERSTITIAL)
                samajViewModel.resetAdCircuitBreakerRemote(AdType.INTERSTITIAL)
            }
        )

        _AdTypeControlCard(
            adType = AdType.NATIVE,
            enabled = remoteConfig.nativeEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled && remoteConfig.isAnyNetworkEnabled(),
            adUnitId = nativeIdInput,
            isValidId = isNativeIdValid,
            inMobiPlacementHint = inmobiNativeInput,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.NATIVE },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.NATIVE, it) },
            onAdUnitIdChange = {
                nativeIdInput = it
                validationBanner = null
            },
            onResetCircuit = {
                SafeAdManager.clearLastAdLoadError(AdType.NATIVE)
                samajViewModel.resetAdCircuitBreakerRemote(AdType.NATIVE)
            }
        )

        // 4. Permanent Mediation App & Placement IDs Editor
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ad_control_mediation_ids_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "स्थायी Mediation IDs (App Update के बाद सुरक्षित)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "ये सभी IDs कोड + strings.xml + Firestore में स्थायी रूप से सेव हैं।",
                            fontSize = 10.5.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                _MediationIdField(
                    value = admobAppIdInput,
                    onValueChange = { admobAppIdInput = it; validationBanner = null },
                    label = "AdMob App ID",
                    isError = !isAdMobAppIdValid,
                    helperText = if (isAdMobAppIdValid) "डिफ़ॉल्ट: ${AdMediationDefaults.ADMOB_APP_ID}" else "प्रारूप: ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX",
                    tag = "ad_control_admob_app_id_input"
                )
                _MediationIdField(
                    value = metaAppIdInput,
                    onValueChange = { metaAppIdInput = it.filter { ch -> ch.isDigit() }; validationBanner = null },
                    label = "Meta App ID (Audience Network)",
                    isError = !isMetaAppIdValid,
                    helperText = if (isMetaAppIdValid) "डिफ़ॉल्ट: ${AdMediationDefaults.META_APP_ID}" else "मान्य अंकों वाली Meta App ID दर्ज करें",
                    keyboardType = KeyboardType.Number,
                    tag = "ad_control_meta_app_id_input"
                )
                _MediationIdField(
                    value = inmobiAccountIdInput,
                    onValueChange = { inmobiAccountIdInput = it; validationBanner = null },
                    label = "InMobi Account ID",
                    isError = !isInMobiAccountValid,
                    helperText = if (isInMobiAccountValid) "डिफ़ॉल्ट: ${AdMediationDefaults.INMOBI_ACCOUNT_ID}" else "मान्य Hex Account ID दर्ज करें",
                    tag = "ad_control_inmobi_account_id_input"
                )
                _MediationIdField(
                    value = inmobiAppKeyInput,
                    onValueChange = { inmobiAppKeyInput = it.filter { ch -> ch.isDigit() }; validationBanner = null },
                    label = "InMobi App Key",
                    isError = !isInMobiAppKeyValid,
                    helperText = if (isInMobiAppKeyValid) "डिफ़ॉल्ट: ${AdMediationDefaults.INMOBI_APP_KEY}" else "मान्य अंकों वाली App Key दर्ज करें",
                    keyboardType = KeyboardType.Number,
                    tag = "ad_control_inmobi_app_key_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _MediationIdField(
                        value = inmobiBannerInput,
                        onValueChange = { inmobiBannerInput = it.filter { ch -> ch.isDigit() }; validationBanner = null },
                        label = "InMobi Banner",
                        isError = !isInMobiBannerValid,
                        helperText = "10000948705",
                        keyboardType = KeyboardType.Number,
                        tag = "ad_control_inmobi_banner_input",
                        modifier = Modifier.weight(1f)
                    )
                    _MediationIdField(
                        value = inmobiInterstitialInput,
                        onValueChange = { inmobiInterstitialInput = it.filter { ch -> ch.isDigit() }; validationBanner = null },
                        label = "InMobi Inter.",
                        isError = !isInMobiInterstitialValid,
                        helperText = "10000948704",
                        keyboardType = KeyboardType.Number,
                        tag = "ad_control_inmobi_interstitial_input",
                        modifier = Modifier.weight(1f)
                    )
                }
                _MediationIdField(
                    value = inmobiNativeInput,
                    onValueChange = { inmobiNativeInput = it.filter { ch -> ch.isDigit() }; validationBanner = null },
                    label = "InMobi Native Placement ID",
                    isError = !isInMobiNativeValid,
                    helperText = if (isInMobiNativeValid) "डिफ़ॉल्ट: ${AdMediationDefaults.INMOBI_NATIVE_PLACEMENT_ID}" else "मान्य Placement ID दर्ज करें",
                    keyboardType = KeyboardType.Number,
                    tag = "ad_control_inmobi_native_input"
                )
            }
        }

        // 5. Dynamic Frequency & Timing Controls Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ad_control_frequency_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "विज्ञापन आवृत्ति व कूलडाउन नियंत्रण (Frequency Cap)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "सत्र क्लिक: ${SafeAdManager.getCurrentClickCount()} • पिछला इंटरस्टीशियल: ${SafeAdManager.getSecondsSinceLastInterstitial()}s पहले",
                            fontSize = 10.5.sp,
                            color = TextMutedBrown
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "इंटरस्टीशियल समय अंतराल (Time Gap)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !interstitialUseMinutes,
                            onClick = {
                                if (interstitialUseMinutes) {
                                    val mins = interstitialGapInput.trim().toIntOrNull()
                                    interstitialUseMinutes = false
                                    if (mins != null) {
                                        interstitialGapInput = (mins * 60).coerceIn(10, 7200).toString()
                                    }
                                    validationBanner = null
                                }
                            },
                            label = { Text("सेकंड (Sec)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ad_control_gap_unit_seconds")
                        )
                        FilterChip(
                            selected = interstitialUseMinutes,
                            onClick = {
                                if (!interstitialUseMinutes) {
                                    val secs = interstitialGapInput.trim().toIntOrNull()
                                    interstitialUseMinutes = true
                                    if (secs != null) {
                                        interstitialGapInput = ((secs + 59) / 60).coerceIn(1, 120).toString()
                                    }
                                    validationBanner = null
                                }
                            },
                            label = { Text("मिनट (Min)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ad_control_gap_unit_minutes")
                        )
                    }

                    OutlinedTextField(
                        value = interstitialGapInput,
                        onValueChange = { input ->
                            interstitialGapInput = input.filter { it.isDigit() }.take(4)
                            validationBanner = null
                        },
                        label = {
                            Text(if (interstitialUseMinutes) "समय अंतराल (मिनट, 1–120)" else "समय अंतराल (सेकंड, 10–7200)")
                        },
                        supportingText = {
                            val secPreview = resolvedInterstitialCooldownSeconds
                            Text(
                                text = if (isInterstitialGapValid && secPreview != null) {
                                    "सहेजा जाएगा: $secPreview सेकंड (डिफ़ॉल्ट 60 सेकंड)"
                                } else {
                                    "कृपया 10 से 7200 सेकंड (1–120 मिनट) के बीच मान दर्ज करें।"
                                },
                                color = if (isInterstitialGapValid) TextMutedBrown else AlertCrimson,
                                fontSize = 11.sp
                            )
                        },
                        isError = !isInterstitialGapValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold,
                            focusedContainerColor = WarmSandSurface,
                            unfocusedContainerColor = CardPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ad_control_interstitial_gap_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = interstitialClicksInput,
                        onValueChange = { input ->
                            interstitialClicksInput = input.filter { it.isDigit() }.take(2)
                            validationBanner = null
                        },
                        label = { Text("हर कितने क्लिक पर", fontSize = 11.sp) },
                        supportingText = {
                            Text(
                                text = if (isClickThresholdValid) "क्लिक सीमा (1–50)" else "1–50 दर्ज करें",
                                color = if (isClickThresholdValid) TextMutedBrown else AlertCrimson,
                                fontSize = 10.sp
                            )
                        },
                        isError = !isClickThresholdValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold,
                            focusedContainerColor = WarmSandSurface,
                            unfocusedContainerColor = CardPureWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ad_control_click_threshold_input")
                    )

                    OutlinedTextField(
                        value = nativeGapInput,
                        onValueChange = { input ->
                            nativeGapInput = input.filter { it.isDigit() }.take(2)
                            validationBanner = null
                        },
                        label = { Text("हर कितनी पोस्ट बाद", fontSize = 11.sp) },
                        supportingText = {
                            Text(
                                text = if (isNativeGapValid) "नेटिव गैप (1–50)" else "1–50 दर्ज करें",
                                color = if (isNativeGapValid) TextMutedBrown else AlertCrimson,
                                fontSize = 10.sp
                            )
                        },
                        isError = !isNativeGapValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold,
                            focusedContainerColor = WarmSandSurface,
                            unfocusedContainerColor = CardPureWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ad_control_native_gap_input")
                    )
                }

                OutlinedTextField(
                    value = bannerRefreshInput,
                    onValueChange = { input ->
                        bannerRefreshInput = input.filter { it.isDigit() }.take(4)
                        validationBanner = null
                    },
                    label = { Text("बैनर रिफ्रेश समय (सेकंड, 15–3600)") },
                    isError = !isBannerRefreshValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold,
                        focusedContainerColor = WarmSandSurface,
                        unfocusedContainerColor = CardPureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ad_control_banner_refresh_input")
                )
            }
        }

        // 6. Circuit Breaker, Save, Reset to Default & Test-Load Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ऑटो-रिकवरी व सेव नियंत्रण",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = RoyalMaroon
                    )
                }

                OutlinedTextField(
                    value = cooldownMinutesInput,
                    onValueChange = { input ->
                        cooldownMinutesInput = input.filter { it.isDigit() }.take(4)
                        validationBanner = null
                    },
                    label = { Text("सर्किट ब्रेकर कूलडाउन (मिनट, 5–1440)") },
                    isError = !isCooldownValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold,
                        focusedContainerColor = WarmSandSurface,
                        unfocusedContainerColor = CardPureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ad_control_cooldown_input")
                )

                val displayedError = validationBanner ?: saveErrorBanner
                if (!displayedError.isNullOrBlank()) {
                    Surface(
                        color = AlertCrimson.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ad_control_error_banner")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = displayedError, color = AlertCrimson, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (!saveSuccessBanner.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, EmeraldVerified),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ad_control_success_banner")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = saveSuccessBanner.orEmpty(), color = Color(0xFF1B5E20), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        validationBanner = null
                        saveErrorBanner = null
                        saveSuccessBanner = null
                        if (!isAdMobAppIdValid || !isBannerIdValid || !isInterstitialIdValid || !isNativeIdValid) {
                            validationBanner = "अमान्य AdMob App ID या Ad Unit ID प्रारूप! कृपया सही ID दर्ज करें।"
                            return@Button
                        }
                        if (!isMetaAppIdValid || !isInMobiAccountValid || !isInMobiAppKeyValid ||
                            !isInMobiBannerValid || !isInMobiInterstitialValid || !isInMobiNativeValid
                        ) {
                            validationBanner = "अमान्य Meta या InMobi ID प्रारूप! कृपया मान्य ID दर्ज करें।"
                            return@Button
                        }
                        if (!isInterstitialGapValid || resolvedInterstitialCooldownSeconds == null) {
                            validationBanner = "कृपया 10 से 7200 सेकंड (1–120 मिनट) के बीच मान दर्ज करें।"
                            return@Button
                        }
                        if (!isClickThresholdValid || parsedClickThreshold == null) {
                            validationBanner = "कृपया 1 से 50 के बीच मान्य क्लिक सीमा दर्ज करें।"
                            return@Button
                        }
                        if (!isNativeGapValid || parsedNativeGap == null) {
                            validationBanner = "कृपया 1 से 50 के बीच मान्य नेटिव पोस्ट गैप दर्ज करें।"
                            return@Button
                        }
                        if (!isBannerRefreshValid || parsedBannerRefresh == null) {
                            validationBanner = "कृपया 15 से 3600 सेकंड के बीच बैनर रिफ्रेश समय दर्ज करें।"
                            return@Button
                        }
                        if (!isCooldownValid) {
                            validationBanner = "कृपया 5 से 1440 मिनट के बीच कूलडाउन समय दर्ज करें।"
                            return@Button
                        }

                        val updated = remoteConfig.copy(
                            admobAppId = admobAppIdInput.trim(),
                            bannerAdUnitId = bannerIdInput.trim(),
                            interstitialAdUnitId = interstitialIdInput.trim(),
                            nativeAdUnitId = nativeIdInput.trim(),
                            metaAppId = metaAppIdInput.trim(),
                            inmobiAccountId = inmobiAccountIdInput.trim(),
                            inmobiAppKey = inmobiAppKeyInput.trim(),
                            inmobiBannerPlacementId = inmobiBannerInput.trim(),
                            inmobiInterstitialPlacementId = inmobiInterstitialInput.trim(),
                            inmobiNativePlacementId = inmobiNativeInput.trim(),
                            autoRecoveryCooldownMinutes = parsedCooldown ?: 5,
                            interstitialCooldownSeconds = resolvedInterstitialCooldownSeconds,
                            interstitialClickThreshold = parsedClickThreshold,
                            nativeAdEveryNPosts = parsedNativeGap,
                            bannerRefreshSeconds = parsedBannerRefresh
                        )
                        isSavingConfig = true
                        samajViewModel.saveRemoteAdControlConfig(
                            config = updated,
                            auditSummary = "Saved Mediation IDs & Freq (Gap=${resolvedInterstitialCooldownSeconds}s, Clicks=$parsedClickThreshold)"
                        ) { result ->
                            isSavingConfig = false
                            result.onSuccess {
                                val msg = "Ads Mediation कॉन्फ़िगरेशन सफलतापूर्वक सेव हुआ ✅"
                                saveSuccessBanner = msg
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                val msg = "सेव नहीं हो सका: ${err.message ?: "कृपया फिर प्रयास करें"}"
                                saveErrorBanner = msg
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !isSavingConfig,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroon,
                        disabledContainerColor = RoyalMaroon.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ad_control_save_btn")
                ) {
                    if (isSavingConfig) {
                        CircularProgressIndicator(color = BrightGold, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("सेव हो रहा है...", color = BrightGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("कॉन्फ़िगरेशन सहेजें (Save Config)", color = BrightGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isSavingConfig = true
                            validationBanner = null
                            saveErrorBanner = null
                            samajViewModel.resetAdControlToPermanentDefaults { result ->
                                isSavingConfig = false
                                result.onSuccess {
                                    val msg = "स्थायी डिफ़ॉल्ट IDs पुनर्स्थापित हो गईं ✅"
                                    saveSuccessBanner = msg
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    saveErrorBanner = "रीसेट त्रुटि: ${err.message}"
                                }
                            }
                        },
                        enabled = !isSavingConfig,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, RoyalMaroon),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ad_control_reset_defaults_btn")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset to Defaults", tint = RoyalMaroon, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("डिफ़ॉल्ट रीसेट", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            SafeAdManager.clearLastAdLoadError(null)
                            samajViewModel.resetAdCircuitBreakerRemote(null)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, DeepSaffron),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ad_control_reset_all_breakers_btn")
                    ) {
                        Icon(Icons.Default.Security, contentDescription = "Reset Breakers", tint = DeepSaffron, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("टेस्ट-लोड करें", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            }
        }

        // 7. Audit Log, Last Updated Timestamp & JSON Schema Viewer
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ad_control_audit_log_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "ऑडिट लॉग व अंतिम अपडेट (Audit Log)",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { showJsonSchema = !showJsonSchema },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ad_control_toggle_json_btn")
                    ) {
                        Icon(Icons.Default.Code, contentDescription = "Toggle JSON", tint = RoyalMaroon, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showJsonSchema) "JSON छुपाएँ" else "JSON देखें", fontSize = 10.5.sp, color = RoyalMaroon, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmSandSurface,
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "अंतिम अपडेट: ${formatAdAuditTime(remoteConfig.lastUpdatedAtMillis)}",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        val actor = remoteConfig.lastUpdatedByEmail.ifBlank { remoteConfig.lastUpdatedByUid }.ifBlank { "सिस्टम स्थायी डिफ़ॉल्ट" }
                        Text(text = "द्वारा: $actor", color = TextDarkBrown, fontSize = 11.sp)
                        if (remoteConfig.lastAuditSummary.isNotBlank()) {
                            Text(text = "बदलाव: ${remoteConfig.lastAuditSummary}", color = TextMutedBrown, fontSize = 10.5.sp)
                        }
                    }
                }

                AnimatedVisibility(visible = showJsonSchema) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E1B18),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = remoteConfig.toJsonString(prettyPrint = true),
                            color = Color(0xFFFFE082),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (auditLogs.isNotEmpty()) {
                    HorizontalDivider(color = HeritageGold.copy(alpha = 0.3f))
                    Text(
                        text = "हाल के बदलाव (${auditLogs.size})",
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                    auditLogs.take(5).forEach { entry: AdConfigAuditEntry ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftGoldCream.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = entry.summary.ifBlank { entry.action },
                                    color = TextDarkBrown,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${entry.adminEmail.ifBlank { entry.adminUid.take(10) }} • ${formatAdAuditTime(entry.timestampMillis)}",
                                    color = TextMutedBrown,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatAdAuditTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "स्थायी डिफ़ॉल्ट (अभी तक संपादित नहीं)"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.forLanguageTag("hi-IN")).format(Date(epochMillis))
    }.getOrDefault("उपलब्ध नहीं")
}

@Composable
private fun _NetworkToggleRow(
    network: AdNetwork,
    enabled: Boolean,
    masterEnabled: Boolean,
    adapterStatus: String,
    subtitle: String,
    onToggle: (Boolean) -> Unit
) {
    val active = masterEnabled && enabled
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ad_network_row_${network.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = network.labelHindi,
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (active) EmeraldVerified.copy(alpha = 0.14f) else AlertCrimson.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (!masterEnabled) "MASTER OFF" else if (enabled) adapterStatus else "OFF",
                        color = if (active) EmeraldVerified else AlertCrimson,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(text = subtitle, color = TextMutedBrown, fontSize = 10.sp)
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldVerified
            ),
            modifier = Modifier.testTag("ad_network_switch_${network.key}")
        )
    }
}

@Composable
private fun _MediationIdField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    helperText: String,
    tag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        supportingText = {
            Text(
                text = helperText,
                color = if (isError) AlertCrimson else TextMutedBrown,
                fontSize = 9.5.sp
            )
        },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SaffronPrimary,
            unfocusedBorderColor = HeritageGold.copy(alpha = 0.7f),
            focusedContainerColor = WarmSandSurface,
            unfocusedContainerColor = CardPureWhite
        ),
        modifier = modifier.testTag(tag)
    )
}

@Composable
private fun _AdTypeControlCard(
    adType: AdType,
    enabled: Boolean,
    masterEnabled: Boolean,
    adUnitId: String,
    isValidId: Boolean,
    inMobiPlacementHint: String,
    circuitStatus: AdCircuitBreakerStatus?,
    onToggleEnabled: (Boolean) -> Unit,
    onAdUnitIdChange: (String) -> Unit,
    onResetCircuit: () -> Unit
) {
    val bannerError by SafeAdManager.bannerLastErrorFlow.collectAsState()
    val interstitialError by SafeAdManager.interstitialLastErrorFlow.collectAsState()
    val nativeError by SafeAdManager.nativeLastErrorFlow.collectAsState()

    val lastLoadError = when (adType) {
        AdType.BANNER -> bannerError
        AdType.INTERSTITIAL -> interstitialError
        AdType.NATIVE -> nativeError
    }

    val isTripped = circuitStatus?.isDisabledNow == true
    val crashCount = circuitStatus?.crashCount ?: 0
    val noFillCount = circuitStatus?.noFillSoftSkipCount ?: 0
    val isSoftSkipCooldown = isTripped && crashCount == 0 && noFillCount > 0
    val remainingMin = circuitStatus?.remainingMinutes ?: 0
    val isDnsOrNetworkNotice = !lastLoadError.isNullOrBlank() && (
        SafeAdManager.isDnsOrOfflineNotice(lastLoadError) ||
            lastLoadError.contains("Unable to resolve host", ignoreCase = true) ||
            lastLoadError.contains("Code 0", ignoreCase = true) ||
            lastLoadError.contains("कोड 0", ignoreCase = true)
        )
    val isInventoryNotice = !lastLoadError.isNullOrBlank() && !isDnsOrNetworkNotice &&
        SafeAdManager.isInventoryOrReviewNotice(lastLoadError)
    val borderColor = when {
        (isTripped && !isSoftSkipCooldown) || (!lastLoadError.isNullOrBlank() && !isInventoryNotice && !isDnsOrNetworkNotice) -> AlertCrimson
        isSoftSkipCooldown || isInventoryNotice || isDnsOrNetworkNotice -> HeritageGold
        !masterEnabled || !enabled -> HeritageGold.copy(alpha = 0.55f)
        else -> EmeraldVerified.copy(alpha = 0.7f)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ad_control_card_${adType.key}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = adType.labelHindi,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = RoyalMaroon
                    )
                    Text(
                        text = when {
                            isSoftSkipCooldown -> "ℹ️ No-Fill शांत कूलडाउन ($remainingMin मिनट शेष)"
                            isTripped -> "⚠️ सर्किट ब्रेकर सक्रिय ($remainingMin मिनट शेष • एरर: $crashCount)"
                            !masterEnabled -> "मास्टर/सभी नेटवर्क बंद हैं"
                            enabled -> "सक्रिय • InMobi Placement: $inMobiPlacementHint"
                            else -> "रिमोटली बंद (कोई अनुरोध नहीं)"
                        },
                        fontSize = 11.sp,
                        color = when {
                            isSoftSkipCooldown -> DeepSaffron
                            isTripped -> AlertCrimson
                            enabled && masterEnabled -> EmeraldVerified
                            else -> TextMutedBrown
                        },
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SaffronPrimary
                    ),
                    modifier = Modifier.testTag("ad_control_switch_${adType.key}")
                )
            }

            if (isTripped || crashCount > 0) {
                Surface(
                    color = if (isTripped && !isSoftSkipCooldown) AlertCrimson.copy(alpha = 0.08f) else SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isTripped && !isSoftSkipCooldown) AlertCrimson.copy(alpha = 0.4f) else HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isTripped && !isSoftSkipCooldown) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isTripped && !isSoftSkipCooldown) AlertCrimson else DeepSaffron,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isSoftSkipCooldown -> "No-Fill कूलडाउन • $remainingMin मिनट बाद स्वतः प्रयास होगा"
                                    isTripped -> "स्वतः सुरक्षित बंद • $remainingMin मिनट बाद री-एनेबल होगा"
                                    else -> "दर्ज एरर: $crashCount"
                                },
                                fontSize = 11.sp,
                                color = if (isTripped && !isSoftSkipCooldown) AlertCrimson else TextDarkBrown,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = onResetCircuit,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, RoyalMaroon),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("रीसेट", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                        }
                    }
                }
            }

            if (!lastLoadError.isNullOrBlank()) {
                Surface(
                    color = if (isDnsOrNetworkNotice || isInventoryNotice) SoftGoldCream else AlertCrimson.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isDnsOrNetworkNotice || isInventoryNotice) HeritageGold else AlertCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(if (isDnsOrNetworkNotice) "ad_control_dns_notice_${adType.key}" else "ad_control_error_${adType.key}")
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDnsOrNetworkNotice || isInventoryNotice) Icons.Default.Info else Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = if (isDnsOrNetworkNotice || isInventoryNotice) DeepSaffron else AlertCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = lastLoadError,
                            fontSize = 10.5.sp,
                            color = if (isDnsOrNetworkNotice || isInventoryNotice) TextDarkBrown else AlertCrimson,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = adUnitId,
                onValueChange = onAdUnitIdChange,
                label = { Text("AdMob Unit ID (स्थायी डिफ़ॉल्ट प्री-फ़िल्ड)") },
                placeholder = { Text("ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX", fontSize = 11.5.sp) },
                supportingText = {
                    Text(
                        text = if (isValidId) "मान्य AdMob Ad Unit ID।" else "अमान्य प्रारूप! कृपया सही ID दर्ज करें।",
                        color = if (isValidId) TextMutedBrown else AlertCrimson,
                        fontSize = 10.sp
                    )
                },
                isError = !isValidId,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = HeritageGold.copy(alpha = 0.7f),
                    focusedContainerColor = WarmSandSurface,
                    unfocusedContainerColor = CardPureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ad_control_id_input_${adType.key}")
            )
        }
    }
}

@Composable
fun AdminRuntimeKillSwitchCard(
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val runtimeConfig by AppRuntimeConfigManager.configFlow.collectAsState()
    val configSource by AppRuntimeConfigManager.configSourceFlow.collectAsState()

    var disableOfficialApp by remember(runtimeConfig.disableOfficialAppCard) { mutableStateOf(runtimeConfig.disableOfficialAppCard) }
    var disableSocialAvatars by remember(runtimeConfig.disableSocialAvatars) { mutableStateOf(runtimeConfig.disableSocialAvatars) }
    var forceSafeMode by remember(runtimeConfig.forceSafeMode) { mutableStateOf(runtimeConfig.forceSafeMode) }
    var isSaving by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.5.dp, AlertCrimson.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_runtime_kill_switch_card")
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AlertCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "⚡ रिमोट किल-स्विच व सेफ रिकवरी कंट्रोल",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "स्रोत: $configSource • app_runtime_config/global",
                            color = TextMutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Toggles
            _KillSwitchToggleRow(
                title = "डिसेबल ओड राजपूत ऑफिशियल ऐप कार्ड",
                subtitle = "सक्रिय होने पर ऑफिशियल ऐप डैशबोर्ड और पब्लिक पेज छिपा दिए जाएंगे",
                checked = disableOfficialApp,
                onCheckedChange = { disableOfficialApp = it },
                tag = "toggle_disable_official_app"
            )
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))

            _KillSwitchToggleRow(
                title = "डिसेबल सोशल अवतार इमेजेस (सेफ फॉलबैक)",
                subtitle = "सक्रिय होने पर सभी यूज़र/सोशल अवतार नेटवर्किंग इमेजेस की जगह सेफ लोगो फॉलबैक दिखाएगा",
                checked = disableSocialAvatars,
                onCheckedChange = { disableSocialAvatars = it },
                tag = "toggle_disable_social_avatars"
            )
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))

            _KillSwitchToggleRow(
                title = "फ़ोर्स सेफ़ मोड (Force Safe Mode)",
                subtitle = "सक्रिय होने पर भारी एनिमेशन, रील्स व वेबव्यू कंपोनेंट्स सुरक्षित रूप से रोक दिए जाएंगे",
                checked = forceSafeMode,
                onCheckedChange = { forceSafeMode = it },
                tag = "toggle_force_safe_mode"
            )
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))

            var disableReferralPopup by remember(runtimeConfig.disableReferralPopup) { mutableStateOf(runtimeConfig.disableReferralPopup) }
            _KillSwitchToggleRow(
                title = "रेफ़र और कमाएँ पॉपअप बंद करें (Disable Refer & Earn Popup)",
                subtitle = "सक्रिय होने पर लॉगिन या बायो-डाटा अपडेट के बाद रेफ़र & अर्न ऑटो-पॉपअप नहीं खुलेगा",
                checked = disableReferralPopup,
                onCheckedChange = { disableReferralPopup = it },
                tag = "toggle_disable_referral_popup"
            )

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

            // Action Buttons: Save & Clear Cache Nonce
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        isSaving = true
                        samajViewModel.triggerRemoteCacheClearNonce { res ->
                            isSaving = false
                            res.onSuccess { nonce ->
                                statusMessage = "✅ कैश साफ़ करने का सिग्नल भेजा गया (Nonce: $nonce)"
                                Toast.makeText(context, "कैश साफ़ हो गया!", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                statusMessage = "❌ त्रुटि: ${err.message}"
                            }
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, DeepSaffron),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_remote_clear_cache")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("कैश साफ़ करें", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                }

                Button(
                    onClick = {
                        isSaving = true
                        val updated = runtimeConfig.copy(
                            disableOfficialAppCard = disableOfficialApp,
                            disableSocialAvatars = disableSocialAvatars,
                            forceSafeMode = forceSafeMode,
                            disableReferralPopup = disableReferralPopup
                        )
                        samajViewModel.saveAppRuntimeConfig(updated, auditSummary = "Updated Kill-Switch & Recovery Toggles") { res ->
                            isSaving = false
                            res.onSuccess {
                                statusMessage = "✅ किल-स्विच सेटिंग्स सफलतापूर्वक सहेजी गईं!"
                                Toast.makeText(context, "सेव हो गया!", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                statusMessage = "❌ सेव नहीं हो सका: ${err.message}"
                            }
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_kill_switches")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("सहेज रहा है...", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("किल-स्विच सहेजें", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            statusMessage?.let { msg ->
                Surface(
                    color = if (msg.startsWith("✅")) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (msg.startsWith("✅")) EmeraldVerified else AlertCrimson)
                ) {
                    Text(
                        text = msg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (msg.startsWith("✅")) EmeraldVerified else AlertCrimson,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun _KillSwitchToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextDarkBrown)
            Text(text = subtitle, fontSize = 10.5.sp, color = TextMutedBrown)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AlertCrimson
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
