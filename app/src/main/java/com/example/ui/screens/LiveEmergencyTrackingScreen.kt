package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.model.EmergencyLatLng
import com.example.model.EmergencyRadarSampleRepository
import com.example.model.IncomingEmergencyAlert
import com.example.model.LiveEmergencyTrackingSession
import com.example.model.NearbyEmergencyHelper
import com.example.model.SamajMember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.utils.LiveGpsLocationHelper
import com.example.ui.components.RoyalMemberAvatar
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
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val EmergencyRed = Color(0xFFC62828)
private val EmergencyDarkRed = Color(0xFF8E0000)
private val EmergencyLightRedBg = Color(0xFFFFEBEE)
private val NavRouteBlue = Color(0xFF1565C0)
private val NavRouteBrightBlue = Color(0xFF1E88E5)
private val NavRouteGlowBlue = Color(0xFF64B5F6)
private val MapLandCream = Color(0xFFF6F3EA)
private val MapParkGreen = Color(0xFFDCEFD8)
private val MapWaterBlue = Color(0xFFD5ECF9)
private val MapRoadWhite = Color(0xFFFFFFFF)
private val MapHighwayAmber = Color(0xFFFFE082)

/**
 * Safely resolves and validates the Google Maps API key from BuildConfig / AndroidManifest
 * (`com.google.android.geo.API_KEY`) without ever crashing if missing or placeholder.
 */
object GoogleMapsConfigHelper {
    private const val MANIFEST_MAPS_KEY = "com.google.android.geo.API_KEY"
    private const val PLACEHOLDER_MAPS_KEY = "YOUR_GOOGLE_MAPS_API_KEY"

    fun resolveMapsApiKey(context: Context): String {
        return try {
            val manifestKey = runCatching {
                val appInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getApplicationInfo(
                        context.packageName,
                        PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
                }
                appInfo.metaData?.getString(MANIFEST_MAPS_KEY)?.trim().orEmpty()
            }.getOrDefault("")

            if (isValidGoogleMapsApiKey(manifestKey)) {
                return manifestKey
            }

            val buildConfigKey = runCatching { BuildConfig.MAPS_API_KEY.trim() }.getOrDefault("")
            if (isValidGoogleMapsApiKey(buildConfigKey)) {
                return buildConfigKey
            }

            ""
        } catch (_: Throwable) {
            ""
        }
    }

    fun isValidGoogleMapsApiKey(apiKey: String?): Boolean {
        if (apiKey.isNullOrBlank()) return false
        val trimmed = apiKey.trim()
        return trimmed.startsWith("AIza") &&
            trimmed.length >= 25 &&
            !trimmed.contains(PLACEHOLDER_MAPS_KEY, ignoreCase = true)
    }

    fun isGoogleMapsConfigured(context: Context): Boolean {
        return try {
            isValidGoogleMapsApiKey(resolveMapsApiKey(context))
        } catch (_: Throwable) {
            false
        }
    }

    fun openExternalGoogleMapsNavigation(
        context: Context,
        destLat: Double,
        destLng: Double,
        label: String
    ) {
        try {
            val encodedLabel = Uri.encode(label.ifBlank { "Oad Rajput Samaj SOS" })
            val navUri = Uri.parse(
                String.format(Locale.US, "google.navigation:q=%.6f,%.6f&mode=d", destLat, destLng)
            )
            val mapsIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
                setPackage("com.google.android.apps.maps")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (mapsIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapsIntent)
                return
            }
            val webUri = Uri.parse(
                String.format(
                    Locale.US,
                    "https://www.google.com/maps/dir/?api=1&destination=%.6f,%.6f&destination_place_id=&travelmode=driving&query=%s",
                    destLat,
                    destLng,
                    encodedLabel
                )
            )
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (t: Throwable) {
            android.util.Log.w("GoogleMapsConfigHelper", "Unable to open Google Maps navigation: ${t.message}")
        }
    }
}

// ============================================================================
// 1. INCOMING HIGH-PRIORITY EMERGENCY ALERT POPUP (ON USER B'S SCREEN)
// ============================================================================

