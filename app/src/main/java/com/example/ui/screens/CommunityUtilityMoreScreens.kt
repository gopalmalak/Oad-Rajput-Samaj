package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.utils.LiveGpsLocationHelper
import kotlinx.coroutines.launch
import java.util.Locale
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
import androidx.compose.ui.window.Dialog
import com.example.model.BloodDonorRecord
import com.example.model.BloodGroup
import com.example.model.BloodSosRequest
import com.example.model.CondolenceNotice
import com.example.model.GuidanceResourceItem
import com.example.model.LgdLocationRegistry
import com.example.model.SamajCalendarEvent
import com.example.model.SamajMentorProfile
import com.example.ui.components.RoyalMemberAvatar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.PrivacyGreen
import com.example.ui.theme.PrivacyGreenTint
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.viewmodel.SamajUiState

private val SosCrimson = Color(0xFFB71C1C)
private val SosDarkRed = Color(0xFF7F0000)
private val SosPaleRose = Color(0xFFFFEBEE)
private val SolemnSlateBg = Color(0xFFF5F3F0)
private val SolemnBorderGrey = Color(0xFF8D6E63)
private val SolemnHeaderDark = Color(0xFF3E2723)

// ============================================================================
// MODULE 3: EMERGENCY BLOOD DONOR NETWORK (आपातकालीन रक्तदान SOS)
// ============================================================================

