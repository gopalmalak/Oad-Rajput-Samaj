package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FirebaseSamajRepository
import com.example.model.AppRemoteControlConfig
import com.example.model.CrashMonitorHelper
import com.example.model.ErrorGroupSummary
import com.example.utils.CrashDiagnosticReport
import com.example.utils.CrashLogger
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCrashMonitorCard(
    uiState: SamajUiState,
    samajViewModel: SamajViewModel
) {
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf("UNRESOLVED") } // "ALL", "UNRESOLVED", "RESOLVED"
    var selectedFeatureFilter by remember { mutableStateOf("ALL") }
    var activeQuickFixGroup by remember { mutableStateOf<ErrorGroupSummary?>(null) }
    var liveCrashLogs by remember { mutableStateOf<List<CrashDiagnosticReport>>(emptyList()) }
    var crashLogLoadError by remember { mutableStateOf<String?>(null) }

    var primaryCrashLogs by remember { mutableStateOf<List<CrashDiagnosticReport>>(emptyList()) }
    var legacyCrashLogs by remember { mutableStateOf<List<CrashDiagnosticReport>>(emptyList()) }
    var localCrashLogs by remember { mutableStateOf<List<CrashDiagnosticReport>>(emptyList()) }

    fun rebuildMergedCrashLogs(
        primary: List<CrashDiagnosticReport>,
        legacy: List<CrashDiagnosticReport>,
        local: List<CrashDiagnosticReport>
    ): List<CrashDiagnosticReport> {
        val byId = LinkedHashMap<String, CrashDiagnosticReport>()
        (primary + legacy + local)
            .filterNot { CrashLogger.isTestHarnessReport(it) }
            .forEach { report ->
                val key = report.id.ifBlank { "${report.timestampMillis}_${report.locationLabel}" }
                val existing = byId[key]
                if (existing == null || (report.resolved && !existing.resolved)) {
                    byId[key] = report
                }
            }
        return byId.values.sortedByDescending { it.timestampMillis }
    }

    // Strict Super Admin access gate inside Admin Crash Monitor
    if (!uiState.isCurrentUserVerifiedSuperAdmin && uiState.adminRole != com.example.model.AdminRole.SUPER_ADMIN) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.2.dp, AlertCrimson.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "यह क्रैश डायग्नोस्टिक सेंटर केवल सत्यापित सुपर एडमिन के लिए उपलब्ध है।",
                color = AlertCrimson,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    // Live Firestore listeners for `crash_logs` + legacy `app_crash_logs`, merged with local CrashLogger reports
    DisposableEffect(context) {
        val initialLocal = CrashLogger.getLocalCrashReports(context)
        localCrashLogs = initialLocal
        liveCrashLogs = rebuildMergedCrashLogs(emptyList(), emptyList(), initialLocal)

        val registrations = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()
        runCatching {
            CrashLogger.flushPendingLogs()
            val db = FirebaseSamajRepository.getFirestoreInstance(context)

            val primaryReg = db.collection(CrashLogger.COLLECTION_CRASH_LOGS)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        crashLogLoadError = error.localizedMessage ?: "crash_logs पढ़ने में त्रुटि"
                        return@addSnapshotListener
                    }
                    crashLogLoadError = null
                    val remoteList = snapshot?.documents
                        ?.mapNotNull { CrashLogger.parseCrashLogDocument(it) }
                        .orEmpty()
                    val latestLocal = CrashLogger.getLocalCrashReports(context)
                    primaryCrashLogs = remoteList
                    localCrashLogs = latestLocal
                    liveCrashLogs = rebuildMergedCrashLogs(primaryCrashLogs, legacyCrashLogs, localCrashLogs)
                }
            registrations.add(primaryReg)

            val legacyReg = db.collection(CrashLogger.COLLECTION_LEGACY_CRASH_LOGS)
                .limit(50)
                .addSnapshotListener { snapshot, _ ->
                    val legacyList = snapshot?.documents
                        ?.mapNotNull { CrashLogger.parseCrashLogDocument(it) }
                        .orEmpty()
                    val latestLocal = CrashLogger.getLocalCrashReports(context)
                    legacyCrashLogs = legacyList
                    localCrashLogs = latestLocal
                    liveCrashLogs = rebuildMergedCrashLogs(primaryCrashLogs, legacyCrashLogs, localCrashLogs)
                }
            registrations.add(legacyReg)
        }

        onDispose {
            registrations.forEach { reg -> runCatching { reg.remove() } }
        }
    }

    val currentVersionCode = com.example.BuildConfig.VERSION_CODE
    var selectedVersionTab by remember { mutableStateOf("CURRENT") } // "CURRENT", "OLD", "ALL"

    fun isCurrentVersionReport(appVersion: String): Boolean {
        val parsed = CrashLogger.extractVersionCodeFromAppVersion(appVersion)
        if (parsed != null) return parsed >= currentVersionCode
        if (appVersion.isBlank()) return true
        return appVersion.contains(currentVersionCode.toString())
    }

    val productionErrorLogs = remember(uiState.appErrorLogs) {
        CrashMonitorHelper.filterProductionErrors(uiState.appErrorLogs)
    }

    val versionFilteredProductionErrors = remember(productionErrorLogs, selectedVersionTab) {
        productionErrorLogs.filter { err ->
            val isCurr = isCurrentVersionReport(err.appVersion)
            when (selectedVersionTab) {
                "CURRENT" -> isCurr
                "OLD" -> !isCurr
                else -> true
            }
        }
    }

    val versionFilteredCrashLogs = remember(liveCrashLogs, selectedVersionTab) {
        liveCrashLogs.filter { report ->
            val isCurr = isCurrentVersionReport(report.appVersion)
            when (selectedVersionTab) {
                "CURRENT" -> isCurr
                "OLD" -> !isCurr
                else -> true
            }
        }
    }

    val ignoredTestNoiseCount = remember(uiState.appErrorLogs, productionErrorLogs, primaryCrashLogs, legacyCrashLogs, localCrashLogs) {
        val ignoredErrors = (uiState.appErrorLogs.size - productionErrorLogs.size).coerceAtLeast(0)
        val ignoredCrashReports = (primaryCrashLogs + legacyCrashLogs + localCrashLogs)
            .distinctBy { it.id.ifBlank { "${it.timestampMillis}_${it.locationLabel}" } }
            .count { CrashLogger.isTestHarnessReport(it) }
        ignoredErrors + ignoredCrashReports
    }
    val allGroups = remember(versionFilteredProductionErrors) {
        CrashMonitorHelper.groupErrors(versionFilteredProductionErrors)
    }
    val totalErrors = versionFilteredProductionErrors.size + versionFilteredCrashLogs.size
    val unresolvedErrors = remember(versionFilteredProductionErrors, versionFilteredCrashLogs) {
        versionFilteredProductionErrors.count { !it.resolved } + versionFilteredCrashLogs.count { !it.resolved }
    }
    val affectedModules = remember(allGroups, versionFilteredCrashLogs) {
        (allGroups.filter { it.unresolvedCount > 0 }.map { it.featureName } +
            versionFilteredCrashLogs.filter { !it.resolved }.map { it.featureName }).distinct()
    }
    val availableFeatures = remember(allGroups) {
        (listOf("ALL") + allGroups.map { it.featureName }.distinct().sorted())
    }
    val filteredGroups = remember(allGroups, statusFilter, selectedFeatureFilter) {
        allGroups.filter { grp ->
            val matchesStatus = when (statusFilter) {
                "UNRESOLVED" -> grp.unresolvedCount > 0
                "RESOLVED" -> grp.unresolvedCount == 0
                else -> true
            }
            val matchesFeature = selectedFeatureFilter == "ALL" ||
                grp.featureName.equals(selectedFeatureFilter, ignoreCase = true)
            matchesStatus && matchesFeature
        }
    }

    val filteredCrashLogs = remember(versionFilteredCrashLogs, statusFilter) {
        versionFilteredCrashLogs.filter { report ->
            when (statusFilter) {
                "UNRESOLVED" -> !report.resolved
                "RESOLVED" -> report.resolved
                else -> true
            }
        }
    }

    val controlConfig = uiState.appControlConfig
    val disabledFeatureKeys = controlConfig.disabledFeatures.filterValues { it }.keys.sorted()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_crash_monitor_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Royal Header Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = RoyalMaroon),
            border = BorderStroke(1.5.dp, BrightGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(DeepMaroon, RoyalMaroon))
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = BrightGold.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.BugReport,
                                    contentDescription = "Crash Monitor",
                                    tint = BrightGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "क्रैश व बग मॉनिटर (Live)",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Firestore: crash_logs • Local Reports • admin_config/app_control",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            CrashLogger.flushPendingLogs()
                            samajViewModel.forceRefreshAllData(context)
                        },
                        modifier = Modifier.testTag("crash_monitor_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Errors",
                            tint = BrightGold
                        )
                    }
                }

                // KPI Summary Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    _CrashKpiTile(
                        label = "कुल लॉग",
                        value = totalErrors.toString(),
                        accent = BrightGold,
                        modifier = Modifier.weight(1f)
                    )
                    _CrashKpiTile(
                        label = "सक्रिय बग",
                        value = unresolvedErrors.toString(),
                        accent = if (unresolvedErrors > 0) Color(0xFFFF8A80) else Color(0xFF81C784),
                        modifier = Modifier.weight(1f)
                    )
                    _CrashKpiTile(
                        label = "प्रभावित मॉड्यूल",
                        value = affectedModules.size.toString(),
                        accent = Color(0xFFFFD54F),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // वर्शन-वाइज क्रैश फ़िल्टर व पुराने वर्शन के लॉग्स हटाने का एक्शन
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "वर्शन-वाइज क्रैश फ़िल्टर (Version Filter)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = RoyalMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedVersionTab == "CURRENT",
                        onClick = { selectedVersionTab = "CURRENT" },
                        label = { Text("वर्तमान वर्शन ($currentVersionCode)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedVersionTab == "OLD",
                        onClick = { selectedVersionTab = "OLD" },
                        label = { Text("पुराने वर्शन (<$currentVersionCode)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedVersionTab == "ALL",
                        onClick = { selectedVersionTab = "ALL" },
                        label = { Text("सभी", fontSize = 11.sp) },
                        modifier = Modifier.weight(0.6f)
                    )
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            val db = FirebaseSamajRepository.getFirestoreInstance(context)
                            listOf(CrashLogger.COLLECTION_CRASH_LOGS, CrashLogger.COLLECTION_LEGACY_CRASH_LOGS, CrashLogger.COLLECTION_ERROR_LOGS).forEach { col ->
                                db.collection(col).get().addOnSuccessListener { qs ->
                                    val batch = db.batch()
                                    var count = 0
                                    qs.documents.forEach { doc ->
                                        val ver = doc.getString("appVersion").orEmpty()
                                        if (!isCurrentVersionReport(ver)) {
                                            batch.delete(doc.reference)
                                            count++
                                        }
                                    }
                                    if (count > 0) {
                                        batch.commit().addOnSuccessListener {
                                            Log.i("AdminCrashMonitor", "Deleted $count old version crash docs from $col")
                                        }
                                    }
                                }
                            }
                            CrashLogger.clearOldVersionReports(context, currentVersionCode)
                            localCrashLogs = CrashLogger.getLocalCrashReports(context)
                            liveCrashLogs = rebuildMergedCrashLogs(primaryCrashLogs, legacyCrashLogs, localCrashLogs)
                            Toast.makeText(context, "पुराने वर्शन के सभी क्रैश लॉग्स हटा दिए गए!", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(context, "त्रुटि: ${err.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, AlertCrimson),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("पुराने वर्शन के लॉग्स हटाएँ (Clear Old Version Logs)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. Remote App Control / Safe Mode Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.dp, if (controlConfig.safeModeEnabled) AlertCrimson else HeritageGold),
            modifier = Modifier.fillMaxWidth()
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = if (controlConfig.safeModeEnabled) AlertCrimson else RoyalMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "रिमोट Safe Mode नियंत्रण",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = TextDarkBrown
                            )
                            Text(
                                text = if (controlConfig.safeModeEnabled) {
                                    "सक्रिय: सभी उपयोगकर्ताओं के लिए सुरक्षित मोड चालू है"
                                } else {
                                    "बंद: ऐप सामान्य रूप से संचालित हो रहा है"
                                },
                                fontSize = 11.5.sp,
                                color = if (controlConfig.safeModeEnabled) AlertCrimson else TextMutedBrown
                            )
                        }
                    }
                    Switch(
                        checked = controlConfig.safeModeEnabled,
                        onCheckedChange = { samajViewModel.toggleRemoteSafeMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AlertCrimson
                        ),
                        modifier = Modifier.testTag("crash_monitor_global_safe_mode_switch")
                    )
                }

                if (disabledFeatureKeys.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        disabledFeatureKeys.forEach { featureKey ->
                            Surface(
                                color = AlertCrimson.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable {
                                    samajViewModel.toggleRemoteFeatureDisabled(featureKey, false)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⛔ $featureKey बंद (चालू करें)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AlertCrimson
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { samajViewModel.triggerRemoteCacheClearForAllUsers() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeepSaffron),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("crash_monitor_remote_cache_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "अगले ओपन पर सभी उपयोगकर्ताओं का कैश साफ करें",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        // 3. Status Filter Row
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "UNRESOLVED" to "सक्रिय (${allGroups.count { it.unresolvedCount > 0 }})",
                "ALL" to "सभी (${allGroups.size})",
                "RESOLVED" to "हल हो चुके (${allGroups.count { it.unresolvedCount == 0 }})"
            ).forEach { (key, label) ->
                val selected = statusFilter == key
                FilterChip(
                    selected = selected,
                    onClick = { statusFilter = key },
                    label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalMaroon,
                        selectedLabelColor = BrightGold,
                        containerColor = CardPureWhite,
                        labelColor = TextDarkBrown
                    ),
                    border = BorderStroke(1.dp, if (selected) BrightGold else HeritageGold)
                )
            }
        }

        // Feature/Module Filter Chips
        if (availableFeatures.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableFeatures.forEach { feat ->
                    val selected = selectedFeatureFilter == feat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFeatureFilter = feat },
                        label = {
                            Text(
                                text = if (feat == "ALL") "सभी मॉड्यूल" else feat,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = WarmSandSurface,
                            labelColor = TextDarkBrown
                        ),
                        border = BorderStroke(1.dp, if (selected) DeepSaffron else HeritageGold.copy(alpha = 0.6f))
                    )
                }
            }
        }

        // 3B. Live Structured Crash Diagnostic Reports (`app_crash_logs`)
        if (filteredCrashLogs.isNotEmpty() || !crashLogLoadError.isNullOrBlank()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
                border = BorderStroke(1.2.dp, AlertCrimson.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_app_crash_logs_section")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Live Crash Diagnostics",
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "लाइव क्रैश रिपोर्ट (crash_logs + Local)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = RoyalMaroon
                            )
                        }
                        Surface(
                            color = AlertCrimson,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = filteredCrashLogs.size.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (!crashLogLoadError.isNullOrBlank()) {
                        Text(
                            text = "सूचना: ${crashLogLoadError.orEmpty()}",
                            fontSize = 11.5.sp,
                            color = AlertCrimson
                        )
                    }

                    filteredCrashLogs.forEach { report ->
                        _StructuredCrashDiagnosticCard(
                            report = report,
                            onCopyFix = { promptText ->
                                copyPromptToClipboard(context, promptText)
                            },
                            onToggleResolved = { resolved ->
                                CrashLogger.markCrashLogResolved(context, report.id, resolved) { res ->
                                    res.onSuccess {
                                        liveCrashLogs = liveCrashLogs.map {
                                            if (it.id == report.id) it.copy(resolved = resolved) else it
                                        }
                                        Toast.makeText(
                                            context,
                                            if (resolved) "क्रैश हल चिह्नित किया गया ✅" else "क्रैश पुनः सक्रिय किया गया",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }.onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            "अपडेट त्रुटि: ${err.localizedMessage ?: "पुनः प्रयास करें"}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // 4. Error Group Cards or Empty State
        if (filteredGroups.isEmpty() && filteredCrashLogs.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (productionErrorLogs.isEmpty() && liveCrashLogs.isEmpty()) {
                            "कोई क्रैश या एरर रिपोर्ट नहीं मिली"
                        } else {
                            "इस फ़िल्टर में कोई सक्रिय एरर नहीं है"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = RoyalMaroon
                    )
                    if (ignoredTestNoiseCount > 0) {
                        Text(
                            text = "Robolectric / टेस्ट-हार्नेस शोर फ़िल्टर्ड: $ignoredTestNoiseCount",
                            fontSize = 11.sp,
                            color = TextMutedBrown
                        )
                    }
                    Text(
                        text = "CrashLogger बैकग्राउंड में सक्रिय है। जैसे ही कोई क्रैश या त्रुटि होगी, सटीक फ़ाइल/लाइन और Hindi कारण यहाँ तुरंत दिखेगा।",
                        fontSize = 12.sp,
                        color = TextMutedBrown
                    )
                }
            }
        } else {
            filteredGroups.forEach { group ->
                _CrashErrorGroupCard(
                    group = group,
                    controlConfig = controlConfig,
                    onOpenQuickFix = { activeQuickFixGroup = group }
                )
            }
        }
    }

    // Quick Fix Action Dialog
    val dialogGroup = activeQuickFixGroup
    if (dialogGroup != null) {
        _CrashQuickFixDialog(
            group = dialogGroup,
            controlConfig = controlConfig,
            onDismiss = { activeQuickFixGroup = null },
            onToggleFeatureDisabled = { featureKey, disabled ->
                samajViewModel.toggleRemoteFeatureDisabled(featureKey, disabled)
            },
            onTriggerCacheClear = {
                samajViewModel.triggerRemoteCacheClearForAllUsers()
            },
            onMarkGroupResolved = { resolved ->
                samajViewModel.markCrashGroupResolved(dialogGroup.entries.map { it.id }, resolved)
                activeQuickFixGroup = null
            },
            onCopyAiStudioPrompt = { promptText ->
                copyPromptToClipboard(context, promptText)
            }
        )
    }
}

@Composable
private fun _CrashKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Black.copy(alpha = 0.24f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun _CrashErrorGroupCard(
    group: ErrorGroupSummary,
    controlConfig: AppRemoteControlConfig,
    onOpenQuickFix: () -> Unit
) {
    var expanded by remember(group.groupKey) { mutableStateOf(false) }
    val latest = group.latestError
    val isResolved = group.unresolvedCount == 0
    val isFeatureDisabled = controlConfig.isFeatureDisabled(group.featureName)
    val accentColor = when {
        isResolved -> EmeraldVerified
        group.hasUncaughtCrash -> AlertCrimson
        else -> DeepSaffron
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crash_error_card_${group.featureName}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = RoyalMaroon,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = group.featureName,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when {
                                isResolved -> "Resolved"
                                group.hasUncaughtCrash -> "CRASH"
                                else -> "ERROR"
                            },
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    if (isFeatureDisabled) {
                        Surface(
                            color = AlertCrimson,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "OFF",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Surface(
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "×${group.count}",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Screen name & Error message
            Text(
                text = "स्क्रीन: ${group.screenName}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = TextDarkBrown
            )
            Text(
                text = latest.message.ifBlank { "No message captured" },
                fontSize = 12.5.sp,
                color = if (isResolved) TextMutedBrown else AlertCrimson,
                fontWeight = FontWeight.Medium,
                maxLines = if (expanded) 12 else 3,
                overflow = TextOverflow.Ellipsis
            )

            // Meta line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (latest.appVersion.isNotBlank()) {
                    Text(
                        text = "v${latest.appVersion}",
                        fontSize = 11.sp,
                        color = TextMutedBrown
                    )
                }
                if (latest.deviceModel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = TextMutedBrown,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = latest.deviceModel,
                            fontSize = 11.sp,
                            color = TextMutedBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = latest.timestampLabelHindi,
                    fontSize = 11.sp,
                    color = TextMutedBrown
                )
            }

            // Expandable stack trace
            if (expanded && latest.stackTrace.isNotBlank()) {
                Surface(
                    color = Color(0xFF1D1013),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectionContainer {
                        Text(
                            text = latest.stackTrace.take(3500),
                            color = Color(0xFFFFD8A8),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (expanded) "छुपाएं" else "स्टैक ट्रेस",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon
                    )
                }

                Button(
                    onClick = onOpenQuickFix,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("crash_quick_fix_btn_${group.featureName}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quick Fix",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun _CrashQuickFixDialog(
    group: ErrorGroupSummary,
    controlConfig: AppRemoteControlConfig,
    onDismiss: () -> Unit,
    onToggleFeatureDisabled: (String, Boolean) -> Unit,
    onTriggerCacheClear: () -> Unit,
    onMarkGroupResolved: (Boolean) -> Unit,
    onCopyAiStudioPrompt: (String) -> Unit
) {
    val isFeatureDisabled = controlConfig.isFeatureDisabled(group.featureName)
    val isResolved = group.unresolvedCount == 0
    val fixPrompt = remember(group) { CrashMonitorHelper.buildAiStudioFixPrompt(group) }
    var promptCopied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.6.dp, HeritageGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("crash_quick_fix_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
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
                                text = "Quick Fix — ${group.featureName}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "स्क्रीन: ${group.screenName} (×${group.count})",
                                fontSize = 11.5.sp,
                                color = TextMutedBrown
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                // Action A: Remote Disable / Enable affected feature module (Safe Mode)
                Surface(
                    color = if (isFeatureDisabled) AlertCrimson.copy(alpha = 0.08f) else WarmSandSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isFeatureDisabled) AlertCrimson else HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "a) '${group.featureName}' मॉड्यूल रिमोटली बंद/चालू करें",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = TextDarkBrown
                            )
                            Text(
                                text = if (isFeatureDisabled) "वर्तमान में बंद (Safe Mode)" else "वर्तमान में चालू",
                                fontSize = 11.sp,
                                color = if (isFeatureDisabled) AlertCrimson else EmeraldVerified
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onToggleFeatureDisabled(group.featureName, !isFeatureDisabled) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFeatureDisabled) EmeraldVerified else AlertCrimson
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFeatureDisabled) "चालू करें" else "बंद करें",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Action B: Trigger remote cache clear on next app open
                OutlinedButton(
                    onClick = onTriggerCacheClear,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, DeepSaffron),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quick_fix_cache_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "b) रिमोट कैश-क्लियर फ्लैग भेजें (Next App Open)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                // Action C: Mark group as resolved / reopen
                Button(
                    onClick = { onMarkGroupResolved(!isResolved) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isResolved) SaffronPrimary else EmeraldVerified
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quick_fix_resolve_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isResolved) "c) पुनः सक्रिय (Reopen) करें" else "c) हल चिह्नित करें (Mark Resolved)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                HorizontalDivider(color = HeritageGold.copy(alpha = 0.45f))

                // Action D: Generate & Copy AI Studio Fix Prompt
                Text(
                    text = "d) AI Studio Fix Prompt (1-पेस्ट कोड सुधार):",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = RoyalMaroon
                )
                Surface(
                    color = Color(0xFF1D1013),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = fixPrompt,
                            color = Color(0xFFFFE4B5),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        onCopyAiStudioPrompt(fixPrompt)
                        promptCopied = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quick_fix_copy_prompt_btn")
                ) {
                    Icon(
                        imageVector = if (promptCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (promptCopied) "कॉपी हो गया! AI Studio में पेस्ट करें" else "AI Studio Fix Prompt कॉपी करें",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun _StructuredCrashDiagnosticCard(
    report: CrashDiagnosticReport,
    onCopyFix: (String) -> Unit,
    onToggleResolved: (Boolean) -> Unit
) {
    var expanded by remember(report.id) { mutableStateOf(false) }
    val promptText = remember(report) {
        report.aiStudioFixPrompt.ifBlank { CrashLogger.buildAiStudioFixPrompt(report) }
    }
    val accentColor = if (report.resolved) EmeraldVerified else AlertCrimson

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crash_diagnostic_card_${report.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // (a) Exact File & Line badge + Type badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = report.locationLabel,
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (report.resolved) EmeraldVerified else RoyalMaroon,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (report.resolved) "RESOLVED" else report.errorType,
                        color = if (report.resolved) Color.White else BrightGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Root Exception
            Text(
                text = buildString {
                    append("Caused by: ")
                    append(report.rootExceptionType)
                    if (report.rootExceptionMessage.isNotBlank()) {
                        append(": ")
                        append(report.rootExceptionMessage)
                    }
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AlertCrimson,
                maxLines = if (expanded) 8 else 2,
                overflow = TextOverflow.Ellipsis
            )

            // (b) Kaaran (Hindi)
            Surface(
                color = Color(0xFFFFF8E1),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "कारण (Kaaran):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Text(
                        text = report.kaaranHindi.ifBlank { "ऊपर दी गई फ़ाइल और लाइन नंबर पर त्रुटि हुई।" },
                        fontSize = 12.sp,
                        color = TextDarkBrown
                    )
                }
            }

            // (c) Kya Fix Karna Hai
            Surface(
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "क्या Fix करना है:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = report.kyaFixKarnaHaiHindi.ifBlank { "Copy Fix बटन से प्रॉम्प्ट कॉपी करके AI Studio में पेस्ट करें।" },
                        fontSize = 12.sp,
                        color = TextDarkBrown
                    )
                }
            }

            // Device / App / Thread / Time meta row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (report.appVersion.isNotBlank()) {
                    Text("v${report.appVersion}", fontSize = 10.5.sp, color = TextMutedBrown)
                }
                Text(
                    text = "${report.deviceModel} • ${report.threadName}",
                    fontSize = 10.5.sp,
                    color = TextMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(report.timestampLabelHindi(), fontSize = 10.5.sp, color = TextMutedBrown)
            }

            // Expandable full scrollable stack trace
            if (expanded && report.stackTrace.isNotBlank()) {
                Surface(
                    color = Color(0xFF1D1013),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = report.stackTrace.take(7500),
                            color = Color(0xFFFFD8A8),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 13.5.sp,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp)
                        )
                    }
                }
            }

            // Actions row: Stack trace toggle + Mark Resolved + Copy Fix button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Hide Stack Trace" else "Show Stack Trace",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (expanded) "छुपाएं" else "ट्रेस",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalMaroon
                    )
                }

                OutlinedButton(
                    onClick = { onToggleResolved(!report.resolved) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (report.resolved) DeepSaffron else EmeraldVerified),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (report.resolved) "पुनः खोलें" else "हल हुआ",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (report.resolved) DeepSaffron else EmeraldVerified
                    )
                }

                Button(
                    onClick = { onCopyFix(promptText) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("crash_log_copy_fix_btn_${report.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Fix Prompt",
                        tint = BrightGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Copy Fix Prompt for AI Studio",
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun copyPromptToClipboard(context: Context, text: String) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("AI Studio Fix Prompt", text))
        Toast.makeText(context, "AI Studio Fix Prompt कॉपी हो गया!", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, "कॉपी करने में समस्या आई", Toast.LENGTH_SHORT).show()
    }
}