@Composable
fun IncomingEmergencyAlertDialog(
    alert: IncomingEmergencyAlert,
    onAcceptAndNavigate: () -> Unit,
    onDeclineAlert: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "incoming_sos_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Dialog(
        onDismissRequest = onDeclineAlert,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("incoming_emergency_alert_dialog"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(2.5.dp, BrightGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Top Flashing Emergency Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(EmergencyDarkRed, EmergencyRed, Color(0xFFD84315))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.32f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, BrightGold)
                            ) {
                                Text(
                                    text = "📲 हेल्पर स्क्रीन सिमुलेशन: ${alert.helperNameHindi}",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Box(
                                modifier = Modifier
                                    .size((62 * pulseRadius).dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(2.dp, BrightGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = "Emergency SOS Alert",
                                    tint = BrightGold,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "🚨 आपातकालीन समाज सहायता अनुरोध!",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("incoming_alert_header_title")
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = alert.dispatchedTimeHindi,
                                color = SoftGoldCream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Distressed Member (User A) Details Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmergencyLightRedBg,
                            border = BorderStroke(1.5.dp, EmergencyRed.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalMemberAvatar(
                                    initials = alert.distressedUserNameHindi.firstOrNull()?.toString() ?: "ओ",
                                    size = 64.dp,
                                    isVerified = true,
                                    avatarStyleId = alert.distressedUserAvatarStyle
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = alert.distressedUserNameHindi,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalMaroon,
                                            modifier = Modifier.testTag("incoming_alert_sender_name")
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verified Samaj Member",
                                            tint = PrivacyGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Text(
                                        text = "गोत्र: ${alert.distressedUserGotraHindi} • ब्लड ग्रुप: ${alert.distressedUserBloodGroup}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepSaffron
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Exact Distance Highlight Badge
                                    Surface(
                                        color = EmergencyRed,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = BrightGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = alert.exactDistanceLabelHindi,
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.testTag("incoming_alert_distance_badge")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Distress Note & Live GPS Location Box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftGoldCream.copy(alpha = 0.7f),
                            border = BorderStroke(1.2.dp, HeritageGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "📋 आपातकालीन संदेश (Distress Note):",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmergencyRed
                                )
                                Text(
                                    text = "\"${alert.distressNoteHindi}\"",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDarkBrown,
                                    modifier = Modifier.testTag("incoming_alert_distress_note")
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = HeritageGold.copy(alpha = 0.5f)
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.GpsFixed,
                                        contentDescription = null,
                                        tint = NavRouteBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "लाइव लोकेशन: ${alert.distressedLandmarkHindi}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = RoyalMaroon
                                    )
                                }

                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "🛰️ GPS Coordinates: %.4f° N, %.4f° E • संपर्क: %s",
                                        alert.distressedLocation.latitude,
                                        alert.distressedLocation.longitude,
                                        alert.distressedUserPhone
                                    ),
                                    fontSize = 11.sp,
                                    color = TextMutedBrown,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Accept & Navigate Button
                        Button(
                            onClick = onAcceptAndNavigate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("accept_emergency_navigate_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrivacyGreen,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✅ सहायता स्वीकार करें व रास्ता देखें (Accept & Navigate)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Decline Button
                        OutlinedButton(
                            onClick = onDeclineAlert,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("decline_emergency_alert_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, EmergencyRed),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = EmergencyRed
                            )
                        ) {
                            Text(
                                text = "❌ असमर्थ हूँ (Decline)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 2. TWO-WAY LIVE NAVIGATION & ROUTE SCREEN (LiveEmergencyTrackingScreen.kt)
// ============================================================================

@Composable
fun LiveEmergencyTrackingScreen(
    session: LiveEmergencyTrackingSession,
    onAdvanceRouteStep: (Float) -> Unit,
    onTogglePauseSimulation: () -> Unit,
    onResetSimulation: () -> Unit,
    onUpdateGpsPermission: (Boolean, Double?, Double?) -> Unit,
    onMinimizeToRadar: () -> Unit,
    onEndTrackingSession: () -> Unit
) {
    val context = LocalContext.current
    val isGoogleMapsKeyConfigured = remember(context) {
        runCatching { GoogleMapsConfigHelper.isGoogleMapsConfigured(context) }.getOrDefault(false)
    }
    var autoFitCameraBounds by remember { mutableStateOf(true) }
    var manualZoomMultiplier by remember { mutableFloatStateOf(1.0f) }
    var manualPanOffset by remember { mutableStateOf(Offset.Zero) }

    BackHandler {
        onMinimizeToRadar()
    }

    val trackingGpsScope = rememberCoroutineScope()

    // Check & request runtime location permissions (ACCESS_FINE_LOCATION + ACCESS_COARSE_LOCATION)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted && LiveGpsLocationHelper.isGpsEnabled(context)) {
            trackingGpsScope.launch {
                val loc = LiveGpsLocationHelper.fetchLiveLocation(context).getOrNull()
                onUpdateGpsPermission(true, loc?.first, loc?.second)
            }
        } else {
            onUpdateGpsPermission(granted, null, null)
        }
    }

    LaunchedEffect(Unit) {
        try {
            if (LiveGpsLocationHelper.hasLocationPermission(context)) {
                if (LiveGpsLocationHelper.isGpsEnabled(context)) {
                    val loc = LiveGpsLocationHelper.fetchLiveLocation(context).getOrNull()
                    onUpdateGpsPermission(true, loc?.first, loc?.second)
                } else {
                    onUpdateGpsPermission(true, null, null)
                }
            }
        } catch (t: Throwable) {
            android.util.Log.w("LiveEmergencyTracking", "Location init check warning: ${t.message}")
        }
    }

    // Real-Time Coordinate Movement Engine along the Route Polyline
    LaunchedEffect(session.sessionId, session.isSimulationPaused, session.hasArrived) {
        while (!session.isSimulationPaused && !session.hasArrived) {
            delay(1100L)
            runCatching { onAdvanceRouteStep(0.045f) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBackground)
            .testTag("live_emergency_tracking_screen")
    ) {
        // 1. TOP NAVIGATION & TURN-BY-TURN GOOGLE DIRECTIONS HEADER
        Surface(
            color = DeepMaroon,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(DeepMaroon, RoyalMaroon, Color(0xFF1A237E))
                        )
                    )
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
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
                        IconButton(
                            onClick = onMinimizeToRadar,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, BrightGold, CircleShape)
                                .testTag("live_tracking_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BrightGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (session.hasArrived) PrivacyGreen else EmergencyRed,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (session.hasArrived) "ARRIVED • पहुँच गए" else "LIVE 2-WAY GPS TRACKING",
                                        color = Color.White,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${session.helperSpeedKmh} km/h",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "टू-वे लाइव आपातकालीन लोकेशन व रूट ट्रैकिंग",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Simulation Play/Pause & Reset Controls for Preview Testing
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onTogglePauseSimulation,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, HeritageGold, CircleShape)
                                .testTag("toggle_pause_tracking_button")
                        ) {
                            Icon(
                                imageVector = if (session.isSimulationPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = "Pause or Resume Route",
                                tint = BrightGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onResetSimulation,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, HeritageGold, CircleShape)
                                .testTag("reset_tracking_route_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restart Route",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Turn-by-Turn Google Directions Instruction Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0D47A1),
                    border = BorderStroke(1.2.dp, BrightGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavRouteBrightBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.currentTurnInstructionHindi,
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("turn_by_turn_instruction_text")
                            )
                            Text(
                                text = "मार्ग: ${session.currentRoadNameHindi} • Google Directions Route Polyline",
                                color = SoftGoldCream,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Optional Location Permission Hardware Banner (if not yet granted on device)
        if (!session.isGpsPermissionGranted) {
            Surface(
                color = SoftGoldCream,
                border = BorderStroke(1.dp, HeritageGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = DeepSaffron,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "सटीक डिवाइस GPS के लिए लोकेशन अनुमति दें (सिमुलेशन सक्रिय है)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            runCatching {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("grant_gps_permission_button")
                    ) {
                        Text(
                            text = "GPS अनुमति",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Google Maps API Key Status & Safe Radar Fallback Banner
        Surface(
            color = if (isGoogleMapsKeyConfigured) PrivacyGreenTint else SoftGoldCream.copy(alpha = 0.85f),
            border = BorderStroke(
                1.dp,
                if (isGoogleMapsKeyConfigured) PrivacyGreen.copy(alpha = 0.55f) else HeritageGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("google_maps_status_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isGoogleMapsKeyConfigured) Icons.Default.Verified else Icons.Default.Radar,
                        contentDescription = null,
                        tint = if (isGoogleMapsKeyConfigured) PrivacyGreen else DeepSaffron,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = context.getString(
                            if (isGoogleMapsKeyConfigured) R.string.maps_status_active
                            else R.string.maps_status_fallback
                        ),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGoogleMapsKeyConfigured) PrivacyGreen else RoyalMaroon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                OutlinedButton(
                    onClick = {
                        GoogleMapsConfigHelper.openExternalGoogleMapsNavigation(
                            context = context,
                            destLat = session.distressedLocation.latitude,
                            destLng = session.distressedLocation.longitude,
                            label = session.distressedUserNameHindi
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NavRouteBlue),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("open_external_google_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = NavRouteBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = context.getString(R.string.maps_open_google_maps),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavRouteBlue
                    )
                }
            }
        }

        // 2. INTERACTIVE TWO-WAY LIVE MAP VIEW WITH RED PIN (USER A), MOVING BLUE CAR/PERSON PIN (USER B), AND ROUTE POLYLINE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("interactive_live_route_map_container")
        ) {
            TwoWayEmergencyRouteMapCanvas(
                session = session,
                autoFitCameraBounds = autoFitCameraBounds,
                manualZoomMultiplier = manualZoomMultiplier,
                manualPanOffset = manualPanOffset,
                onGestureZoomPan = { zoomDelta, panDelta ->
                    autoFitCameraBounds = false
                    manualZoomMultiplier = (manualZoomMultiplier * zoomDelta).coerceIn(0.65f, 3.0f)
                    manualPanOffset += panDelta
                }
            )

            // Map Legend Overlay at Top-Start (Marker 1 Red Pin + Marker 2 Moving Blue Pin + Route Polyline)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardPureWhite.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, HeritageGold),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EmergencyRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "लाल पिन: ${session.distressedUserNameHindi.take(18)} (पीड़ित सदस्य)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NavRouteBlue)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "नीला मूविंग पिन: ${session.helperNameHindi.take(18)} (${if (session.helperIsCarPin) "🚗 कार" else "🏃 सहायक"})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavRouteBlue
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(NavRouteBrightBlue)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(
                                Locale.US,
                                "लाइव रूट पॉलीलाइन • प्रगति %.0f%%",
                                session.routeProgressFraction * 100f
                            ),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkBrown
                        )
                    }
                }
            }

            // Camera Auto-Bounds & Zoom Controls Overlay at Top-End
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (autoFitCameraBounds) NavRouteBlue else CardPureWhite,
                    border = BorderStroke(1.2.dp, if (autoFitCameraBounds) BrightGold else HeritageGold),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .clickable {
                            autoFitCameraBounds = true
                            manualZoomMultiplier = 1.0f
                            manualPanOffset = Offset.Zero
                        }
                        .testTag("map_auto_bounds_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = "Auto-Bounds Both Pins",
                            tint = if (autoFitCameraBounds) BrightGold else RoyalMaroon,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ऑटो-बाउंड्स",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (autoFitCameraBounds) Color.White else RoyalMaroon
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = CardPureWhite,
                    border = BorderStroke(1.2.dp, HeritageGold),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            autoFitCameraBounds = false
                            manualZoomMultiplier = (manualZoomMultiplier * 1.2f).coerceAtMost(3.0f)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Zoom In",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = CardPureWhite,
                    border = BorderStroke(1.2.dp, HeritageGold),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            autoFitCameraBounds = false
                            manualZoomMultiplier = (manualZoomMultiplier / 1.2f).coerceAtLeast(0.65f)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Zoom Out",
                            tint = RoyalMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Live Coordinates & Helper Status Pill at Bottom of Map
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, BrightGold),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        "📍 पीड़ित: (%.4f, %.4f)  •  🚗 सहायक लाइव: (%.4f, %.4f)",
                        session.distressedLocation.latitude,
                        session.distressedLocation.longitude,
                        session.helperCurrentLocation.latitude,
                        session.helperCurrentLocation.longitude
                    ),
                    color = BrightGold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // 3. DYNAMIC TRACKING BANNER AT BOTTOM (REMAINING DISTANCE, ETA, QUICK CALL, END SESSION)
        Surface(
            color = CardPureWhite,
            shadowElevation = 12.dp,
            border = BorderStroke(1.6.dp, HeritageGold),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dynamic_tracking_bottom_banner")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Real-Time Remaining Distance & ETA Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Remaining Distance Metric Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmergencyLightRedBg,
                        border = BorderStroke(1.4.dp, EmergencyRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "📏 लाइव दूरी (Live Distance)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmergencyRed
                            )
                            Text(
                                text = session.remainingDistanceFormattedHindi,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon,
                                modifier = Modifier.testTag("live_tracking_remaining_distance")
                            )
                        }
                    }

                    // ETA Metric Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PrivacyGreenTint,
                        border = BorderStroke(1.4.dp, PrivacyGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "⏱️ आगमन समय (Live ETA)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrivacyGreen
                            )
                            Text(
                                text = session.etaFormattedHindi,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrivacyGreen,
                                modifier = Modifier.testTag("live_tracking_eta_text")
                            )
                        }
                    }
                }

                // Route Progress Bar + Helper Info
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "सहायक: ${session.helperNameHindi} (${session.helperVehicleHindi})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(session.routeProgressFraction * 100).toInt()}% मार्ग पूर्ण",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavRouteBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { session.routeProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (session.hasArrived) PrivacyGreen else NavRouteBrightBlue,
                        trackColor = SoftGoldCream
                    )
                }

                // Bottom Action Buttons: Direct Quick Call (Intent.ACTION_DIAL) & End Tracking Session
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Direct Quick Call Button while driving/moving
                    Button(
                        onClick = {
                            val cleanPhone = session.helperPhone.filter { it.isDigit() || it == '+' }
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("live_tracking_quick_call_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavRouteBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Direct Quick Call",
                            tint = BrightGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "📞 तुरंत कॉल करें",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    // Action to finish: "सहायता पूर्ण हुई (End Tracking Session)"
                    Button(
                        onClick = onEndTrackingSession,
                        modifier = Modifier
                            .weight(1.15f)
                            .height(46.dp)
                            .testTag("end_emergency_tracking_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrivacyGreen,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "End Tracking Session",
                            tint = BrightGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "सहायता पूर्ण हुई (End Session)",
                            fontSize = 11.8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// INTERACTIVE MAP CANVAS: AUTO-BOUNDING VIEWPORT, ROUTE POLYLINE, RED PIN & MOVING BLUE PIN
// ============================================================================

@Composable
private fun TwoWayEmergencyRouteMapCanvas(
    session: LiveEmergencyTrackingSession,
    autoFitCameraBounds: Boolean,
    manualZoomMultiplier: Float,
    manualPanOffset: Offset,
    onGestureZoomPan: (Float, Offset) -> Unit
) {
    val textMeasurer = rememberTextMeasurer()

    val infiniteTransition = rememberInfiniteTransition(label = "map_pins_pulse")
    val redPinPulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "red_sos_pulse"
    )
    val bluePinHalo by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blue_car_halo"
    )

    // Smoothly animate Helper (User B)'s latitude & longitude as it moves along the route
    val animatedHelperLat by animateFloatAsState(
        targetValue = session.helperCurrentLocation.latitude.toFloat(),
        animationSpec = tween(durationMillis = 950, easing = LinearEasing),
        label = "helper_lat"
    )
    val animatedHelperLng by animateFloatAsState(
        targetValue = session.helperCurrentLocation.longitude.toFloat(),
        animationSpec = tween(durationMillis = 950, easing = LinearEasing),
        label = "helper_lng"
    )

    val distressedLat = session.distressedLocation.latitude.toFloat()
    val distressedLng = session.distressedLocation.longitude.toFloat()

    // Compute dynamic camera bounding box covering both User A (Red Pin), User B (Moving Blue Pin), and nearby route context
    val minLatRaw = min(distressedLat, animatedHelperLat)
    val maxLatRaw = max(distressedLat, animatedHelperLat)
    val minLngRaw = min(distressedLng, animatedHelperLng)
    val maxLngRaw = max(distressedLng, animatedHelperLng)

    val latSpan = max(maxLatRaw - minLatRaw, 0.0022f)
    val lngSpan = max(maxLngRaw - minLngRaw, 0.0022f)

    val targetCenterLat = (minLatRaw + maxLatRaw) / 2f
    val targetCenterLng = (minLngRaw + maxLngRaw) / 2f

    val animatedCenterLat by animateFloatAsState(
        targetValue = targetCenterLat,
        animationSpec = tween(durationMillis = 800),
        label = "cam_center_lat"
    )
    val animatedCenterLng by animateFloatAsState(
        targetValue = targetCenterLng,
        animationSpec = tween(durationMillis = 800),
        label = "cam_center_lng"
    )
    val animatedSpanLat by animateFloatAsState(
        targetValue = latSpan * 1.85f,
        animationSpec = tween(durationMillis = 800),
        label = "cam_span_lat"
    )
    val animatedSpanLng by animateFloatAsState(
        targetValue = lngSpan * 1.85f,
        animationSpec = tween(durationMillis = 800),
        label = "cam_span_lng"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(MapLandCream)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onGestureZoomPan(zoom, pan)
                }
            }
    ) {
        try {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            val effectiveZoom = (if (autoFitCameraBounds) 1.0f else manualZoomMultiplier).coerceAtLeast(0.1f)
            val effectivePan = if (autoFitCameraBounds) Offset.Zero else manualPanOffset
            val safeSpanLng = max(animatedSpanLng / effectiveZoom, 0.0001f)
            val safeSpanLat = max(animatedSpanLat / effectiveZoom, 0.0001f)

            fun latLngToScreen(lat: Double, lng: Double): Offset {
            val normX = ((lng.toFloat() - animatedCenterLng) / safeSpanLng) + 0.5f
            val normY = 0.5f - ((lat.toFloat() - animatedCenterLat) / safeSpanLat)
            return Offset(
                x = normX * w + effectivePan.x,
                y = normY * h + effectivePan.y
            )
        }

        // 1. Draw Google Maps-style city blocks, green parks, and water bodies
        drawRect(
            color = MapParkGreen,
            topLeft = Offset(w * 0.06f, h * 0.14f),
            size = Size(w * 0.28f, h * 0.22f)
        )
        drawRect(
            color = MapParkGreen,
            topLeft = Offset(w * 0.66f, h * 0.58f),
            size = Size(w * 0.26f, h * 0.24f)
        )
        drawRoundRect(
            color = MapWaterBlue,
            topLeft = Offset(w * 0.70f, h * 0.10f),
            size = Size(w * 0.24f, h * 0.16f),
            cornerRadius = CornerRadius(24f, 24f)
        )

        // 2. Draw background urban road grid
        val gridCols = 6
        val gridRows = 7
        for (c in 1 until gridCols) {
            val x = w * (c.toFloat() / gridCols) + (effectivePan.x * 0.25f)
            drawLine(
                color = MapRoadWhite,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = if (c % 2 == 0) 14f else 7f
            )
        }
        for (r in 1 until gridRows) {
            val y = h * (r.toFloat() / gridRows) + (effectivePan.y * 0.25f)
            drawLine(
                color = if (r == 3) MapHighwayAmber else MapRoadWhite,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (r == 3) 20f else 9f
            )
        }

        // 3. Project all route waypoints onto screen coordinates
        val waypointOffsets = session.routeWaypoints.map { wp ->
            latLngToScreen(wp.point.latitude, wp.point.longitude)
        }
        val helperScreenPos = latLngToScreen(animatedHelperLat.toDouble(), animatedHelperLng.toDouble())
        val distressedScreenPos = latLngToScreen(distressedLat.toDouble(), distressedLng.toDouble())

        // 4. Draw full underlying road casing for the route
        if (waypointOffsets.size >= 2) {
            val fullRoadPath = Path().apply {
                moveTo(waypointOffsets.first().x, waypointOffsets.first().y)
                for (i in 1 until waypointOffsets.size) {
                    lineTo(waypointOffsets[i].x, waypointOffsets[i].y)
                }
            }
            // Outer dark road border
            drawPath(
                path = fullRoadPath,
                color = Color(0xFF90A4AE),
                style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Traveled / base path in dashed light blue-grey
            drawPath(
                path = fullRoadPath,
                color = Color(0xFFCFD8DC),
                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // 5. Draw Active Remaining Route Polyline from Moving Helper (Marker 2) -> Upcoming Waypoints -> Distressed User (Marker 1)
        val totalSegments = (waypointOffsets.size - 1).coerceAtLeast(1)
        val currentSegIdx = (session.routeProgressFraction * totalSegments).toInt().coerceIn(0, totalSegments - 1)

        val activeRoutePath = Path().apply {
            moveTo(helperScreenPos.x, helperScreenPos.y)
            for (i in (currentSegIdx + 1) until waypointOffsets.size) {
                lineTo(waypointOffsets[i].x, waypointOffsets[i].y)
            }
            lineTo(distressedScreenPos.x, distressedScreenPos.y)
        }

        // Outer glowing halo of the active route polyline
        drawPath(
            path = activeRoutePath,
            color = NavRouteGlowBlue.copy(alpha = 0.55f),
            style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Core Google Directions Navigation Blue Polyline
        drawPath(
            path = activeRoutePath,
            color = NavRouteBrightBlue,
            style = Stroke(width = 13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Animated directional dashes along the polyline
        drawPath(
            path = activeRoutePath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(
                width = 4.5f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 18f), phase = (1f - redPinPulse) * 64f)
            )
        )

        // Draw intermediate turn waypoint nodes along the active route
        for (i in (currentSegIdx + 1) until (waypointOffsets.size - 1)) {
            val wpPos = waypointOffsets[i]
            drawCircle(
                color = Color.White,
                radius = 8f,
                center = wpPos
            )
            drawCircle(
                color = NavRouteBlue,
                radius = 5f,
                center = wpPos
            )
        }

        // 6. DRAW MARKER 1 (RED PIN): DISTRESSED MEMBER (USER A'S STATIONARY/CURRENT GPS LOCATION)
        // Pulsing SOS radar rings around User A
        drawCircle(
            color = EmergencyRed.copy(alpha = (1f - redPinPulse) * 0.38f),
            radius = 28f + (redPinPulse * 68f),
            center = distressedScreenPos
        )
        drawCircle(
            color = EmergencyRed.copy(alpha = (1f - redPinPulse) * 0.65f),
            radius = 22f + (redPinPulse * 40f),
            center = distressedScreenPos,
            style = Stroke(width = 3f)
        )
        // Red Pin Outer White Halo
        drawCircle(
            color = Color.White,
            radius = 24f,
            center = distressedScreenPos
        )
        // Red Pin Core Circle
        drawCircle(
            color = EmergencyRed,
            radius = 19f,
            center = distressedScreenPos
        )
        // Inner Gold Cross / Center Dot
        drawCircle(
            color = BrightGold,
            radius = 7f,
            center = distressedScreenPos
        )

        // Red Pin Label Callout
        val redPinLabel = textMeasurer.measure(
            text = "📍 ${session.distressedUserNameHindi.take(15)} (SOS)",
            style = TextStyle(
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        val redLabelW = redPinLabel.size.width + 20f
        val redLabelH = redPinLabel.size.height + 10f
        val redMaxX = (w - redLabelW - 8f).coerceAtLeast(8f)
        val redLabelTopLeft = Offset(
            x = (distressedScreenPos.x - redLabelW / 2f).coerceIn(8f, redMaxX),
            y = (distressedScreenPos.y - 32f - redLabelH).coerceAtLeast(54f)
        )
        drawRoundRect(
            color = EmergencyRed,
            topLeft = redLabelTopLeft,
            size = Size(redLabelW, redLabelH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawText(
            textLayoutResult = redPinLabel,
            topLeft = Offset(redLabelTopLeft.x + 10f, redLabelTopLeft.y + 5f)
        )

        // 7. DRAW MARKER 2 (MOVING BLUE CAR/PERSON PIN): HELPING MEMBER (USER B'S MOVING GPS LOCATION)
        drawCircle(
            color = NavRouteBrightBlue.copy(alpha = 0.28f),
            radius = 30f * bluePinHalo,
            center = helperScreenPos
        )
        drawCircle(
            color = Color.White,
            radius = 24f,
            center = helperScreenPos
        )
        drawCircle(
            color = NavRouteBlue,
            radius = 19f,
            center = helperScreenPos
        )
        // Vehicle / Person Icon glyph inside Blue Pin
        val helperGlyph = textMeasurer.measure(
            text = if (session.helperIsCarPin) "🚗" else "🏃",
            style = TextStyle(fontSize = 13.sp)
        )
        drawText(
            textLayoutResult = helperGlyph,
            topLeft = Offset(
                x = helperScreenPos.x - helperGlyph.size.width / 2f,
                y = helperScreenPos.y - helperGlyph.size.height / 2f
            )
        )

        // Blue Pin Floating Label Callout
        val bluePinLabel = textMeasurer.measure(
            text = "${if (session.helperIsCarPin) "🚗" else "🏃"} ${session.helperNameHindi.take(14)} • ${session.remainingDistanceMeters}m",
            style = TextStyle(
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        val blueLabelW = bluePinLabel.size.width + 20f
        val blueLabelH = bluePinLabel.size.height + 10f
        val blueMaxX = (w - blueLabelW - 8f).coerceAtLeast(8f)
        val blueLabelTopLeft = Offset(
            x = (helperScreenPos.x - blueLabelW / 2f).coerceIn(8f, blueMaxX),
            y = (helperScreenPos.y + 28f).coerceAtMost((h - blueLabelH - 48f).coerceAtLeast(54f))
        )
        drawRoundRect(
            color = NavRouteBlue,
            topLeft = blueLabelTopLeft,
            size = Size(blueLabelW, blueLabelH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawText(
            textLayoutResult = bluePinLabel,
            topLeft = Offset(blueLabelTopLeft.x + 10f, blueLabelTopLeft.y + 5f)
        )
        } catch (t: Throwable) {
            android.util.Log.w("MapCanvas", "Map canvas drawing caught exception: ${t.message}")
        }
    }
}

// ============================================================================
// 3. NEARBY EMERGENCY COMMUNITY RADAR HUB SECTION & HOME CARD
// ============================================================================

@Composable
fun NearbyEmergencyRadarHomeBannerCard(
    uiState: SamajUiState,
    onDispatchSignalToHelper: (NearbyEmergencyHelper, String) -> Unit,
    onOpenFullRadarModule: () -> Unit,
    onResumeActiveTracking: () -> Unit,
    onStartVoiceCall: (SamajMember) -> Unit = {},
    onStartVideoCall: (SamajMember) -> Unit = {}
) {
    val activeSession = uiState.activeEmergencyTrackingSession
    val currentUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid
    val liveRadarMembers = remember(
        uiState.allMembers,
        uiState.liveUserLocationLatLng,
        uiState.currentUser.district,
        uiState.currentUser.state,
        currentUid
    ) {
        buildRankedRadarMembers(
            allMembers = uiState.allMembers,
            currentUid = currentUid,
            userLatLng = uiState.liveUserLocationLatLng,
            userDistrict = uiState.currentUser.district,
            userState = uiState.currentUser.state
        )
    }
    val topLiveMember = liveRadarMembers.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("home_nearby_emergency_radar_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.8.dp, EmergencyRed),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmergencyRed, NavRouteBlue)
                                )
                            )
                            .border(1.5.dp, BrightGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = "Nearby Live Community Radar",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = EmergencyRed,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LIVE GPS RADAR",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${liveRadarMembers.size} लाइव सदस्य",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavRouteBlue
                            )
                        }
                        Text(
                            text = "लाइव लोकेशन समाज रडार व कॉल",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Text(
                            text = "नंबर दिखाए बिना नज़दीकी समाज सदस्यों से सीधे ऑडियो/वीडियो कॉल पर जुड़ें",
                            fontSize = 11.sp,
                            color = TextDarkBrown,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenFullRadarModule,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, EmergencyRed),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("open_full_emergency_radar_button")
                ) {
                    Text(
                        text = "रडार खोलें",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmergencyRed
                    )
                }
            }

            if (activeSession != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrivacyGreenTint,
                    border = BorderStroke(1.4.dp, PrivacyGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResumeActiveTracking() }
                        .testTag("resume_active_tracking_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🟢 लाइव टू-वे ट्रैकिंग सक्रिय: ${activeSession.helperNameHindi}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrivacyGreen
                            )
                            Text(
                                text = "${activeSession.remainingDistanceFormattedHindi} • ${activeSession.etaFormattedHindi}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon
                            )
                        }
                        Button(
                            onClick = onResumeActiveTracking,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = "लाइव मैप",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else if (topLiveMember != null) {
                val nearest = topLiveMember.member
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftGoldCream.copy(alpha = 0.7f),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                RoyalMemberAvatar(
                                    initials = nearest.avatarInitials,
                                    size = 42.dp,
                                    isVerified = nearest.isVerifiedMember,
                                    avatarStyleId = nearest.avatarStyleId,
                                    photoUrl = nearest.photoStatusLabel
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nearest.fullName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalMaroon,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "📍 ${nearest.formattedLocation}",
                                        fontSize = 11.sp,
                                        color = TextDarkBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                color = NavRouteBlue,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = topLiveMember.badgeLabel,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onStartVoiceCall(nearest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("home_radar_audio_call_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrivacyGreen),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("ऑडियो कॉल", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Button(
                                onClick = { onStartVideoCall(nearest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("home_radar_video_call_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("वीडियो कॉल", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class RankedRadarMember(
    val member: SamajMember,
    val distanceKm: Double?,
    val matchTier: Int, // 0 = Real GPS, 1 = Same District, 2 = Same State, 3 = All India
    val badgeLabel: String
)

private fun formatDistanceBadge(distanceKm: Double): String {
    return "📏 ${LiveGpsLocationHelper.formatDistanceKmHindi(distanceKm)}"
}

private fun buildRankedRadarMembers(
    allMembers: List<SamajMember>,
    currentUid: String,
    userLatLng: EmergencyLatLng?,
    userDistrict: String,
    userState: String
): List<RankedRadarMember> {
    val normUserDistrict = userDistrict.trim().lowercase()
    val normUserState = userState.trim().lowercase()
    val hasValidUserCoords = userLatLng != null &&
        LiveGpsLocationHelper.isValidNonZeroCoord(userLatLng.latitude, userLatLng.longitude)

    return allMembers
        .filter { it.uid.isNotBlank() && it.uid != currentUid && it.fullName.isNotBlank() }
        .map { member ->
            val realDistKm = if (hasValidUserCoords) {
                LiveGpsLocationHelper.distanceKmBetween(
                    userLatLng!!.latitude,
                    userLatLng.longitude,
                    member.latitude,
                    member.longitude
                )
            } else {
                null
            }
            val sameDistrict = normUserDistrict.isNotBlank() &&
                (member.district.trim().lowercase().contains(normUserDistrict) ||
                    normUserDistrict.contains(member.district.trim().lowercase()).takeIf { member.district.isNotBlank() } == true)
            val sameState = normUserState.isNotBlank() &&
                (member.state.trim().lowercase().contains(normUserState) ||
                    normUserState.contains(member.state.trim().lowercase()).takeIf { member.state.isNotBlank() } == true)

            val tier = when {
                realDistKm != null -> 0
                sameDistrict -> 1
                sameState -> 2
                else -> 3
            }
            val badge = when {
                realDistKm != null -> formatDistanceBadge(realDistKm)
                sameDistrict -> "📍 एक ही जिला"
                sameState -> "📍 एक ही राज्य"
                else -> "📍 लाइव सदस्य"
            }
            RankedRadarMember(
                member = member,
                distanceKm = realDistKm,
                matchTier = tier,
                badgeLabel = badge
            )
        }
        .sortedWith(
            compareBy<RankedRadarMember> { it.matchTier }
                .thenBy { it.distanceKm ?: Double.MAX_VALUE }
                .thenBy { it.member.fullName.lowercase() }
        )
}

private suspend fun reverseGeocodeLocationLabel(
    context: Context,
    lat: Double,
    lng: Double,
    fallback: String
): String = withContext(Dispatchers.IO) {
    runCatching {
        val geocoder = Geocoder(context, Locale("hi", "IN"))
        @Suppress("DEPRECATION")
        val list = geocoder.getFromLocation(lat, lng, 1)
        val addr = list?.firstOrNull()
        val parts = listOfNotNull(
            addr?.subLocality?.takeIf { it.isNotBlank() },
            addr?.locality?.takeIf { it.isNotBlank() },
            addr?.subAdminArea?.takeIf { it.isNotBlank() },
            addr?.adminArea?.takeIf { it.isNotBlank() }
        ).distinct()
        if (parts.isNotEmpty()) parts.take(3).joinToString(", ") else fallback
    }.getOrDefault(fallback)
}

@Composable
fun NearbyEmergencyCommunityRadarSection(
    uiState: SamajUiState,
    onUpdateDistressReason: (String) -> Unit,
    onDispatchEmergencySignal: (NearbyEmergencyHelper, String) -> Unit,
    onOpenLiveTrackingScreen: () -> Unit,
    onEndTrackingSession: () -> Unit,
    onLiveLocationUpdated: (latitude: Double, longitude: Double, landmarkHindi: String) -> Unit = { _, _, _ -> },
    onRefreshData: () -> Unit = {},
    onStartVoiceCall: (SamajMember) -> Unit = {},
    onStartVideoCall: (SamajMember) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var customDistressInput by remember(uiState.selectedDistressReasonHindi) {
        mutableStateOf(uiState.selectedDistressReasonHindi)
    }
    var locationSearchQuery by remember { mutableStateOf("") }
    var selectedRadarFilterMode by remember { mutableIntStateOf(0) } // 0: Nearby/Smart, 1: District, 2: State
    var selectedRadiusKm by remember { mutableStateOf<Int?>(null) }
    var detectedPlaceLabel by remember { mutableStateOf("") }
    var hasLocationPermission by remember {
        mutableStateOf(LiveGpsLocationHelper.hasLocationPermission(context))
    }
    var isGpsEnabled by remember {
        mutableStateOf(LiveGpsLocationHelper.isGpsEnabled(context))
    }
    var isFetchingGps by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    var gpsStatusNote by remember { mutableStateOf("") }

    fun captureAndSyncLiveGps() {
        val permOk = LiveGpsLocationHelper.hasLocationPermission(context)
        hasLocationPermission = permOk
        val gpsOn = LiveGpsLocationHelper.isGpsEnabled(context)
        isGpsEnabled = gpsOn
        if (!permOk) {
            gpsStatusNote = "लाइव GPS लोकेशन के लिए 'लोकेशन अनुमति दें' दबाएं।"
            return
        }
        if (!gpsOn) {
            gpsStatusNote = "मोबाइल का GPS बंद है। कृपया 'GPS चालू करें' दबाएं।"
            return
        }
        if (isFetchingGps) return
        isFetchingGps = true
        gpsStatusNote = "लाइव GPS लोकेशन प्राप्त हो रही है..."
        coroutineScope.launch {
            val result = LiveGpsLocationHelper.fetchLiveLocation(context)
            isFetchingGps = false
            isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
            result.onSuccess { coords ->
                val fallbackLabel = uiState.currentUser.formattedLocation.ifBlank { "लाइव GPS लोकेशन" }
                gpsStatusNote = String.format(Locale.US, "लाइव GPS सक्रिय: %.4f, %.4f", coords.first, coords.second)
                onLiveLocationUpdated(coords.first, coords.second, fallbackLabel)
                val geocoded = reverseGeocodeLocationLabel(context, coords.first, coords.second, fallbackLabel)
                detectedPlaceLabel = geocoded
                gpsStatusNote = String.format(Locale.US, "%s (%.4f, %.4f)", geocoded, coords.first, coords.second)
                onLiveLocationUpdated(coords.first, coords.second, geocoded)
            }.onFailure { err ->
                gpsStatusNote = err.message ?: "लाइव GPS लोकेशन प्राप्त नहीं हो सकी। पुनः प्रयास करें।"
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        runCatching {
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            hasLocationPermission = granted
            isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
            if (granted) {
                captureAndSyncLiveGps()
            } else {
                gpsStatusNote = "लोकेशन अनुमति अस्वीकृत है। आप नीचे शहर/ज़िला/गाँव लिखकर खोज सकते हैं।"
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    LaunchedEffect(hasLocationPermission) {
        isGpsEnabled = LiveGpsLocationHelper.isGpsEnabled(context)
        if (hasLocationPermission && isGpsEnabled) {
            runCatching { captureAndSyncLiveGps() }
        }
    }

    val currentUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid
    val effectiveDistrictFilter = uiState.currentUser.district.ifBlank { detectedPlaceLabel.split(",").firstOrNull().orEmpty().trim() }
    val effectiveStateFilter = uiState.currentUser.state

    val effectiveUserLatLng = remember(uiState.liveUserLocationLatLng, uiState.currentUser.latitude, uiState.currentUser.longitude) {
        val live = uiState.liveUserLocationLatLng
        if (live != null && LiveGpsLocationHelper.isValidNonZeroCoord(live.latitude, live.longitude)) {
            live
        } else if (LiveGpsLocationHelper.isValidNonZeroCoord(uiState.currentUser.latitude, uiState.currentUser.longitude)) {
            EmergencyLatLng(
                latitude = uiState.currentUser.latitude!!,
                longitude = uiState.currentUser.longitude!!,
                landmarkHindi = uiState.currentUser.formattedLocation.ifBlank { "लाइव GPS लोकेशन" }
            )
        } else {
            null
        }
    }

    val rankedAllMembers by androidx.compose.runtime.produceState(
        initialValue = emptyList<RankedRadarMember>(),
        uiState.allMembers,
        effectiveUserLatLng,
        effectiveDistrictFilter,
        effectiveStateFilter,
        currentUid
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            buildRankedRadarMembers(
                allMembers = uiState.allMembers,
                currentUid = currentUid,
                userLatLng = effectiveUserLatLng,
                userDistrict = effectiveDistrictFilter,
                userState = effectiveStateFilter
            )
        }
    }

    var debouncedLocationQuery by remember { mutableStateOf(locationSearchQuery) }
    LaunchedEffect(locationSearchQuery) {
        if (locationSearchQuery.isBlank()) {
            debouncedLocationQuery = ""
        } else {
            kotlinx.coroutines.delay(250L)
            debouncedLocationQuery = locationSearchQuery
        }
    }

    val normalizedQuery = remember(debouncedLocationQuery) {
        debouncedLocationQuery.trim().lowercase()
    }
    val queryTokens = remember(normalizedQuery) {
        normalizedQuery
            .split(" ", ",", "-", "/")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    val visibleRadarMembers by androidx.compose.runtime.produceState(
        initialValue = emptyList<RankedRadarMember>(),
        rankedAllMembers,
        queryTokens,
        selectedRadarFilterMode,
        selectedRadiusKm,
        effectiveUserLatLng,
        effectiveDistrictFilter,
        effectiveStateFilter
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val afterSearch = if (queryTokens.isEmpty()) {
                rankedAllMembers
            } else {
                rankedAllMembers.filter { entry ->
                    val m = entry.member
                    val searchable = listOf(
                        m.fullName,
                        m.villageOrWard,
                        m.tehsilOrCity,
                        m.district,
                        m.state,
                        m.workLocation,
                        m.gotraOrLineage,
                        m.designation
                    ).joinToString(" ").lowercase()
                    queryTokens.all { token -> searchable.contains(token) }
                }
            }

            val afterScope = if (queryTokens.isNotEmpty()) {
                afterSearch
            } else {
                when (selectedRadarFilterMode) {
                    1 -> afterSearch.filter {
                        it.matchTier <= 1 ||
                            (effectiveDistrictFilter.isNotBlank() && it.member.district.equals(effectiveDistrictFilter, ignoreCase = true))
                    }
                    2 -> afterSearch.filter {
                        it.matchTier <= 2 ||
                            (effectiveStateFilter.isNotBlank() && it.member.state.equals(effectiveStateFilter, ignoreCase = true))
                    }
                    else -> afterSearch
                }
            }

            if (selectedRadiusKm != null && effectiveUserLatLng != null) {
                afterScope
                    .filter { it.distanceKm != null && it.distanceKm <= selectedRadiusKm!!.toDouble() }
                    .sortedBy { it.distanceKm }
            } else {
                afterScope
            }
        }
    }

    val filteredHelpers by androidx.compose.runtime.produceState(
        initialValue = uiState.nearbyEmergencyHelpers,
        uiState.nearbyEmergencyHelpers,
        queryTokens
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            if (queryTokens.isEmpty()) {
                uiState.nearbyEmergencyHelpers
            } else {
                uiState.nearbyEmergencyHelpers.filter { helper ->
                    val text = "${helper.helperNameHindi} ${helper.currentLandmarkHindi} ${helper.designationHindi} ${helper.bloodGroupLabel}".lowercase()
                    queryTokens.all { text.contains(it) }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("nearby_emergency_radar_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. RUNTIME PERMISSIONS (GPS LOCATION + NOTIFICATIONS) & REAL LOCATION SEARCH CARD
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.5.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        Text(
                            text = "📍 लाइव लोकेशन, रडार व क्षेत्र खोज",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (hasLocationPermission) {
                                    runCatching { captureAndSyncLiveGps() }
                                }
                                onRefreshData()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftGoldCream)
                                .border(1.dp, HeritageGold, RoundedCornerShape(10.dp))
                                .testTag("radar_refresh_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "रडार व GPS रिफ्रेश करें",
                                tint = RoyalMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!hasLocationPermission) {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                } else if (!isGpsEnabled) {
                                    LiveGpsLocationHelper.openLocationSettings(context)
                                } else {
                                    runCatching { captureAndSyncLiveGps() }
                                }
                            },
                            enabled = !isFetchingGps,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("radar_request_location_permission_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    !hasLocationPermission -> NavRouteBlue
                                    !isGpsEnabled -> EmergencyRed
                                    else -> PrivacyGreen
                                }
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (isFetchingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = if (!isGpsEnabled && hasLocationPermission) Icons.Default.LocationOn else Icons.Default.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when {
                                    isFetchingGps -> "खोज रहे हैं..."
                                    !hasLocationPermission -> "लोकेशन अनुमति दें"
                                    !isGpsEnabled -> "GPS चालू करें"
                                    else -> "GPS अपडेट करें ✓"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }

                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = {
                                    if (!hasNotificationPermission) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("radar_request_notification_permission_btn"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (hasNotificationPermission) PrivacyGreen else EmergencyRed
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (hasNotificationPermission) PrivacyGreen else EmergencyRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (hasNotificationPermission) "अलर्ट चालू ✓" else "नोटिफिकेशन अनुमति",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (hasNotificationPermission) PrivacyGreen else EmergencyRed,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    val activeLatLng = effectiveUserLatLng
                    val gpsSummary = when {
                        gpsStatusNote.isNotBlank() -> gpsStatusNote
                        activeLatLng != null -> String.format(
                            Locale.US,
                            "%s (%.4f, %.4f)",
                            activeLatLng.landmarkHindi,
                            activeLatLng.latitude,
                            activeLatLng.longitude
                        )
                        !hasLocationPermission -> "लाइव GPS लोकेशन के लिए ऊपर 'लोकेशन अनुमति दें' दबाएं या नीचे क्षेत्र खोजें"
                        !isGpsEnabled -> "मोबाइल का GPS बंद है — कृपया ऊपर 'GPS चालू करें' दबाएं"
                        else -> "GPS अनुमति प्राप्त — ताज़ा लोकेशन के लिए 'GPS अपडेट करें' दबाएं"
                    }
                    Text(
                        text = "🛰️ $gpsSummary",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasLocationPermission && isGpsEnabled) PrivacyGreen else TextMutedBrown
                    )

                    OutlinedTextField(
                        value = locationSearchQuery,
                        onValueChange = { locationSearchQuery = it },
                        placeholder = {
                            Text("शहर, जिला, तहसील, गाँव, राज्य या नाम लिखकर खोजें...", fontSize = 12.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "लोकेशन खोजें", tint = SaffronPrimary)
                        },
                        trailingIcon = {
                            if (locationSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { locationSearchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "साफ़ करें")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("radar_location_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronPrimary,
                            unfocusedBorderColor = HeritageGold
                        )
                    )

                    // Quick Location Scope Filter Chips (Zero Fake Data — Real Live DB Filtering)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val scopeChips = listOf(
                            0 to "📡 नज़दीकी / सभी (${rankedAllMembers.size})",
                            1 to "🏙️ मेरा जिला (${effectiveDistrictFilter.ifBlank { "जिला" }})",
                            2 to "🗺️ मेरा राज्य (${effectiveStateFilter.ifBlank { "राज्य" }})"
                        )
                        scopeChips.forEach { (mode, label) ->
                            val isSelected = selectedRadarFilterMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedRadarFilterMode = mode
                                    if (locationSearchQuery.isNotBlank()) locationSearchQuery = ""
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = SoftGoldCream
                                ),
                                modifier = Modifier.testTag("radar_scope_chip_$mode")
                            )
                        }
                    }

                    // Exact GPS Radius Filter Chips (strictly ignores missing / (0,0) coordinates)
                    Text(
                        text = "सटीक GPS दूरी दायरा (नज़दीकी पहले):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val radiusChips: List<Pair<Int?, String>> = listOf(
                            null to "सभी दूरी",
                            5 to "5 किमी",
                            10 to "10 किमी",
                            25 to "25 किमी",
                            50 to "50 किमी",
                            100 to "100 किमी"
                        )
                        radiusChips.forEach { (km, label) ->
                            val isSelected = selectedRadiusKm == km
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedRadiusKm = km
                                    if (km != null && (effectiveUserLatLng == null || !isGpsEnabled)) {
                                        if (!hasLocationPermission) {
                                            locationPermissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        } else {
                                            captureAndSyncLiveGps()
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmergencyRed,
                                    selectedLabelColor = Color.White,
                                    containerColor = SoftGoldCream
                                ),
                                modifier = Modifier.testTag("radar_radius_chip_${km ?: "all"}")
                            )
                        }
                    }
                    if (selectedRadiusKm != null && effectiveUserLatLng == null) {
                        Text(
                            text = "नोट: ${selectedRadiusKm} किमी फ़िल्टर के लिए लाइव GPS लोकेशन चालू होना आवश्यक है।",
                            fontSize = 10.5.sp,
                            color = EmergencyRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        color = PrivacyGreenTint,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PrivacyGreen.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = PrivacyGreen, modifier = Modifier.size(14.dp))
                            Text(
                                text = "रडार कॉल प्राइवेसी: किसी भी सदस्य का मोबाइल नंबर नहीं दिखेगा — सीधे ऐप के अंदर ऑडियो/वीडियो कॉल पर जुड़ें।",
                                fontSize = 10.8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrivacyGreen
                            )
                        }
                    }
                }
            }
        }
        // 1. ACTIVE TWO-WAY TRACKING SESSION BANNER (IF ACTIVE)
        val activeSession = uiState.activeEmergencyTrackingSession
        if (activeSession != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PrivacyGreenTint),
                    border = BorderStroke(1.8.dp, PrivacyGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🟢 लाइव टू-वे नेविगेशन सत्र चालू है",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrivacyGreen
                            )
                            Text(
                                text = "${(activeSession.routeProgressFraction * 100).toInt()}% पूर्ण",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavRouteBlue
                            )
                        }
                        Text(
                            text = "सहायक: ${activeSession.helperNameHindi} • ${activeSession.remainingDistanceFormattedHindi} • ${activeSession.etaFormattedHindi}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenLiveTrackingScreen,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(40.dp)
                                    .testTag("open_active_live_tracking_room_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavRouteBlue)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = null,
                                    tint = BrightGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "लाइव रूट मैप खोलें",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            OutlinedButton(
                                onClick = onEndTrackingSession,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, EmergencyRed)
                            ) {
                                Text(
                                    text = "सहायता पूर्ण हुई",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmergencyRed
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. INTERACTIVE COMMUNITY RADAR SWEEP VISUALIZER CARD
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.6.dp, HeritageGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📡 लाइव लोकेशन समाज रडार (Live Radar)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalMaroon
                            )
                            Text(
                                text = "आपकी वास्तविक GPS व चुनी गई लोकेशन के आधार पर लाइव डेटाबेस सदस्य",
                                fontSize = 11.5.sp,
                                color = TextMutedBrown
                            )
                        }
                        Surface(
                            color = EmergencyLightRedBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmergencyRed)
                        ) {
                            Text(
                                text = "${visibleRadarMembers.size} लाइव",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmergencyRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Animated Radar Sweep Graphic reflecting real live members
                    _CommunityRadarSweepBox(
                        helpers = uiState.nearbyEmergencyHelpers,
                        liveMembersCount = visibleRadarMembers.size,
                        currentUserName = uiState.currentUser.fullName
                    )

                    val mapsKeyReady = remember(context) {
                        runCatching { GoogleMapsConfigHelper.isGoogleMapsConfigured(context) }.getOrDefault(false)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (mapsKeyReady) PrivacyGreenTint else SoftGoldCream,
                        border = BorderStroke(
                            1.dp,
                            if (mapsKeyReady) PrivacyGreen.copy(alpha = 0.5f) else HeritageGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (mapsKeyReady) Icons.Default.Verified else Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (mapsKeyReady) PrivacyGreen else DeepSaffron,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = context.getString(
                                    if (mapsKeyReady) R.string.maps_status_active
                                    else R.string.maps_status_fallback
                                ),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (mapsKeyReady) PrivacyGreen else RoyalMaroon
                            )
                        }
                    }
                }
            }
        }

        // 3. DISTRESS NOTE SELECTOR & CUSTOM INPUT
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                border = BorderStroke(1.2.dp, HeritageGold)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "✍️ आपातकालीन स्थिति / संदेश (Distress Note):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmergencyRadarSampleRepository.presetDistressReasonsHindi.forEachIndexed { idx, preset ->
                            val isSelected = customDistressInput == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    customDistressInput = preset
                                    onUpdateDistressReason(preset)
                                },
                                label = {
                                    Text(
                                        text = preset.take(34) + "...",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmergencyRed,
                                    selectedLabelColor = Color.White,
                                    containerColor = SoftGoldCream
                                ),
                                modifier = Modifier.testTag("distress_reason_chip_$idx")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customDistressInput,
                        onValueChange = {
                            customDistressInput = it
                            onUpdateDistressReason(it)
                        },
                        label = { Text("सहायक के लिए आपातकालीन नोट लिखें", fontSize = 11.5.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("distress_note_input_field"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmergencyRed,
                            unfocusedBorderColor = HeritageGold
                        )
                    )
                }
            }
        }

        // 4. HEADER FOR LIVE RADAR MEMBERS (REAL FIRESTORE DATA)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (normalizedQuery.isNotBlank()) {
                        "🔍 \"$locationSearchQuery\" क्षेत्र के सदस्य (${visibleRadarMembers.size})"
                    } else {
                        "📡 नज़दीकी व लाइव समाज सदस्य (${visibleRadarMembers.size})"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalMaroon,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (effectiveUserLatLng != null) "GPS सिंक ✓" else "लाइव DB ✓",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrivacyGreen
                )
            }
        }

        // 5. LIVE RADAR MEMBER CARDS WITH NUMBER-HIDDEN IN-APP AUDIO & VIDEO CALL BUTTONS
        if (visibleRadarMembers.isEmpty() && filteredHelpers.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (normalizedQuery.isNotBlank()) {
                                "खोजे गए स्थान \"$locationSearchQuery\" में अभी कोई पंजीकृत सदस्य नहीं मिला"
                            } else {
                                "इस फ़िल्टर में अभी कोई सदस्य नहीं मिला"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "आप ऊपर 'सभी' चुनें या किसी अन्य शहर, जिला, तहसील या राज्य का नाम लिखकर खोजें।",
                            fontSize = 11.5.sp,
                            color = TextMutedBrown,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = visibleRadarMembers,
                key = { "radar_member_${it.member.uid}" },
                contentType = { "radar_member" }
            ) { entry ->
                val member = entry.member
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.3.dp, HeritageGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("radar_member_card_${member.uid}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalMemberAvatar(
                                initials = member.avatarInitials,
                                size = 48.dp,
                                isVerified = member.isVerifiedMember,
                                avatarStyleId = member.avatarStyleId,
                                photoUrl = member.photoStatusLabel
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = member.fullName,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalMaroon,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (member.isVerifiedMember) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "सत्यापित सदस्य",
                                            tint = PrivacyGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "📍 ${member.formattedLocation}",
                                    fontSize = 11.8.sp,
                                    color = TextDarkBrown,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (member.designation.isNotBlank() || member.gotraOrLineage.isNotBlank()) {
                                    Text(
                                        text = listOf(member.designation, member.gotraOrLineage)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • "),
                                        fontSize = 11.sp,
                                        color = DeepSaffron,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = if (entry.distanceKm != null) PrivacyGreenTint else SoftGoldCream,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (entry.distanceKm != null) PrivacyGreen else HeritageGold
                                )
                            ) {
                                Text(
                                    text = entry.badgeLabel,
                                    color = if (entry.distanceKm != null) PrivacyGreen else RoyalMaroon,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Privacy note + Number-Hidden In-App Audio & Video Call Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onStartVoiceCall(member) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("radar_audio_call_${member.uid}"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrivacyGreen,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "ऑडियो कॉल",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ऑडियो कॉल",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Button(
                                onClick = { onStartVideoCall(member) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("radar_video_call_${member.uid}"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronPrimary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "वीडियो कॉल",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "वीडियो कॉल",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            if (filteredHelpers.isNotEmpty()) {
                items(
                    items = filteredHelpers,
                    key = { it.id },
                    contentType = { "emergency_helper" }
                ) { helper ->
                    val matchedMember = uiState.allMembers.firstOrNull {
                        it.uid == helper.id || it.fullName.equals(helper.helperNameHindi, ignoreCase = true)
                    }
                    NearbyEmergencyHelperCard(
                        helper = helper,
                        onDispatchSignal = {
                            onDispatchEmergencySignal(helper, customDistressInput)
                        },
                        onDirectCall = {
                            if (matchedMember != null) {
                                onStartVoiceCall(matchedMember)
                            } else {
                                onStartVoiceCall(
                                    com.example.model.SamajMember(
                                        uid = helper.id,
                                        fullName = helper.helperNameHindi,
                                        gotraOrLineage = helper.gotraHindi,
                                        age = 0,
                                        education = "",
                                        areaType = com.example.model.AreaType.URBAN,
                                        state = uiState.currentUser.state,
                                        district = helper.currentLandmarkHindi,
                                        tehsilOrCity = "",
                                        villageOrWard = "",
                                        workType = com.example.model.WorkType.OTHER,
                                        designation = helper.designationHindi,
                                        workLocation = helper.currentLandmarkHindi,
                                        allowDirectCall = false,
                                        allowWhatsApp = false
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyEmergencyHelperCard(
    helper: NearbyEmergencyHelper,
    onDispatchSignal: () -> Unit,
    onDirectCall: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardPureWhite),
        border = BorderStroke(1.4.dp, HeritageGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nearby_helper_card_${helper.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalMemberAvatar(
                    initials = helper.helperNameHindi.firstOrNull()?.toString() ?: "ओ",
                    size = 54.dp,
                    isVerified = true,
                    avatarStyleId = helper.avatarStyleId
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = helper.helperNameHindi,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalMaroon
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Helper",
                            tint = PrivacyGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "${helper.designationHindi} • ब्लड ग्रुप: ${helper.bloodGroupLabel}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepSaffron
                    )
                    Text(
                        text = "📍 ${helper.currentLandmarkHindi} • ${helper.vehicleTypeHindi}",
                        fontSize = 11.5.sp,
                        color = TextDarkBrown,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Distance & ETA Pills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = EmergencyLightRedBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmergencyRed)
                ) {
                    Text(
                        text = "📏 ${helper.distanceLabelHindi}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmergencyRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = PrivacyGreenTint,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrivacyGreen)
                ) {
                    Text(
                        text = "⏱️ अनुमानित पहुँच (ETA): ${helper.etaMinutes} मिनट",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrivacyGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Action Buttons: "आपातकालीन कॉल व लाइव लोकेशन भेजें" + Quick Call
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDispatchSignal,
                    modifier = Modifier
                        .weight(1.65f)
                        .height(44.dp)
                        .testTag("dispatch_emergency_location_${helper.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmergencyRed,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShareLocation,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "आपातकालीन कॉल व लाइव लोकेशन भेजें",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onDirectCall,
                    modifier = Modifier
                        .weight(0.75f)
                        .height(44.dp)
                        .testTag("helper_direct_call_${helper.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.3.dp, RoyalMaroon),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "कॉल",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalMaroon
                    )
                }
            }
        }
    }
}

@Composable
private fun _CommunityRadarSweepBox(
    helpers: List<NearbyEmergencyHelper>,
    liveMembersCount: Int = 0,
    currentUserName: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF102027))
            .border(1.5.dp, HeritageGold, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            try {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = min(size.width, size.height) * 0.44f

                listOf(0.35f, 0.68f, 1.0f).forEach { frac ->
                    drawCircle(
                        color = Color(0xFF4DB6AC).copy(alpha = 0.32f),
                        radius = maxR * frac,
                        center = center,
                        style = Stroke(width = 1.8f)
                    )
                }

                drawLine(
                    color = Color(0xFF4DB6AC).copy(alpha = 0.22f),
                    start = Offset(center.x - maxR, center.y),
                    end = Offset(center.x + maxR, center.y),
                    strokeWidth = 1.2f
                )
                drawLine(
                    color = Color(0xFF4DB6AC).copy(alpha = 0.22f),
                    start = Offset(center.x, center.y - maxR),
                    end = Offset(center.x, center.y + maxR),
                    strokeWidth = 1.2f
                )

                val rad = Math.toRadians(sweepAngle.toDouble())
                val beamEnd = Offset(
                    x = center.x + (maxR * cos(rad)).toFloat(),
                    y = center.y + (maxR * sin(rad)).toFloat()
                )
                drawLine(
                    color = BrightGold,
                    start = center,
                    end = beamEnd,
                    strokeWidth = 3f
                )

                val angles = listOf(-38.0, 42.0, 138.0, 218.0, -110.0, 88.0)
                val distFractions = listOf(0.45f, 0.58f, 0.72f, 0.84f, 0.52f, 0.68f)
                val blipsToPlot = if (helpers.isNotEmpty()) helpers.size.coerceAtMost(4) else liveMembersCount.coerceAtMost(6)
                for (idx in 0 until blipsToPlot) {
                    val aRad = Math.toRadians(angles.getOrElse(idx) { 45.0 })
                    val r = maxR * distFractions.getOrElse(idx) { 0.6f }
                    val pos = Offset(
                        x = center.x + (r * cos(aRad)).toFloat(),
                        y = center.y + (r * sin(aRad)).toFloat()
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 8.5f,
                        center = pos
                    )
                    drawCircle(
                        color = NavRouteBrightBlue,
                        radius = 6f,
                        center = pos
                    )
                    val helper = helpers.getOrNull(idx)
                    if (helper != null) {
                        val lbl = textMeasurer.measure(
                            text = "${helper.distanceMeters}m",
                            style = TextStyle(
                                color = BrightGold,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        drawText(
                            textLayoutResult = lbl,
                            topLeft = Offset(pos.x + 10f, pos.y - 8f)
                        )
                    }
                }

                drawCircle(
                    color = Color.White,
                    radius = 11f,
                    center = center
                )
                drawCircle(
                    color = EmergencyRed,
                    radius = 8f,
                    center = center
                )
            } catch (t: Throwable) {
                android.util.Log.w("RadarSweepBox", "Radar sweep drawing exception caught: ${t.message}")
            }
        }

        Text(
            text = "🔴 आप (${currentUserName.take(14)})  •  🔵 लाइव समाज रडार ($liveMembersCount सदस्य)",
            color = SoftGoldCream,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
        )
    }
}
