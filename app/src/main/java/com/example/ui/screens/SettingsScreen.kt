package com.example.ui.screens

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.WebSocketConnectionStatus
import com.example.model.AdminRole
import com.example.model.AppLanguage
import com.example.model.MemberGender
import com.example.ui.components.AccountDeletionAndPrivacyComplianceCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState

@Composable
fun SettingsScreen(
    uiState: SamajUiState,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onReconnectWebSocket: () -> Unit,
    onForceRefresh: () -> Unit,
    onOpenProfileGenderSetup: () -> Unit,
    onOpenDigitalIdCard: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDeleteAccountAndData: () -> Unit,
    onSignOut: () -> Unit,
    onOpenBlueTickSubscription: () -> Unit = {},
    onCheckForPlayUpdate: ((String) -> Unit) -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = uiState.localizedStrings
    val ws = uiState.wsSnapshot

    val locationGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val grantedAny = result.values.any { it }
        Toast.makeText(
            context,
            if (grantedAny) "✅ अनुमतियाँ सक्रिय हो गईं!" else "आप फ़ोन सेटिंग्स से अनुमतियाँ चालू कर सकते हैं।",
            Toast.LENGTH_SHORT
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .testTag("settings_screen_root")
    ) {
        // Header Bar
        Surface(
            color = RoyalMaroon,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon, DeepSaffron))
                    )
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.settingsTitle,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "${uiState.currentUser.fullName.ifBlank { "समाज सदस्य" }} • ${uiState.selectedLanguage.nativeName}",
                        color = SoftGoldCream,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. STATE / REGION MULTI-LANGUAGE SWITCHER
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.5.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_language_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = SaffronPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = strings.languageTitle,
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = strings.languageSubtitle,
                                    color = TextMutedBrown,
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        HorizontalDivider(color = HeritageGold.copy(alpha = 0.4f))

                        val languageRows = AppLanguage.entries.chunked(2)
                        languageRows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { lang ->
                                    val selected = uiState.selectedLanguage == lang
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectLanguage(lang) }
                                            .testTag("settings_lang_${lang.code}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SaffronPrimary else SoftGoldCream.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            width = if (selected) 1.6.dp else 1.dp,
                                            color = if (selected) DeepMaroon else HeritageGold
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = lang.nativeName,
                                                    color = if (selected) Color.White else RoyalMaroon,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = BrightGold,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = lang.regionTag,
                                                color = if (selected) SoftGoldCream else TextMutedBrown,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 2. REAL-TIME WEBSOCKET & FIREBASE LIVE SYNC DIAGNOSTICS
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.3.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_websocket_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = PrivacyGreen,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = "रियल-टाइम WebSocket व लाइव सिंक",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PrivacyGreenTint
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (ws.isLiveChannelReady || ws.status == WebSocketConnectionStatus.CONNECTED) {
                                                    Color(0xFF00C853)
                                                } else {
                                                    Color(0xFFF57C00)
                                                }
                                            )
                                    )
                                    Text(
                                        text = if (ws.isWebSocketTransportActive) "WebSocket + Live" else "Firebase Live",
                                        color = PrivacyGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }

                        Text(
                            text = "स्थिति: ${ws.lastEventSummary}\nअंतिम सिंक: ${ws.lastSyncTimeLabel} • हार्टबीट पिंग: ${ws.heartbeatCount}",
                            color = TextDarkBrown,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReconnectWebSocket,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_ws_reconnect_btn"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, SaffronPrimary)
                            ) {
                                Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp), tint = SaffronPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WebSocket रीकनेक्ट", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RoyalMaroon)
                            }
                            Button(
                                onClick = onForceRefresh,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_force_refresh_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.refreshNow, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. PROFILE GENDER & SECONDARY COMMUNITY TOOLS (Moved out of Home for Clean UI)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.3.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "प्रोफ़ाइल, पहचान पत्र व उपयोगिताएं",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

                        // Gender & Profile Bio-Data Setup
                        val genderStatus = when (uiState.currentUser.gender) {
                            MemberGender.MALE -> "🔒 ${strings.genderMale} (लॉक्ड • बदला नहीं जा सकता)"
                            MemberGender.FEMALE -> "🔒 ${strings.genderFemale} (लॉक्ड • बदला नहीं जा सकता)"
                            MemberGender.UNSPECIFIED -> "⚠️ जेंडर चयनित नहीं — अभी चुनें"
                        }
                        _SettingsActionRow(
                            icon = Icons.Default.Person,
                            title = "प्रोफ़ाइल व बायो-डेटा जेंडर सेटिंग",
                            subtitle = genderStatus,
                            onClick = onOpenProfileGenderSetup,
                            testTag = "settings_profile_gender_row"
                        )

                        _SettingsActionRow(
                            icon = Icons.Default.Badge,
                            title = "डिजिटल समाज पहचान पत्र (ID Card)",
                            subtitle = "QR सत्यापित डिजिटल सदस्यता कार्ड देखें",
                            onClick = {
                                onBack()
                                onOpenDigitalIdCard()
                            },
                            testTag = "settings_digital_id_row"
                        )

                        val isBlueTickActive = uiState.currentUser.isBlueTickActive()
                        _SettingsActionRow(
                            icon = Icons.Default.Verified,
                            title = "ब्लू टिक वेरिफिकेशन प्लान (Blue Tick)",
                            subtitle = if (isBlueTickActive) {
                                "✓ सक्रिय (${uiState.currentUser.blueTickPlanName.ifBlank { "Verified" }} • ${uiState.currentUser.blueTickRemainingDays()} दिन शेष)"
                            } else {
                                "वैकल्पिक — 1 माह / 6 माह / 1 वर्ष प्लान देखें"
                            },
                            onClick = {
                                onOpenBlueTickSubscription()
                            },
                            testTag = "settings_blue_tick_row"
                        )

                        _SettingsActionRow(
                            icon = Icons.Default.Share,
                            title = strings.shareAppLabel,
                            subtitle = "रेफरल कोड: ${uiState.currentUser.referralCode.ifBlank { "OAD" }}",
                            onClick = {
                                val appId = "com.aistudio.oadrajputsamaj.kxmzpq"
                                val shareUrl = "https://play.google.com/store/apps/details?id=$appId&referrer=${uiState.currentUser.referralCode}"
                                val shareText = "॥ जय सती शिरोमणि माता जसमा ओडन ॥\n\n" +
                                    "ओड राजपूत समाज के आधिकारिक ऐप से जुड़ें:\n📲 $shareUrl"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "ऐप शेयर करें"))
                            },
                            testTag = "settings_share_app_row"
                        )

                        // Permissions row (Location & Notifications)
                        _SettingsActionRow(
                            icon = if (locationGranted && notifGranted) Icons.Default.NotificationsActive else Icons.Default.LocationOn,
                            title = "लोकेशन व नोटिफिकेशन अनुमतियाँ",
                            subtitle = "लोकेशन: ${if (locationGranted) "चालू ✓" else "बंद"} • नोटिफिकेशन: ${if (notifGranted) "चालू ✓" else "बंद"}",
                            onClick = {
                                val perms = buildList {
                                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }.toTypedArray()
                                permissionsLauncher.launch(perms)
                            },
                            testTag = "settings_permissions_row"
                        )

                        val canFullScreenCallAlert = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            runCatching {
                                (context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)
                                    ?.canUseFullScreenIntent() == true
                            }.getOrDefault(false)
                        } else {
                            true
                        }
                        _SettingsActionRow(
                            icon = Icons.Default.NotificationsActive,
                            title = "लॉक-स्क्रीन इनकमिंग कॉल अलर्ट (Full-Screen Call Alerts)",
                            subtitle = if (canFullScreenCallAlert) {
                                "✅ सक्रिय — फोन लॉक होने पर भी कॉल स्क्रीन व रिंगटोन दिखेगी"
                            } else {
                                "⚠️ लॉक स्क्रीन पर रिंग व कॉल दिखाने हेतु अनुमति चालू करें"
                            },
                            onClick = {
                                val opened = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                                Uri.parse("package:${context.packageName}")
                                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                        true
                                    }.getOrDefault(false)
                                } else {
                                    false
                                }
                                if (!opened) {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    }
                                }
                            },
                            testTag = "settings_fullscreen_call_alert_row"
                        )

                        _SettingsActionRow(
                            icon = Icons.Default.SystemUpdate,
                            title = "गूगल प्ले ऐप अपडेट जाँचें (Check Update)",
                            subtitle = "वर्तमान संस्करण: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                            onClick = {
                                onCheckForPlayUpdate { statusMsg ->
                                    Toast.makeText(context, statusMsg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            testTag = "settings_check_update_row"
                        )

                        _SettingsActionRow(
                            icon = Icons.Default.Shield,
                            title = "बाल सुरक्षा मानक नीति (Child Safety Standards)",
                            subtitle = "CSAE शून्य-सहिष्णुता नीति व रिपोर्टिंग दिशानिर्देश (Online Policy)",
                            onClick = {
                                runCatching {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(com.example.ui.components.CHILD_SAFETY_STANDARDS_URL)
                                    ).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                            testTag = "settings_child_safety_policy_row"
                        )

                        if (uiState.adminRole != AdminRole.NONE) {
                            _SettingsActionRow(
                                icon = Icons.Default.AdminPanelSettings,
                                title = strings.adminPortalLabel,
                                subtitle = uiState.adminRole.hindiTitle,
                                onClick = {
                                    onBack()
                                    onOpenAdminPortal()
                                },
                                testTag = "settings_admin_portal_row"
                            )
                        }
                    }
                }
            }

            // 4. GOOGLE PLAY PRIVACY POLICY & ACCOUNT DELETION
            item {
                AccountDeletionAndPrivacyComplianceCard(
                    onOpenPrivacyPolicyDialog = onOpenPrivacyPolicy,
                    onConfirmDeleteAccountAndData = {
                        onBack()
                        onDeleteAccountAndData()
                    }
                )
            }

            // 5. SIGN OUT & VERSION INFO
            item {
                OutlinedButton(
                    onClick = {
                        onBack()
                        onSignOut()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFC62828)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.signOutLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGoldCream.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Oad Rajput Samaj • v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            color = TextMutedBrown,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun _SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SoftGoldCream.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CardPureWhite,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextDarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = subtitle,
                    color = TextMutedBrown,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