@Composable
fun EmergencyBloodDonorSosSection(
    uiState: SamajUiState,
    onUpdateDonorStatus: (BloodGroup, Boolean) -> Unit,
    onSetBloodFilters: (BloodGroup?, String?, String?) -> Unit,
    onPostBloodSos: (
        patientName: String,
        hospitalName: String,
        district: String,
        stateName: String,
        bloodGroup: BloodGroup,
        unitsNeeded: Int,
        urgencyNote: String,
        contactPhone: String
    ) -> Unit,
    onStartSecretChat: () -> Unit = {},
    onStartSecretChatWithDonor: (BloodDonorRecord) -> Unit = {},
    onDispatchLiveEmergencyToDonor: (BloodDonorRecord) -> Unit = {},
    onOpenEmergencyRadar: () -> Unit = {},
    onLiveLocationUpdated: (Double, Double, String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showPostSosModal by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(LiveGpsLocationHelper.hasLocationPermission(context))
    }
    var isGpsEnabled by remember {
        mutableStateOf(LiveGpsLocationHelper.isGpsEnabled(context))
    }
    var isFetchingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf("") }
    var selectedRadiusKm by remember { mutableStateOf<Int?>(null) }

    fun fetchAndSyncLiveGps() {
        val permOk = LiveGpsLocationHelper.hasLocationPermission(context)
        hasLocationPermission = permOk
        val gpsOn = LiveGpsLocationHelper.isGpsEnabled(context)
        isGpsEnabled = gpsOn
        if (!permOk) {
            gpsStatusMessage = "नज़दीकी रक्तदाताओं की सटीक दूरी देखने के लिए लोकेशन अनुमति दें।"
            return
        }
        if (!gpsOn) {
            gpsStatusMessage = "मोबाइल का GPS बंद है। कृपया GPS चालू करें।"
            return
        }
        if (isFetchingGps) return
        isFetchingGps = true
        gpsStatusMessage = "लाइव GPS लोकेशन प्राप्त हो रही है..."
        coroutineScope.launch {
            val result = LiveGpsLocationHelper.fetchLiveLocation(context)
            isFetchingGps = false
            isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
            result.onSuccess { (lat, lng) ->
                val label = uiState.currentUser.formattedLocation.ifBlank { "लाइव GPS लोकेशन" }
                gpsStatusMessage = String.format(Locale.US, "लाइव GPS सक्रिय: %.4f, %.4f", lat, lng)
                onLiveLocationUpdated(lat, lng, label)
            }.onFailure { err ->
                gpsStatusMessage = err.message ?: "लाइव GPS प्राप्त नहीं हो सकी। पुनः प्रयास करें।"
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
        if (granted) {
            fetchAndSyncLiveGps()
        } else {
            gpsStatusMessage = "लोकेशन अनुमति अस्वीकृत है। आप राज्य/जिला फ़िल्टर से खोज सकते हैं।"
        }
    }

    LaunchedEffect(hasLocationPermission) {
        isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
        if (hasLocationPermission && isGpsEnabled) {
            fetchAndSyncLiveGps()
        }
    }

    val userLat = uiState.liveUserLocationLatLng?.latitude ?: uiState.currentUser.latitude
    val userLng = uiState.liveUserLocationLatLng?.longitude ?: uiState.currentUser.longitude
    val hasValidUserCoords = LiveGpsLocationHelper.isValidNonZeroCoord(userLat, userLng)

    val membersByUid = remember(uiState.allMembers) {
        uiState.allMembers.associateBy { it.uid }
    }

    val rankedFilteredDonors = remember(
        uiState.filteredBloodDonors,
        membersByUid,
        userLat,
        userLng,
        hasValidUserCoords,
        selectedRadiusKm
    ) {
        val withDistance = uiState.filteredBloodDonors.map { donor ->
            val donorMember = membersByUid[donor.memberId]
            val dLat = if (LiveGpsLocationHelper.isValidNonZeroCoord(donor.latitude, donor.longitude)) {
                donor.latitude
            } else {
                donorMember?.latitude
            }
            val dLng = if (LiveGpsLocationHelper.isValidNonZeroCoord(donor.latitude, donor.longitude)) {
                donor.longitude
            } else {
                donorMember?.longitude
            }
            val distKm = if (hasValidUserCoords) {
                LiveGpsLocationHelper.distanceKmBetween(userLat, userLng, dLat, dLng)
            } else {
                null
            }
            donor to distKm
        }

        val radiusFiltered = if (selectedRadiusKm != null && hasValidUserCoords) {
            withDistance.filter { (_, distKm) ->
                distKm != null && distKm <= selectedRadiusKm!!.toDouble()
            }
        } else {
            withDistance
        }

        radiusFiltered.sortedWith(
            compareBy<Pair<BloodDonorRecord, Double?>> { it.second ?: Double.MAX_VALUE }
                .thenBy { !it.first.isAvailableNow }
                .thenBy { it.first.donorName.lowercase() }
        )
    }

    val availableStates: List<String> = remember(uiState.bloodDonors) {
        (LgdLocationRegistry.getStates() + uiState.bloodDonors.map { it.state }).distinct()
    }
    val availableDistricts: List<String> = remember(uiState.bloodFilterState, uiState.bloodDonors) {
        val selectedState = uiState.bloodFilterState
        if (selectedState == null) {
            emptyList()
        } else {
            (LgdLocationRegistry.getDistricts(selectedState) +
                uiState.bloodDonors.filter { it.state == selectedState }.map { it.district }).distinct()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("blood_sos_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. TWO-WAY LIVE EMERGENCY LOCATION RADAR LAUNCHER CARD
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                border = BorderStroke(1.8.dp, SosCrimson),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🛰️ टू-वे लाइव इमरजेंसी रडार व रूट ट्रैकिंग",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SosCrimson
                        )
                        Text(
                            text = "आस-पास (5 KM) के समाज बंधुओं को लाइव GPS लोकेशन भेजें और टर्न-बाय-टर्न मैप रास्ता देखें",
                            fontSize = 11.sp,
                            color = TextDarkBrown
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpenEmergencyRadar,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SosCrimson),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("blood_sos_open_live_radar_button")
                    ) {
                        Text(
                            text = "लाइव रडार खोलें",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 0B. LIVE GPS & ACCURATE DISTANCE CONTROL CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, if (hasValidUserCoords && isGpsEnabled) PrivacyGreen else HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (!isGpsEnabled) Icons.Default.Warning else Icons.Default.MyLocation,
                                contentDescription = "GPS स्थिति",
                                tint = if (hasValidUserCoords && isGpsEnabled) PrivacyGreen else SosCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isFetchingGps -> "लाइव GPS लोकेशन खोज रहे हैं..."
                                    gpsStatusMessage.isNotBlank() -> gpsStatusMessage
                                    hasValidUserCoords -> String.format(
                                        Locale.US,
                                        "लाइव GPS सक्रिय (%.4f, %.4f)",
                                        userLat!!,
                                        userLng!!
                                    )
                                    !hasLocationPermission -> "सटीक दूरी के लिए लोकेशन अनुमति दें"
                                    !isGpsEnabled -> "मोबाइल का GPS बंद है"
                                    else -> "लाइव GPS अपडेट करने के लिए बटन दबाएं"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasValidUserCoords && isGpsEnabled) PrivacyGreen else TextDarkBrown
                            )
                        }
                        if (isFetchingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.2.dp,
                                color = SosCrimson
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasLocationPermission) {
                            Button(
                                onClick = {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("blood_radar_request_location_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("लोकेशन अनुमति दें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (!isGpsEnabled) {
                            Button(
                                onClick = {
                                    LiveGpsLocationHelper.openLocationSettings(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("blood_radar_enable_gps_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SosCrimson)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GPS चालू करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { fetchAndSyncLiveGps() },
                                enabled = !isFetchingGps,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("blood_radar_refresh_gps_btn"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, PrivacyGreen)
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "GPS रिफ्रेश करें",
                                    tint = PrivacyGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFetchingGps) "अपडेट हो रहा..." else "लाइव GPS अपडेट करें",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrivacyGreen
                                )
                            }
                        }
                    }

                    Text(
                        text = "दूरी फ़िल्टर (Radius — नज़दीकी पहले):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val radiusOptions: List<Pair<Int?, String>> = listOf(
                            null to "सभी",
                            5 to "5 किमी",
                            10 to "10 किमी",
                            25 to "25 किमी",
                            50 to "50 किमी",
                            100 to "100 किमी"
                        )
                        radiusOptions.forEach { (km, label) ->
                            val selected = selectedRadiusKm == km
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedRadiusKm = km
                                    if (km != null && (!hasValidUserCoords || !isGpsEnabled)) {
                                        if (!hasLocationPermission) {
                                            locationPermissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        } else {
                                            fetchAndSyncLiveGps()
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SosCrimson,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("blood_radar_radius_${km ?: "all"}")
                            )
                        }
                    }
                    if (selectedRadiusKm != null && !hasValidUserCoords) {
                        Text(
                            text = "नोट: सटीक ${selectedRadiusKm} किमी फ़िल्टर के लिए लाइव GPS लोकेशन आवश्यक है।",
                            fontSize = 10.5.sp,
                            color = SosCrimson,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 1. CURRENT USER'S BLOOD GROUP & ACTIVE DONOR STATUS TOGGLE CARD
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.5.dp, SosCrimson),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SosPaleRose)
                                    .border(1.5.dp, SosCrimson, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.currentUserBloodGroup.label,
                                    color = SosCrimson,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "मेरा रक्तदाता स्टेटस (My Donor Profile)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalMaroon
                                )
                                Text(
                                    text = if (uiState.isCurrentUserActiveDonor) {
                                        "🟢 उपलब्ध रक्तदाता (Active Donor) — समाज सेवा हेतु तैयार"
                                    } else {
                                        "⚪ अभी निष्क्रिय — आपातकाल में मदद हेतु ऑन करें"
                                    },
                                    fontSize = 11.5.sp,
                                    color = if (uiState.isCurrentUserActiveDonor) PrivacyGreen else TextMutedBrown,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Switch(
                            checked = uiState.isCurrentUserActiveDonor,
                            onCheckedChange = { active ->
                                onUpdateDonorStatus(uiState.currentUserBloodGroup, active)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrivacyGreen
                            ),
                            modifier = Modifier.testTag("toggle_active_blood_donor")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "अपना ब्लड ग्रुप चुनें (Select Your Blood Group):",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkBrown
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BloodGroup.entries.forEach { bg ->
                            val isSelected = uiState.currentUserBloodGroup == bg
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateDonorStatus(bg, uiState.isCurrentUserActiveDonor)
                                    }
                                    .testTag("user_bg_${bg.name}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) SosCrimson else SoftGoldCream,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSelected) BrightGold else HeritageGold
                                )
                            ) {
                                Text(
                                    text = bg.label,
                                    color = if (isSelected) Color.White else RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. LIVE EMERGENCY BLOOD SOS REQUESTS BANNER + POST SOS BUTTON
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SosPaleRose),
                border = BorderStroke(1.5.dp, SosCrimson)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Emergency,
                                contentDescription = null,
                                tint = SosCrimson,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "🚨 लाइव आपातकालीन रक्त मांग (Urgent SOS)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SosCrimson
                                )
                                Text(
                                    text = "अस्पताल में भर्ती समाज बंधुओं के लिए तुरंत सहायता",
                                    fontSize = 11.sp,
                                    color = TextDarkBrown
                                )
                            }
                        }

                        Button(
                            onClick = { showPostSosModal = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SosCrimson,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("open_post_sos_modal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SOS डालें",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    uiState.bloodSosRequests.forEach { req ->
                        _BloodSosAlertItem(
                            request = req,
                            onCallEmergency = { phone ->
                                val dialIntent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}")
                                )
                                runCatching { context.startActivity(dialIntent) }
                            },
                            onFilterMatchingDonors = {
                                onSetBloodFilters(req.requiredBloodGroup, req.state, req.district)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // 3. CASCADING FILTER BAR: STATE -> DISTRICT -> BLOOD GROUP
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FilterAlt,
                                contentDescription = null,
                                tint = SaffronPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "रक्तदाता खोजें (State → District → Blood Group)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                        }
                        if (uiState.bloodFilterGroup != null || uiState.bloodFilterState != null || uiState.bloodFilterDistrict != null) {
                            Text(
                                text = "रीसेट करें",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SosCrimson,
                                modifier = Modifier
                                    .clickable { onSetBloodFilters(null, null, null) }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Blood Group Filter Row
                    Text(
                        text = "1. ब्लड ग्रुप (Blood Group):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.bloodFilterGroup == null,
                            onClick = {
                                onSetBloodFilters(null, uiState.bloodFilterState, uiState.bloodFilterDistrict)
                            },
                            label = { Text("सभी ग्रुप", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                        BloodGroup.entries.forEach { bg ->
                            val selected = uiState.bloodFilterGroup == bg
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSetBloodFilters(
                                        if (selected) null else bg,
                                        uiState.bloodFilterState,
                                        uiState.bloodFilterDistrict
                                    )
                                },
                                label = {
                                    Text(
                                        text = bg.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SosCrimson,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("filter_bg_${bg.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // State Filter Row
                    Text(
                        text = "2. राज्य (State):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.bloodFilterState == null,
                            onClick = { onSetBloodFilters(uiState.bloodFilterGroup, null, null) },
                            label = { Text("सभी राज्य", fontSize = 11.5.sp) }
                        )
                        availableStates.forEach { stateName ->
                            val selected = uiState.bloodFilterState == stateName
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSetBloodFilters(
                                        uiState.bloodFilterGroup,
                                        if (selected) null else stateName,
                                        null
                                    )
                                },
                                label = { Text(text = stateName, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    // District Filter Row (Cascaded when State is selected)
                    if (availableDistricts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "3. जिला (District in ${uiState.bloodFilterState}):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMutedBrown
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.bloodFilterDistrict == null,
                                onClick = {
                                    onSetBloodFilters(uiState.bloodFilterGroup, uiState.bloodFilterState, null)
                                },
                                label = { Text("सभी जिले", fontSize = 11.5.sp) }
                            )
                            availableDistricts.forEach { dist ->
                                val selected = uiState.bloodFilterDistrict == dist
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSetBloodFilters(
                                            uiState.bloodFilterGroup,
                                            uiState.bloodFilterState,
                                            if (selected) null else dist
                                        )
                                    },
                                    label = { Text(text = dist, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. ACTIVE DONORS COUNT HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "उपलब्ध रक्तदाता सूची (${rankedFilteredDonors.size} Active Donors)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon
                )
                Text(
                    text = if (hasValidUserCoords) "नज़दीकी पहले ✓" else "तत्काल कॉल / लोकेशन",
                    fontSize = 11.5.sp,
                    color = PrivacyGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 5. DONOR CARDS
        if (rankedFilteredDonors.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = if (selectedRadiusKm != null && hasValidUserCoords) {
                        "${selectedRadiusKm} किमी के दायरे में कोई GPS रक्तदाता नहीं मिला"
                    } else {
                        "अभी कोई जानकारी उपलब्ध नहीं है"
                    },
                    subtitleHindi = if (selectedRadiusKm != null && hasValidUserCoords) {
                        "कृपया बड़ा दायरा (जैसे 50 किमी या 'सभी') चुनें या आपातकालीन SOS अनुरोध पोस्ट करें।"
                    } else {
                        "स्वयं को सक्रिय रक्तदाता के रूप में पंजीकृत करें या आपातकालीन SOS अनुरोध पोस्ट करें।"
                    }
                )
            }
        } else {
            items(rankedFilteredDonors, key = { it.first.id }) { (donor, distanceKm) ->
                _BloodDonorCard(
                    donor = donor,
                    distanceKm = distanceKm,
                    onCallDonor = {
                        val cleanPhone = donor.contactPhone.filter { ch -> ch.isDigit() || ch == '+' }
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:$cleanPhone")
                        )
                        runCatching { context.startActivity(dialIntent) }
                    },
                    onChatDonor = {
                        onStartSecretChatWithDonor(donor)
                    },
                    onDispatchLiveLocation = {
                        onDispatchLiveEmergencyToDonor(donor)
                    }
                )
            }
        }
    }

    if (showPostSosModal) {
        _PostBloodSosDialog(
            onDismiss = { showPostSosModal = false },
            onSubmit = { patient, hospital, district, stateName, bg, units, note, phone ->
                onPostBloodSos(patient, hospital, district, stateName, bg, units, note, phone)
                showPostSosModal = false
            }
        )
    }
}

@Composable
private fun _BloodSosAlertItem(
    request: BloodSosRequest,
    onCallEmergency: (String) -> Unit,
    onFilterMatchingDonors: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardPureWhite,
        border = BorderStroke(1.2.dp, SosCrimson.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = SosCrimson,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${request.requiredBloodGroup.label} (${request.unitsNeeded} यूनिट)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = request.patientName,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = request.timeAgo,
                    fontSize = 10.5.sp,
                    color = SosCrimson,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "🏥 ${request.hospitalName} • ${request.district}, ${request.state}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDarkBrown
            )
            Text(
                text = "⚠️ ${request.urgencyNote}",
                fontSize = 11.5.sp,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFilterMatchingDonors,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SosCrimson),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${request.requiredBloodGroup.label} डोनर खोजें",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SosCrimson
                    )
                }

                Button(
                    onClick = { onCallEmergency(request.contactPhone) },
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SosCrimson,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "संपर्क कॉल करें",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun _BloodDonorCard(
    donor: BloodDonorRecord,
    distanceKm: Double? = null,
    onCallDonor: () -> Unit,
    onChatDonor: () -> Unit,
    onDispatchLiveLocation: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SosCrimson, SosDarkRed)
                            )
                        )
                        .border(1.5.dp, BrightGold, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Bloodtype,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = donor.bloodGroup.label,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = donor.donorName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    val donorMetaParts = buildList {
                        if (donor.age > 0) add("आयु: ${donor.age} वर्ष")
                        if (donor.totalDonationsCount > 0) {
                            add("${donor.totalDonationsCount} बार रक्तदान")
                        } else {
                            add("पंजीकृत रक्तदाता")
                        }
                    }
                    Text(
                        text = donorMetaParts.joinToString(" • "),
                        fontSize = 11.5.sp,
                        color = DeepSaffron,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "📍 तहसील/शहर: ${donor.tehsil.ifBlank { "-" }} • जिला: ${donor.district.ifBlank { "-" }} (${donor.state.ifBlank { "-" }})",
                        fontSize = 12.sp,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PrivacyGreenTint,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.4f))
                ) {
                    val availabilityText = if (donor.lastDonatedLabel.isNotBlank()) {
                        "🟢 उपलब्ध रक्तदाता • पिछला दान: ${donor.lastDonatedLabel}"
                    } else {
                        "🟢 उपलब्ध रक्तदाता"
                    }
                    Text(
                        text = availabilityText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrivacyGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (distanceKm != null) {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "📏 ${LiveGpsLocationHelper.formatDistanceKmHindi(distanceKm)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onChatDonor,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("donor_secret_chat_${donor.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.3.dp, RoyalMaroon),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "💬 गुप्त चैट करें",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onCallDonor,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(40.dp)
                        .testTag("donor_emergency_call_${donor.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SosCrimson,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "📞 तुरंत कॉल करें",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onDispatchLiveLocation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("donor_live_location_sos_${donor.id}"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "आपातकालीन कॉल व लाइव लोकेशन भेजें",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun _PostBloodSosDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        patientName: String,
        hospitalName: String,
        district: String,
        stateName: String,
        bloodGroup: BloodGroup,
        unitsNeeded: Int,
        urgencyNote: String,
        contactPhone: String
    ) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var selectedBg by remember { mutableStateOf(BloodGroup.O_POS) }
    var unitsText by remember { mutableStateOf("1") }
    var urgencyNote by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, SosCrimson),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🚨 आपातकालीन रक्त SOS पोस्ट करें",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SosCrimson
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RoyalMaroon)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "आवश्यक ब्लड ग्रुप चुनें:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BloodGroup.entries.forEach { bg ->
                        FilterChip(
                            selected = selectedBg == bg,
                            onClick = { selectedBg = bg },
                            label = { Text(bg.label, fontWeight = FontWeight.ExtraBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SosCrimson,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("मरीज का नाम (Patient Name)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = { Text("अस्पताल का नाम (Hospital Name)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("जिला (District)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitsText,
                        onValueChange = { unitsText = it },
                        label = { Text("यूनिट (Units)") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = urgencyNote,
                    onValueChange = { urgencyNote = it },
                    label = { Text("आपातकालीन विवरण (Urgency Details)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("अटेंडेंट मोबाइल नंबर (Contact Phone)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (patientName.isNotBlank() && hospitalName.isNotBlank()) {
                            onSubmit(
                                patientName,
                                hospitalName,
                                district,
                                stateName,
                                selectedBg,
                                unitsText.toIntOrNull() ?: 2,
                                urgencyNote,
                                contactPhone
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SosCrimson,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "🚨 अभी SOS अलर्ट जारी करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// MODULE 4: EVENTS & CONDOLENCE BOARD (समाज कैलेंडर, उत्सव व शोक संदेश)
// ============================================================================

@Composable
fun EventsAndCondolenceBoardSection(
    uiState: SamajUiState,
    onSelectSubTab: (Int) -> Unit,
    onToggleEventRsvp: (String) -> Unit,
    onOfferShraddhanjali: (String) -> Unit,
    onPostCondolence: (
        deceasedName: String,
        ageYears: Int,
        gotra: String,
        villageOrCity: String,
        district: String,
        stateName: String,
        demiseDateHindi: String,
        uthavanaDateHindi: String,
        prayerVenueHindi: String,
        bereavedFamilyText: String,
        contactPhone: String
    ) -> Unit
) {
    var showAddCondolenceModal by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-tab switcher: 0 = समाज कैलेंडर व उत्सव | 1 = शोक संदेश व उठावना (पगड़ी रस्म)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isCalendarTab = uiState.eventsOrCondolenceSubTab == 0
            Button(
                onClick = { onSelectSubTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("subtab_samaj_calendar"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCalendarTab) SaffronPrimary else CardPureWhite,
                    contentColor = if (isCalendarTab) Color.White else RoyalMaroon
                ),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "उत्सव व कैलेंडर (${uiState.calendarEvents.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Button(
                onClick = { onSelectSubTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("subtab_condolence_board"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isCalendarTab) SolemnHeaderDark else CardPureWhite,
                    contentColor = if (!isCalendarTab) Color.White else SolemnHeaderDark
                ),
                border = BorderStroke(1.2.dp, SolemnBorderGrey),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "🕯️ शोक व उठावना (${uiState.condolenceNotices.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (uiState.eventsOrCondolenceSubTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("calendar_events_list"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, HeritageGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventAvailable,
                                contentDescription = null,
                                tint = DeepSaffron,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ओड राजपूत समाज वार्षिक पंचांग एवं महासम्मेलन",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalMaroon
                                )
                                Text(
                                    text = "माता जसमा जयंती, पाटन धाम यात्रा एवं सामूहिक विवाह सम्मेलन में अपनी उपस्थिति (RSVP) दर्ज करें।",
                                    fontSize = 11.5.sp,
                                    color = TextDarkBrown
                                )
                            }
                        }
                    }
                }

                if (uiState.isLoadingEvents) {
                    item {
                        com.example.ui.components.SamajLoadingIndicator(
                            messageHindi = "आगामी कार्यक्रम लोड हो रहे हैं..."
                        )
                    }
                } else if (uiState.calendarEvents.isEmpty()) {
                    item {
                        com.example.ui.components.SamajEmptyStateCard(
                            titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                            subtitleHindi = "आगामी समाज उत्सव एवं सम्मेलन की सूचना यहाँ लाइव प्रदर्शित होगी।"
                        )
                    }
                } else {
                    items(uiState.calendarEvents, key = { it.id }) { event ->
                        _SamajCalendarEventCard(
                            event = event,
                            onToggleRsvp = { onToggleEventRsvp(event.id) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("condolence_notices_list"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SolemnSlateBg),
                        border = BorderStroke(1.4.dp, SolemnBorderGrey)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🕯️ समाज शोक संदेश, तीये की बैठक व पगड़ी रस्म",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SolemnHeaderDark
                                )
                                Text(
                                    text = "दिवंगत आत्माओं को श्रद्धांजलि एवं शोकाकुल परिवार हेतु सूचना पटल",
                                    fontSize = 11.sp,
                                    color = TextMutedBrown
                                )
                            }
                            OutlinedButton(
                                onClick = { showAddCondolenceModal = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, SolemnHeaderDark),
                                modifier = Modifier.testTag("open_post_condolence_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = SolemnHeaderDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "सूचना जोड़ें",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SolemnHeaderDark
                                )
                            }
                        }
                    }
                }

                if (uiState.condolenceNotices.isEmpty()) {
                    item {
                        com.example.ui.components.SamajEmptyStateCard(
                            titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                            subtitleHindi = "शोक संदेश या उठावना सूचना जोड़ने के लिए ऊपर 'सूचना जोड़ें' बटन दबाएं।"
                        )
                    }
                } else {
                    items(uiState.condolenceNotices, key = { it.id }) { notice ->
                        _CondolenceNoticeCard(
                            notice = notice,
                            onOfferShraddhanjali = { onOfferShraddhanjali(notice.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddCondolenceModal) {
        _PostCondolenceDialog(
            onDismiss = { showAddCondolenceModal = false },
            onSubmit = { name, age, gotra, village, dist, stateName, demiseDate, uthavanaDate, venue, family, phone ->
                onPostCondolence(name, age, gotra, village, dist, stateName, demiseDate, uthavanaDate, venue, family, phone)
                showAddCondolenceModal = false
            }
        )
    }
}

@Composable
private fun _SamajCalendarEventCard(
    event: SamajCalendarEvent,
    onToggleRsvp: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = event.categoryBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "🗓️ ${event.timeLabel}",
                    fontSize = 11.sp,
                    color = TextMutedBrown,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.titleHindi,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "📅 दिनांक: ${event.dateHindi}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = DeepSaffron
            )
            Text(
                text = "📍 स्थान: ${event.venueLocation}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDarkBrown
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = event.descriptionHindi,
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "आयोजक: ${event.organizerCommittee}",
                fontSize = 11.sp,
                color = TextMutedBrown,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = HeritageGold.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "👥 ${event.rsvpCount} समाज बंधु शामिल हो रहे हैं",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon
                )

                Button(
                    onClick = onToggleRsvp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (event.isUserRsvped) PrivacyGreen else SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("rsvp_event_${event.id}")
                ) {
                    Icon(
                        imageVector = if (event.isUserRsvped) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (event.isUserRsvped) "उपस्थिति दर्ज ✓" else "मैं शामिल होऊँगा (RSVP)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun _CondolenceNoticeCard(
    notice: CondolenceNotice,
    onOfferShraddhanjali: () -> Unit
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SolemnSlateBg),
        border = BorderStroke(1.5.dp, SolemnBorderGrey),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SolemnHeaderDark,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "🕯️ शोक संदेश एवं पगड़ी रस्म",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "॥ ॐ शांति ॥",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SolemnHeaderDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD7CCC8))
                        .border(1.5.dp, SolemnHeaderDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🙏",
                        fontSize = 22.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notice.deceasedFullName,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolemnHeaderDark
                    )
                    Text(
                        text = "आयु: ${notice.ageYears} वर्ष • गोत्र: ${notice.gotra} • ${notice.villageOrWard} (${notice.district}, ${notice.state})",
                        fontSize = 12.sp,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = CardPureWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SolemnBorderGrey.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "• देवलोकगमन दिनांक: ${notice.demiseDateHindi}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolemnHeaderDark
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "• उठावना / पगड़ी रस्म: ${notice.uthavanaOrPagdiDateHindi}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "• बैठक स्थल: ${notice.prayerVenueHindi}",
                        fontSize = 12.sp,
                        color = TextDarkBrown
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "• शोकाकुल परिवार: ${notice.bereavedFamilyText}",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOfferShraddhanjali,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(38.dp)
                        .testTag("shraddhanjali_btn_${notice.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (notice.hasOfferedShraddhanjali) PrivacyGreen else SolemnHeaderDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (notice.hasOfferedShraddhanjali) {
                            "🙏 श्रद्धांजलि अर्पित (${notice.shraddhanjaliCount})"
                        } else {
                            "🙏 ॐ शांति अर्पित करें (${notice.shraddhanjaliCount})"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:${notice.contactPhone.filter { ch -> ch.isDigit() || ch == '+' }}")
                        )
                        runCatching { context.startActivity(dialIntent) }
                    },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SolemnHeaderDark),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = SolemnHeaderDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "संवेदना कॉल",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SolemnHeaderDark
                    )
                }
            }
        }
    }
}

@Composable
private fun _PostCondolenceDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        deceasedName: String,
        ageYears: Int,
        gotra: String,
        villageOrCity: String,
        district: String,
        stateName: String,
        demiseDateHindi: String,
        uthavanaDateHindi: String,
        prayerVenueHindi: String,
        bereavedFamilyText: String,
        contactPhone: String
    ) -> Unit
) {
    var deceasedName by remember { mutableStateOf("स्व. श्री ") }
    var ageText by remember { mutableStateOf("75") }
    var gotra by remember { mutableStateOf("पंवार") }
    var villageOrCity by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("जोधपुर") }
    var stateName by remember { mutableStateOf("राजस्थान") }
    var demiseDate by remember { mutableStateOf("") }
    var uthavanaDate by remember { mutableStateOf("") }
    var prayerVenue by remember { mutableStateOf("ओड समाज भवन") }
    var bereavedFamily by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("+91 94141 ") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, SolemnHeaderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🕯️ शोक संदेश / उठावना सूचना जोड़ें",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolemnHeaderDark
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = deceasedName,
                    onValueChange = { deceasedName = it },
                    label = { Text("दिवंगत का नाम (Deceased Name)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("आयु (Age)") },
                        singleLine = true,
                        modifier = Modifier.width(95.dp)
                    )
                    OutlinedTextField(
                        value = gotra,
                        onValueChange = { gotra = it },
                        label = { Text("गोत्र (Gotra)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = villageOrCity,
                        onValueChange = { villageOrCity = it },
                        label = { Text("गाँव / शहर") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("जिला") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = demiseDate,
                    onValueChange = { demiseDate = it },
                    label = { Text("देवलोकगमन दिनांक (Demise Date)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = uthavanaDate,
                    onValueChange = { uthavanaDate = it },
                    label = { Text("उठावना / पगड़ी रस्म दिनांक व समय") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = prayerVenue,
                    onValueChange = { prayerVenue = it },
                    label = { Text("बैठक स्थल (Prayer Venue)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = bereavedFamily,
                    onValueChange = { bereavedFamily = it },
                    label = { Text("शोकाकुल परिवार का विवरण") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("संपर्क सूत्र (Phone)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (deceasedName.isNotBlank() && uthavanaDate.isNotBlank()) {
                            onSubmit(
                                deceasedName,
                                ageText.toIntOrNull() ?: 75,
                                gotra,
                                villageOrCity.ifBlank { district },
                                district,
                                stateName,
                                demiseDate.ifBlank { "आज" },
                                uthavanaDate,
                                prayerVenue,
                                bereavedFamily.ifBlank { "समस्त परिवारजन" },
                                contactPhone
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolemnHeaderDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "🕯️ शोक संदेश प्रकाशित करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// MODULE 5: EDUCATION & ADMINISTRATIVE MENTORSHIP (शिक्षा एवं प्रशासनिक प्रतिभा प्रोत्साहन)
// ============================================================================

@Composable
fun EducationMentorshipSection(
    uiState: SamajUiState,
    onRequestMentorGuidance: (mentorId: String, studentTopicNote: String) -> Unit
) {
    var selectedCadreBadgeFilter by remember { mutableStateOf<String?>(null) }
    var mentorForAdviceDialog by remember { mutableStateOf<SamajMentorProfile?>(null) }

    val availableCadreBadges: List<String> = remember(uiState.mentorProfiles) {
        uiState.mentorProfiles.map { it.serviceCadreBadge }.distinct()
    }

    val filteredMentors = remember(uiState.mentorProfiles, selectedCadreBadgeFilter) {
        uiState.mentorProfiles.filter { mentor ->
            selectedCadreBadgeFilter == null || mentor.serviceCadreBadge == selectedCadreBadgeFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("education_mentorship_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HERO BANNER FOR CIVIL SERVICES & PROFESSIONAL MENTORSHIP
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalMaroon),
                border = BorderStroke(1.5.dp, BrightGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrightGold.copy(alpha = 0.2f))
                                .border(1.dp, BrightGold, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ओड राजपूत प्रशासनिक व शैक्षणिक मेंटरशिप",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrightGold
                            )
                            Text(
                                text = "IAS, IPS, RAS, डॉक्टर्स और सीनियर इंजीनियर्स से सीधा करियर मार्गदर्शन प्राप्त करें",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cadre filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCadreBadgeFilter == null,
                            onClick = { selectedCadreBadgeFilter = null },
                            label = { Text("सभी मेंटर्स (${uiState.mentorProfiles.size})", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrightGold,
                                selectedLabelColor = RoyalMaroon,
                                containerColor = Color.White.copy(alpha = 0.14f),
                                labelColor = Color.White
                            )
                        )
                        availableCadreBadges.forEach { badge ->
                            val selected = selectedCadreBadgeFilter == badge
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedCadreBadgeFilter = if (selected) null else badge
                                },
                                label = {
                                    Text(
                                        text = badge,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrightGold,
                                    selectedLabelColor = RoyalMaroon,
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. MENTOR CARDS
        if (filteredMentors.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "समाज मेंटर्स की सूची फायरबेस डेटाबेस से जुड़ने पर यहाँ दिखाई देगी।"
                )
            }
        } else {
            items(filteredMentors, key = { it.id }) { mentor ->
                _SamajMentorCard(
                    mentor = mentor,
                    onRequestGuidanceClick = { mentorForAdviceDialog = mentor }
                )
            }
        }

        // 3. COMPETITIVE EXAM GUIDANCE RESOURCES & HOSTEL/SCHOLARSHIP SECTION
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📚 प्रतियोगी परीक्षा गाइडेंस व समाज छात्रवृत्ति संसाधन",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
        }

        if (uiState.guidanceResources.isEmpty()) {
            item {
                com.example.ui.components.SamajEmptyStateCard(
                    titleHindi = "अभी कोई जानकारी उपलब्ध नहीं है",
                    subtitleHindi = "परीक्षा गाइडेंस व छात्रवृत्ति अपडेट यहाँ प्रदर्शित होंगे।"
                )
            }
        } else {
            items(uiState.guidanceResources, key = { it.id }) { resource ->
                _GuidanceResourceCard(resource = resource)
            }
        }
    }

    val activeMentor = mentorForAdviceDialog
    if (activeMentor != null) {
        _RequestMentorAdviceDialog(
            mentor = activeMentor,
            onDismiss = { mentorForAdviceDialog = null },
            onSubmit = { topic ->
                onRequestMentorGuidance(activeMentor.id, topic)
                mentorForAdviceDialog = null
            }
        )
    }
}

@Composable
private fun _SamajMentorCard(
    mentor: SamajMentorProfile,
    onRequestGuidanceClick: () -> Unit
) {
    val initials = mentor.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.take(1) }
        .ifEmpty { "OR" }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalMemberAvatar(
                    initials = initials,
                    size = 54.dp,
                    avatarStyleId = mentor.avatarStyleId
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = RoyalMaroon,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, BrightGold)
                        ) {
                            Text(
                                text = mentor.serviceCadreBadge,
                                color = BrightGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Mentor",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = mentor.fullName,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    Text(
                        text = mentor.currentDesignation,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepSaffron
                    )
                    Text(
                        text = "📍 ${mentor.postingLocation} • मूल जिला: ${mentor.hometownDistrict}",
                        fontSize = 11.5.sp,
                        color = TextMutedBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "🎓 शिक्षा: ${mentor.educationBackground}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDarkBrown
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Exam / Specialties chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mentor.guidanceSpecialties.forEach { spec ->
                    Surface(
                        color = SoftGoldCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "🎯 $spec",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "💡 संदेश: \"${mentor.bioMessageHindi}\"",
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎓 ${mentor.studentsGuidedCount}+ समाज विद्यार्थियों का मार्गदर्शन",
                    fontSize = 11.5.sp,
                    color = PrivacyGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onRequestGuidanceClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mentor.hasRequestedGuidance) PrivacyGreen else SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("mentor_request_btn_${mentor.id}")
                ) {
                    Text(
                        text = if (mentor.hasRequestedGuidance) "अनुरोध भेजा गया ✓" else "मार्गदर्शन लें",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun _GuidanceResourceCard(
    resource: GuidanceResourceItem
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.2.dp, HeritageGold),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = resource.categoryBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSaffron,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "🎯 ${resource.targetExamLabel}",
                    fontSize = 11.sp,
                    color = PrivacyGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = resource.titleHindi,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalMaroon
            )
            Text(
                text = "लेखक / मार्गदर्शक: ${resource.authorMentorName}",
                fontSize = 11.5.sp,
                color = TextMutedBrown,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = resource.summaryPointsHindi,
                fontSize = 12.sp,
                color = TextDarkBrown,
                lineHeight = 17.sp
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SoftGoldCream.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold)
                ) {
                    Text(
                        text = "✅ यह गाइड समाज के पंजीकृत विद्यार्थियों के लिए निःशुल्क उपलब्ध है। साप्ताहिक ऑनलाइन वेबिनार लिंक आपके प्रोफाइल डैशबोर्ड पर भेजा जाएगा।",
                        fontSize = 11.5.sp,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun _RequestMentorAdviceDialog(
    mentor: SamajMentorProfile,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var studentExamTopic by remember {
        mutableStateOf(
            mentor.guidanceSpecialties.firstOrNull() ?: "UPSC / राज्य सेवा परीक्षा रणनीति"
        )
    }
    var questionNote by remember {
        mutableStateOf("नमस्ते सर/मैम, मैं ओड राजपूत समाज का विद्यार्थी हूँ और आगामी परीक्षा के लिए बुक-लिस्ट व टाइम-टेबल पर आपका मार्गदर्शन चाहता हूँ।")
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎓 करियर मार्गदर्शन अनुरोध",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "मेंटर: ${mentor.fullName} (${mentor.currentDesignation})",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSaffron
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = studentExamTopic,
                    onValueChange = { studentExamTopic = it },
                    label = { Text("परीक्षा / करियर लक्ष्य (Target Exam/Goal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = questionNote,
                    onValueChange = { questionNote = it },
                    label = { Text("आपका प्रश्न व शैक्षणिक पृष्ठभूमि") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onSubmit(studentExamTopic.ifBlank { "करियर मार्गदर्शन" }) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "अनुरोध भेजें (Send Mentorship Request)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}
