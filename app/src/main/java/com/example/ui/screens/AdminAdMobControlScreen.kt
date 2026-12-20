package com.example.ui.screens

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
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdCircuitBreakerStatus
import com.example.model.AdType
import com.example.model.RemoteAdControlConfig
import com.example.ui.components.AdConfig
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

@Composable
fun AdminAdMobControlCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    val remoteConfig = uiState.adControlConfig
    val circuitStatuses by SafeAdManager.circuitStatusesFlow.collectAsState()

    LaunchedEffect(context) {
        SafeAdManager.refreshCircuitStatuses(context)
    }

    var bannerIdInput by remember(remoteConfig.bannerAdUnitId) {
        mutableStateOf(remoteConfig.bannerAdUnitId)
    }
    var interstitialIdInput by remember(remoteConfig.interstitialAdUnitId) {
        mutableStateOf(remoteConfig.interstitialAdUnitId)
    }
    var nativeIdInput by remember(remoteConfig.nativeAdUnitId) {
        mutableStateOf(remoteConfig.nativeAdUnitId)
    }
    var cooldownMinutesInput by remember(remoteConfig.autoRecoveryCooldownMinutes) {
        mutableStateOf(remoteConfig.safeCooldownMinutes().toString())
    }
    var validationBanner by remember { mutableStateOf<String?>(null) }

    val isBannerIdValid = bannerIdInput.isBlank() || AdConfig.isValidAdUnitId(bannerIdInput)
    val isInterstitialIdValid = interstitialIdInput.isBlank() || AdConfig.isValidAdUnitId(interstitialIdInput)
    val isNativeIdValid = nativeIdInput.isBlank() || AdConfig.isValidAdUnitId(nativeIdInput)
    val parsedCooldown = cooldownMinutesInput.trim().toIntOrNull()
    val isCooldownValid = parsedCooldown != null && parsedCooldown in 5..1440

    val resolvedStatuses = if (circuitStatuses.isNotEmpty()) {
        circuitStatuses
    } else {
        SafeAdManager.getCircuitBreakerStatuses(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_admob_control_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdUnits,
                                    contentDescription = "AdMob Control",
                                    tint = BrightGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AdMob रिमोट कंट्रोल",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Firestore: admin_config/ad_control • Auto Circuit Breaker",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = { SafeAdManager.refreshCircuitStatuses(context) },
                        modifier = Modifier.testTag("ad_control_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Circuit Status",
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
                                    "चालू — सभी सक्रिय विज्ञापन यूनिट दिखाए जाएंगे"
                                } else {
                                    "बंद — ऐप में कोई भी विज्ञापन लोड नहीं होगा"
                                },
                                color = if (remoteConfig.masterAdsEnabled) Color(0xFFA5D6A7) else Color(0xFFFFAB91),
                                fontSize = 11.5.sp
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
            }
        }

        // 2. Per-Type Controls & Safe Ad Unit ID Editors
        _AdTypeControlCard(
            adType = AdType.BANNER,
            enabled = remoteConfig.bannerEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled,
            adUnitId = bannerIdInput,
            isValidId = isBannerIdValid,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.BANNER },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.BANNER, it) },
            onAdUnitIdChange = {
                bannerIdInput = it
                validationBanner = null
            },
            onResetCircuit = { samajViewModel.resetAdCircuitBreakerRemote(AdType.BANNER) }
        )

        _AdTypeControlCard(
            adType = AdType.INTERSTITIAL,
            enabled = remoteConfig.interstitialEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled,
            adUnitId = interstitialIdInput,
            isValidId = isInterstitialIdValid,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.INTERSTITIAL },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.INTERSTITIAL, it) },
            onAdUnitIdChange = {
                interstitialIdInput = it
                validationBanner = null
            },
            onResetCircuit = { samajViewModel.resetAdCircuitBreakerRemote(AdType.INTERSTITIAL) }
        )

        _AdTypeControlCard(
            adType = AdType.NATIVE,
            enabled = remoteConfig.nativeEnabled,
            masterEnabled = remoteConfig.masterAdsEnabled,
            adUnitId = nativeIdInput,
            isValidId = isNativeIdValid,
            circuitStatus = resolvedStatuses.firstOrNull { it.adType == AdType.NATIVE },
            onToggleEnabled = { samajViewModel.toggleAdTypeRemote(AdType.NATIVE, it) },
            onAdUnitIdChange = {
                nativeIdInput = it
                validationBanner = null
            },
            onResetCircuit = { samajViewModel.resetAdCircuitBreakerRemote(AdType.NATIVE) }
        )

        // 3. Auto-Recovery Cooldown & Save / Reset Card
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
                        text = "ऑटो-रिकवरी कूलडाउन (Circuit Breaker)",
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
                    label = { Text("कूलडाउन समय (मिनट, 5–1440)") },
                    supportingText = {
                        Text(
                            text = if (isCooldownValid) {
                                "डिफ़ॉल्ट: 30 मिनट। एरर के बाद यह विज्ञापन स्वतः इतने मिनट बाद पुनः टेस्ट-लोड होगा।"
                            } else {
                                "कृपया 5 से 1440 के बीच संख्या दर्ज करें।"
                            },
                            color = if (isCooldownValid) TextMutedBrown else AlertCrimson,
                            fontSize = 11.sp
                        )
                    },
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

                if (!validationBanner.isNullOrBlank()) {
                    Surface(
                        color = AlertCrimson.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = validationBanner.orEmpty(),
                                color = AlertCrimson,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (!isBannerIdValid || !isInterstitialIdValid || !isNativeIdValid) {
                            validationBanner = "अमान्य Ad Unit ID प्रारूप! सही प्रारूप: ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX (या खाली छोड़ें)।"
                            return@Button
                        }
                        if (!isCooldownValid) {
                            validationBanner = "कृपया 5 से 1440 मिनट के बीच मान्य कूलडाउन समय दर्ज करें।"
                            return@Button
                        }
                        val updated = RemoteAdControlConfig(
                            masterAdsEnabled = remoteConfig.masterAdsEnabled,
                            bannerEnabled = remoteConfig.bannerEnabled,
                            bannerAdUnitId = bannerIdInput.trim(),
                            interstitialEnabled = remoteConfig.interstitialEnabled,
                            interstitialAdUnitId = interstitialIdInput.trim(),
                            nativeEnabled = remoteConfig.nativeEnabled,
                            nativeAdUnitId = nativeIdInput.trim(),
                            autoRecoveryCooldownMinutes = parsedCooldown ?: 30,
                            circuitResetNonce = remoteConfig.circuitResetNonce
                        )
                        samajViewModel.saveRemoteAdControlConfig(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ad_control_save_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AdMob कॉन्फ़िगरेशन सहेजें",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = { samajViewModel.resetAdCircuitBreakerRemote(null) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, DeepSaffron),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ad_control_reset_all_breakers_btn")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = DeepSaffron, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "सभी सर्किट ब्रेकर रीसेट व टेस्ट-लोड करें",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun _AdTypeControlCard(
    adType: AdType,
    enabled: Boolean,
    masterEnabled: Boolean,
    adUnitId: String,
    isValidId: Boolean,
    circuitStatus: AdCircuitBreakerStatus?,
    onToggleEnabled: (Boolean) -> Unit,
    onAdUnitIdChange: (String) -> Unit,
    onResetCircuit: () -> Unit
) {
    val isTripped = circuitStatus?.isDisabledNow == true
    val crashCount = circuitStatus?.crashCount ?: 0
    val remainingMin = circuitStatus?.remainingMinutes ?: 0
    val borderColor = when {
        isTripped -> AlertCrimson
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
                            isTripped -> "⚠️ सर्किट ब्रेकर सक्रिय ($remainingMin मिनट शेष • एरर: $crashCount)"
                            !masterEnabled -> "मास्टर विज्ञापन बंद है"
                            enabled -> "सक्रिय (एरर काउंट: $crashCount)"
                            else -> "रिमोटली बंद"
                        },
                        fontSize = 11.5.sp,
                        color = when {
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
                    color = if (isTripped) AlertCrimson.copy(alpha = 0.08f) else SoftGoldCream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isTripped) AlertCrimson.copy(alpha = 0.4f) else HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isTripped) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isTripped) AlertCrimson else DeepSaffron,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTripped) {
                                    "स्वतः सुरक्षित बंद • $remainingMin मिनट बाद री-एनेबल होगा"
                                } else {
                                    "दर्ज एरर: $crashCount"
                                },
                                fontSize = 11.sp,
                                color = if (isTripped) AlertCrimson else TextDarkBrown,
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

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.25f))

            OutlinedTextField(
                value = adUnitId,
                onValueChange = onAdUnitIdChange,
                label = { Text("कस्टम Ad Unit ID (वैकल्पिक)") },
                placeholder = { Text("ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX", fontSize = 11.5.sp) },
                supportingText = {
                    Text(
                        text = if (isValidId) {
                            if (adUnitId.isBlank()) "खाली रहने पर डिफ़ॉल्ट सुरक्षित ID उपयोग होगी।" else "मान्य AdMob Ad Unit ID।"
                        } else {
                            "अमान्य प्रारूप! अनदेखा किया जाएगा ताकि ऐप क्रैश न हो।"
                        },
                        color = if (isValidId) TextMutedBrown else AlertCrimson,
                        fontSize = 10.5.sp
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
