package com.example

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ComponentCallbacks2
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.TempleHindu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.utils.LiveGpsLocationHelper
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.AppMaintenanceConfig
import com.example.model.AppOpenPopupBannerConfig
import com.example.model.CallType
import com.example.model.LocalizedUiStrings
import com.example.model.ReferralConfig
import com.example.model.SamajServiceModule
import com.example.notifications.SamajNotificationHelper
import com.example.ui.components.AdMobConfig
import com.example.ui.components.AdMobInterstitialManager
import com.example.ui.components.SafeAdManager
import com.example.ui.components.AccountReauthPromptDialog
import com.example.ui.components.AdminEmailPasswordLoginDialog
import com.example.ui.components.BannerAdView
import com.example.ui.components.BioDataGateLoadingScreen
import com.example.ui.components.BioDataGateLockedBackdrop
import com.example.ui.components.BioDataGateRetryScreen
import com.example.ui.components.SafeBannerAd
import com.example.ui.components.KeystoreFingerprintExtractor
import com.example.ui.components.MandatoryBioDataDialog
import com.example.ui.components.PlayFlexibleUpdateOverlayBanner
import com.example.ui.components.PlayInAppUpdateController
import com.example.ui.components.PrivacyPolicyAndTermsDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CreateContentBottomSheet
import com.example.ui.screens.DedicatedSamajStoriesScreen
import com.example.ui.screens.DirectorySearchScreen
import com.example.ui.screens.FullScreenStoryViewerDialog
import com.example.ui.screens.HomeHistoryScreen
import com.example.ui.screens.InAppCallScreen
import com.example.ui.screens.IncomingCallOverlayDialog
import com.example.ui.screens.IncomingEmergencyAlertDialog
import com.example.ui.screens.LiveEmergencyTrackingScreen
import com.example.ui.screens.LoginOtpScreen
import com.example.ui.screens.ProfileBioDataScreen
import com.example.ui.screens.ReferAndEarnScreenDialog
import com.example.ui.screens.SamajLiveStreamRoomDialog
import com.example.ui.screens.SamajServiceModuleHostScreen
import com.example.ui.screens.SecureChatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialCommentsBottomSheet
import com.example.ui.screens.UploadStoryModalDialog
import com.example.ui.screens.ChatHeaderLivePresenceBar
import com.example.ui.screens.ChatListLivePresenceStrip
import com.example.ui.screens.DirectoryLivePresenceSection
import com.example.ui.screens.VerifiedDigitalIdCardModalDialog
import com.example.ui.screens.VerticalReelsPlayerSection
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardPureWhite
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGoldCream
import com.example.ui.theme.TextDarkBrown
import com.example.ui.theme.TextMutedBrown
import com.example.ui.theme.WarmSandSurface
import com.example.viewmodel.MainTab
import com.example.viewmodel.SamajUiState
import com.example.viewmodel.SamajViewModel

import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var playInAppUpdateController: PlayInAppUpdateController? = null
    private var pendingCallAction by mutableStateOf<Pair<String, String>?>(null)
    private var pendingNotificationDeepLink by mutableStateOf<Pair<String, String>?>(null)

    private val playUpdateResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        runCatching {
            playInAppUpdateController?.onUpdateFlowResult(result.resultCode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15+ Edge-to-Edge: ComponentActivity.enableEdgeToEdge() aur SystemBarStyle ke saath clean inset handling
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-15+ par bottom NavigationBar ke piche system scrim hatane ke liye
            window.isNavigationBarContrastEnforced = false
        }

        // Initialize default FirebaseApp FIRST inside try-catch (with FirebaseOptions fallback)
        try {
            SamajApplication.ensureFirebaseInitialized(this)
        } catch (t: Throwable) {
            android.util.Log.w("MainActivity", "FirebaseApp init warning: ${t.message}")
        }

        runCatching {
            val analytics = FirebaseAnalytics.getInstance(this)
            analytics.setAnalyticsCollectionEnabled(true)
            if (savedInstanceState == null) {
                analytics.logEvent(FirebaseAnalytics.Event.APP_OPEN, Bundle())
            }
        }

        runCatching { handleCallActionIntent(intent) }
        runCatching { handleNotificationDeepLinkIntent(intent) }

        // Initialize Google Play In-App Update (Flexible flow) safely — never crashes on non-Play/offline
        val updateController = runCatching {
            PlayInAppUpdateController(this, playUpdateResultLauncher)
        }.getOrNull()
        playInAppUpdateController = updateController

        // Offload notification channels, Play update check, WebView cache prep, and AdMob init off the Main thread
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { SamajNotificationHelper.ensureNotificationChannels(applicationContext) }
            runCatching { updateController?.checkForFlexibleUpdate(isManualCheck = false) }
            runCatching { AdMobConfig.prepareWebViewCacheDirectories(applicationContext) }
            runCatching { AdMobConfig.initializeSdkSafely(applicationContext) }
            runCatching { SafeAdManager.initializeSdk(applicationContext) }
        }

        val safeSamajViewModel = try {
            androidx.lifecycle.ViewModelProvider(
                this,
                androidx.lifecycle.ViewModelProvider.NewInstanceFactory()
            )[SamajViewModel::class.java]
        } catch (t: Throwable) {
            android.util.Log.e("MainActivity", "SamajViewModel initialization failed", t)
            runCatching {
                com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(t)
            }
            null
        }

        setContent {
            val isFemalePrivacySecureActive by com.example.model.FlagSecureLiveBridge.isSecureActive.collectAsStateWithLifecycle()
            androidx.compose.runtime.LaunchedEffect(isFemalePrivacySecureActive) {
                if (isFemalePrivacySecureActive) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (safeSamajViewModel != null) {
                        OadRajputSamajAppRoot(
                            samajViewModel = safeSamajViewModel,
                            pendingCallAction = pendingCallAction,
                            onConsumePendingCallAction = { pendingCallAction = null },
                            pendingNotificationDeepLink = pendingNotificationDeepLink,
                            onConsumePendingNotificationDeepLink = { pendingNotificationDeepLink = null },
                            onCheckForPlayUpdate = { onResult ->
                                val ctrl = playInAppUpdateController
                                if (ctrl != null) {
                                    ctrl.checkForFlexibleUpdate(
                                        isManualCheck = true,
                                        onManualCheckResult = onResult
                                    )
                                } else {
                                    onResult("गूगल प्ले अपडेट सेवा उपलब्ध नहीं है।")
                                }
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WarmSandSurface)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "ऐप लोड चेतावनी",
                                    tint = AlertCrimson,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "ऐप को शुरू करने में समस्या आई। कृपया पुनः प्रयास करें।",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextDarkBrown,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { recreate() },
                                    modifier = Modifier.testTag("retry_app_init_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("पुनः प्रयास करें")
                                }
                            }
                        }
                    }
                    if (updateController != null) {
                        val playUpdateState by updateController.uiState.collectAsStateWithLifecycle()
                        PlayFlexibleUpdateOverlayBanner(
                            state = playUpdateState,
                            onLaterClick = { updateController.dismissInstallPromptForLater() },
                            onInstallAndRestartClick = { updateController.completeDownloadedUpdate() },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        runCatching { setIntent(intent) }
        runCatching { handleCallActionIntent(intent) }
        runCatching { handleNotificationDeepLinkIntent(intent) }
    }

    private fun handleCallActionIntent(intent: Intent?) {
        val action = intent?.getStringExtra(com.example.call.SamajCallForegroundService.EXTRA_CALL_ACTION).orEmpty()
        val callId = intent?.getStringExtra(com.example.call.SamajCallForegroundService.EXTRA_CALL_ID).orEmpty()
        if (action.isNotBlank() && callId.isNotBlank()) {
            pendingCallAction = action to callId
            intent?.removeExtra(com.example.call.SamajCallForegroundService.EXTRA_CALL_ACTION)
        }
    }

    private fun handleNotificationDeepLinkIntent(intent: Intent?) {
        val deepLinkType = intent?.getStringExtra(SamajNotificationHelper.EXTRA_DEEP_LINK_TYPE).orEmpty()
        val targetId = intent?.getStringExtra(SamajNotificationHelper.EXTRA_DEEP_LINK_TARGET_ID).orEmpty()
        if (deepLinkType.isNotBlank() && targetId.isNotBlank()) {
            pendingNotificationDeepLink = deepLinkType to targetId
            intent?.removeExtra(SamajNotificationHelper.EXTRA_DEEP_LINK_TYPE)
            intent?.removeExtra(SamajNotificationHelper.EXTRA_DEEP_LINK_TARGET_ID)
        }
    }

    override fun onResume() {
        super.onResume()
        runCatching {
            playInAppUpdateController?.onResumeCheck()
        }
    }

    override fun onStop() {
        super.onStop()
        // Release unused bitmap and media caches when MainActivity is stopped / in background
        runCatching { SamajApplication.releaseMemoryCaches(this, clearAds = true) }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
        ) {
            runCatching {
                SamajApplication.releaseMemoryCaches(
                    this,
                    clearAds = level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ||
                        level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching {
            playInAppUpdateController?.release()
        }
        runCatching { SamajApplication.releaseMemoryCaches(this, clearAds = true) }
        super.onDestroy()
    }
}

@Composable
fun OadRajputSamajAppRoot(
    samajViewModel: SamajViewModel = viewModel(),
    pendingCallAction: Pair<String, String>? = null,
    onConsumePendingCallAction: () -> Unit = {},
    pendingNotificationDeepLink: Pair<String, String>? = null,
    onConsumePendingNotificationDeepLink: () -> Unit = {},
    onCheckForPlayUpdate: ((String) -> Unit) -> Unit = {}
) {
    val uiState by samajViewModel.uiState.collectAsStateWithLifecycle()
    val isWeakOrOfflineNetwork by SamajApplication.isWeakOrOfflineNetwork.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Foreground app-usage timer, live Online/Offline presence & network quality re-check
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    SamajApplication.refreshNetworkQuality(context)
                    samajViewModel.onAppForegroundStarted()
                }
                Lifecycle.Event.ON_RESUME -> {
                    SamajApplication.refreshNetworkQuality(context)
                    samajViewModel.onAppForegroundResumed()
                }
                Lifecycle.Event.ON_PAUSE -> samajViewModel.onAppForegroundPaused()
                Lifecycle.Event.ON_STOP -> samajViewModel.onAppBackgroundStopped()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            samajViewModel.onAppForegroundPaused()
        }
    }

    var activeReelIdForCommentsTab by remember { mutableStateOf<String?>(null) }
    var activeReelsTabStoryViewerIndex by remember { mutableStateOf<Int?>(null) }
    var showReelsTabUploadStoryModal by rememberSaveable { mutableStateOf(false) }
    var showDedicatedStoriesInReelsTab by rememberSaveable { mutableStateOf(false) }
    var showCreateContentSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsPrivacyPolicyDialog by remember { mutableStateOf(false) }

    // Live Stream Room State (Real Host Session)
    var isLiveStreamRoomOpen by remember { mutableStateOf(false) }
    var liveStreamTitle by remember { mutableStateOf("") }
    var liveStreamTopic by remember { mutableStateOf("") }
    var liveStreamUseMaaJasmaBg by remember { mutableStateOf(false) }
    var liveViewerCount by remember { mutableIntStateOf(0) }

    // Ensure FirebaseApp is initialized before accessing Firebase.auth
    val isFirebaseReady = remember(context) {
        SamajApplication.ensureFirebaseInitialized(context)
    }

    // Observe Firebase Auth state (Google Sign-In or Phone OTP) cleanly
    var firebaseUser by remember {
        mutableStateOf<FirebaseUser?>(
            if (isFirebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
        )
    }

    DisposableEffect(isFirebaseReady) {
        val authInstance = if (SamajApplication.ensureFirebaseInitialized(context)) {
            runCatching { Firebase.auth }.getOrNull()
        } else {
            null
        }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            runCatching {
                val user = auth.currentUser
                firebaseUser = user
                if (user == null) {
                    samajViewModel.stopLiveFirestoreSync()
                }
            }
        }
        try {
            authInstance?.addAuthStateListener(listener)
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "AuthStateListener attach failed: ${e.message}")
        }
        onDispose {
            try {
                authInstance?.removeAuthStateListener(listener)
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            try {
                KeystoreFingerprintExtractor.logFingerprintsInternally(context.applicationContext)
            } catch (t: Throwable) {
                android.util.Log.w("MainActivity", "Keystore fingerprint check skipped: ${t.message}")
            }
        }
        try {
            samajViewModel.syncWithRepository(context)
        } catch (t: Throwable) {
            android.util.Log.w("MainActivity", "Repository sync startup warning: ${t.message}")
        }
    }

    val signedInUser = firebaseUser
    val isInitialAdminLoginInProgress =
        uiState.isAuthenticatingAdminEmail && uiState.firebaseAuthUid.isNullOrBlank()
    if (signedInUser == null || isInitialAdminLoginInProgress) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                LoginOtpScreen(
                    uiState = uiState,
                    onPhoneChange = samajViewModel::updateLoginPhone,
                    onOtpChange = samajViewModel::updateLoginOtp,
                    onRequestOtp = samajViewModel::requestOtp,
                    onVerifyOtp = samajViewModel::verifyOtpAndLogin,
                    onResetPhoneStep = samajViewModel::resetOtpStep,
                    onSkipToDemoApp = { },
                    onActivateSuperAdminMode = samajViewModel::activateSuperAdminLoginOnOtpScreen,
                    onAuthenticateSuperAdminRoot = samajViewModel::authenticateSuperAdminRoot,
                    onSendFirebaseOtp = { phone, activity ->
                        SamajApplication.ensureFirebaseInitialized(context)
                        samajViewModel.sendOtp(phoneNumber = phone, activity = activity, isResend = false)
                    },
                    onResendFirebaseOtp = { activity ->
                        SamajApplication.ensureFirebaseInitialized(context)
                        samajViewModel.resendOtp(activity = activity)
                    },
                    onVerifyFirebaseOtp = { code ->
                        SamajApplication.ensureFirebaseInitialized(context)
                        samajViewModel.verifyOtp(code = code)
                    },
                    onGoogleSignInSuccess = { uid, displayName, email ->
                        samajViewModel.onGoogleSignInAuthenticated(uid, displayName, email)
                        if (SamajApplication.ensureFirebaseInitialized(context)) {
                            firebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                        }
                    },
                    onGoogleSignInError = samajViewModel::onGoogleSignInError,
                    onOpenAdminEmailLoginDialog = { samajViewModel.setShowAdminEmailLoginDialog(true) }
                )
            }
        }
        if (uiState.showAdminEmailLoginDialog) {
            AdminEmailPasswordLoginDialog(
                uiState = uiState,
                samajViewModel = samajViewModel,
                onDismiss = { samajViewModel.setShowAdminEmailLoginDialog(false) },
                onSwitchToOtpLogin = { samajViewModel.setShowAdminEmailLoginDialog(false) }
            )
        }
        return
    }

    val startupLocationScope = rememberCoroutineScope()
    var hasRequestedRuntimePermissions by remember { mutableStateOf(false) }
    val startupPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val locationGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted && LiveGpsLocationHelper.isGpsEnabled(context)) {
            startupLocationScope.launch {
                LiveGpsLocationHelper.fetchLiveLocation(context).onSuccess { (lat, lng) ->
                    samajViewModel.updateLiveUserGpsLocation(
                        latitude = lat,
                        longitude = lng,
                        landmarkHindi = uiState.currentUser.formattedLocation.ifBlank { "लाइव GPS लोकेशन" }
                    )
                }
            }
        }
    }

    key(signedInUser.uid) {
        LaunchedEffect(signedInUser.uid) {
            try {
                samajViewModel.checkAndFetchUserProfileAfterAuthIfNeeded(
                    context = context,
                    uid = signedInUser.uid
                )
                samajViewModel.startLiveFirestoreSync(
                    context = context,
                    uid = signedInUser.uid,
                    displayName = signedInUser.displayName,
                    email = signedInUser.email ?: signedInUser.phoneNumber
                )
                samajViewModel.markCurrentUserOnlineIfForeground()
            } catch (t: Throwable) {
                android.util.Log.w("MainActivity", "Live Firestore sync warning: ${t.message}")
            }
            if (!hasRequestedRuntimePermissions) {
                hasRequestedRuntimePermissions = true
                val missingPermissions = buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (!hasLocation) {
                        add(Manifest.permission.ACCESS_FINE_LOCATION)
                        add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                }
                if (missingPermissions.isNotEmpty()) {
                    runCatching { startupPermissionsLauncher.launch(missingPermissions.toTypedArray()) }
                }
            }
        }
    }

    LaunchedEffect(signedInUser.uid, pendingCallAction) {
        val actionPair = pendingCallAction ?: return@LaunchedEffect
        val (action, callId) = actionPair
        runCatching {
            if (action == "ACCEPT") {
                samajViewModel.acceptIncomingCallById(callId)
            } else if (action == "DECLINE") {
                samajViewModel.declineIncomingCallById(callId)
            }
        }
        onConsumePendingCallAction()
    }

    LaunchedEffect(signedInUser.uid, pendingNotificationDeepLink) {
        val linkPair = pendingNotificationDeepLink ?: return@LaunchedEffect
        val (deepLinkType, targetId) = linkPair
        runCatching {
            if (deepLinkType.equals(SamajNotificationHelper.TYPE_REEL, ignoreCase = true) ||
                deepLinkType.equals(SamajNotificationHelper.TYPE_REEL_UPLOAD_QUEUE, ignoreCase = true)
            ) {
                showDedicatedStoriesInReelsTab = false
            }
            samajViewModel.handleNotificationDeepLink(deepLinkType, targetId)
        }
        onConsumePendingNotificationDeepLink()
    }

    val isBioDataGateBlocking = !uiState.isShowingAdminDashboard &&
        !uiState.isShowingLoginScreen &&
        signedInUser.uid != SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID &&
        (uiState.isFetchingUserProfileAfterAuth ||
            uiState.userProfileFetchFailed ||
            uiState.isMandatoryBioDataGateActive)

    // Hard 4.2-second fail-safe so weak/offline network NEVER leaves the user stuck on loading overlay
    LaunchedEffect(uiState.isFetchingUserProfileAfterAuth, uiState.userProfileFetchFailed) {
        if (uiState.isFetchingUserProfileAfterAuth || uiState.userProfileFetchFailed) {
            kotlinx.coroutines.delay(4_200L)
            samajViewModel.forceDismissProfileLoadingOnTimeout()
        }
    }

    val isAccountDeletedLocked = signedInUser.uid != SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID &&
        !uiState.isShowingLoginScreen &&
        (uiState.isCurrentUserDeletedAccount || uiState.accountStatus.equals("DELETED", ignoreCase = true))

    val isAccountSuspendedLocked = signedInUser.uid != SamajViewModel.AUTHORIZED_SUPER_ADMIN_UID &&
        !uiState.isShowingLoginScreen &&
        !isAccountDeletedLocked &&
        (uiState.isCurrentUserSuspended || uiState.accountStatus.equals("SUSPENDED", ignoreCase = true))

    LaunchedEffect(isBioDataGateBlocking, isAccountDeletedLocked, isAccountSuspendedLocked) {
        SafeAdManager.isBioDataGateBlocked = isBioDataGateBlocking || isAccountDeletedLocked || isAccountSuspendedLocked
    }

    val activeAnalyticsScreen: String? = when {
        uiState.isShowingAdminDashboard -> "AdminDashboard"
        isAccountDeletedLocked || isAccountSuspendedLocked -> null
        isBioDataGateBlocking || uiState.isShowingLoginScreen -> null
        else -> when (uiState.currentTab) {
            MainTab.HOME_HISTORY -> "Home"
            MainTab.REELS -> "Reels"
            MainTab.DIRECTORY -> "Directory"
            MainTab.SECURE_CHAT -> "Chat"
            MainTab.PROFILE_BIODATA -> "Profile"
        }
    }

    LaunchedEffect(activeAnalyticsScreen) {
        val screenName = activeAnalyticsScreen ?: return@LaunchedEffect
        runCatching {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
            FirebaseAnalytics.getInstance(context).logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
    }

    val activeCall = uiState.activeCallSession
    if (activeCall != null) {
        InAppCallScreen(
            callSession = activeCall,
            currentUserUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid,
            currentUserName = uiState.currentUser.fullName.ifBlank { "समाज सदस्य" },
            webRtcSignals = uiState.activeCallSignals,
            onSendWebRtcSignal = samajViewModel::sendWebRtcCallSignal,
            onPeerConnected = samajViewModel::onWebRtcPeerConnected,
            onAudioPermissionGranted = samajViewModel::refreshOngoingCallForegroundService,
            allMembers = uiState.allMembers,
            onAcceptCall = samajViewModel::acceptIncomingCall,
            onEndOrDeclineCall = samajViewModel::endActiveCall
        )
    } else if (uiState.isShowingAdminDashboard) {
        BackHandler { runCatching { samajViewModel.setShowAdminDashboard(false) } }
        AdminDashboardScreen(
            uiState = uiState,
            samajViewModel = samajViewModel,
            onExitToUserApp = { runCatching { samajViewModel.setShowAdminDashboard(false) } },
            onLogoutAdmin = { runCatching { samajViewModel.logoutSuperAdmin() } }
        )
    } else if (isAccountDeletedLocked) {
        DeletedAccountLockedScreen(
            memberName = uiState.currentUser.fullName,
            onSignOut = samajViewModel::signOutUser
        )
    } else if (isAccountSuspendedLocked) {
        SuspendedAccountAppealScreen(
            memberName = uiState.currentUser.fullName,
            suspensionReason = uiState.currentUserSuspensionReason,
            suspendedAt = uiState.currentUserSuspendedAt,
            existingAppealMessage = uiState.currentUserAppealMessage,
            appealStatus = uiState.currentUserAppealStatus,
            appealSentAt = uiState.currentUserAppealSentAt,
            isSubmittingAppeal = uiState.isSubmittingAppeal,
            appealStatusNotice = uiState.appealStatusNotice,
            onSubmitAppeal = samajViewModel::submitCurrentUserSuspensionAppeal,
            onSignOut = samajViewModel::signOutUser
        )
    } else if ((uiState.maintenanceConfig.isMaintenanceModeEnabled || uiState.remoteUiConfig.maintenanceEnabled) && !uiState.isAdminLoggedIn) {
        val effectiveMaintenanceConfig = if (uiState.remoteUiConfig.maintenanceEnabled && uiState.remoteUiConfig.maintenanceMessage.isNotBlank()) {
            uiState.maintenanceConfig.copy(
                isMaintenanceModeEnabled = true,
                maintenanceNoticeHindi = uiState.remoteUiConfig.maintenanceMessage
            )
        } else {
            uiState.maintenanceConfig.copy(isMaintenanceModeEnabled = true)
        }
        RoyalMaintenanceModeScreen(
            config = effectiveMaintenanceConfig,
            onAdminLoginClick = {
                samajViewModel.setShowAdminEmailLoginDialog(true)
            }
        )
        if (uiState.showAdminEmailLoginDialog) {
            AdminEmailPasswordLoginDialog(
                uiState = uiState,
                samajViewModel = samajViewModel,
                onDismiss = { samajViewModel.setShowAdminEmailLoginDialog(false) },
                onSwitchToOtpLogin = {
                    samajViewModel.setShowAdminEmailLoginDialog(false)
                }
            )
        }
    } else if (uiState.activeEmergencyTrackingSession != null && uiState.isShowingLiveTrackingFullScreen) {
        val activeSession = uiState.activeEmergencyTrackingSession
        if (activeSession != null) {
            BackHandler { samajViewModel.setShowLiveTrackingFullScreen(false) }
            LiveEmergencyTrackingScreen(
                session = activeSession,
                onAdvanceRouteStep = samajViewModel::advanceLiveEmergencyRouteStep,
                onTogglePauseSimulation = samajViewModel::togglePauseLiveTrackingSimulation,
                onResetSimulation = samajViewModel::resetLiveTrackingSimulationToStart,
                onUpdateGpsPermission = samajViewModel::updateLiveTrackingGpsPermissionStatus,
                onMinimizeToRadar = { samajViewModel.setShowLiveTrackingFullScreen(false) },
                onEndTrackingSession = samajViewModel::endEmergencyTrackingSession
            )
        }
    } else if (uiState.activeDynamicModule != null) {
        val mod = uiState.activeDynamicModule
        if (mod != null) {
            com.example.ui.screens.DynamicModuleScreen(
                module = mod,
                isSubmitting = uiState.isSubmittingDynamicForm,
                statusMessage = uiState.dynamicFormStatusMessage,
                onBack = { samajViewModel.openDynamicModule(null) },
                onSubmitForm = { values -> samajViewModel.submitDynamicModuleForm(mod.id, values) },
                onClearStatus = samajViewModel::clearDynamicFormStatus
            )
        }
    } else if (uiState.showSettingsScreen) {
        SettingsScreen(
            uiState = uiState,
            onBack = { samajViewModel.setShowSettingsScreen(false) },
            onSelectLanguage = { lang -> samajViewModel.setAppLanguage(context, lang) },
            onReconnectWebSocket = samajViewModel::reconnectRealtimeWebSocket,
            onForceRefresh = { samajViewModel.forceRefreshAllData(context) },
            onOpenProfileGenderSetup = samajViewModel::openProfileToSelectGender,
            onOpenDigitalIdCard = {
                samajViewModel.setShowSettingsScreen(false)
                samajViewModel.setShowDigitalIdModalInProfile(true)
            },
            onOpenAdminPortal = {
                samajViewModel.setShowSettingsScreen(false)
                samajViewModel.setShowAdminDashboard(true)
            },
            onOpenPrivacyPolicy = { showSettingsPrivacyPolicyDialog = true },
            onDeleteAccountAndData = {
                samajViewModel.setShowSettingsScreen(false)
                samajViewModel.deleteCurrentUserAccountAndData()
            },
            onSignOut = {
                samajViewModel.setShowSettingsScreen(false)
                samajViewModel.signOutUser()
            },
            onOpenBlueTickSubscription = {
                samajViewModel.setShowBlueTickSubscriptionDialog(true)
            },
            onCheckForPlayUpdate = onCheckForPlayUpdate
        )
        if (showSettingsPrivacyPolicyDialog) {
            PrivacyPolicyAndTermsDialog(
                onDismiss = { showSettingsPrivacyPolicyDialog = false }
            )
        }
    } else if (isBioDataGateBlocking) {
        when {
            uiState.isFetchingUserProfileAfterAuth -> {
                BioDataGateLoadingScreen()
            }
            uiState.userProfileFetchFailed -> {
                BioDataGateRetryScreen(
                    errorMessageHindi = uiState.userProfileFetchErrorHindi,
                    onRetry = samajViewModel::retryUserProfileFetchAfterAuth
                )
            }
            uiState.isMandatoryBioDataGateActive -> {
                BioDataGateLockedBackdrop()
                MandatoryBioDataDialog(
                    currentUser = uiState.currentUser,
                    isPhoneVerifiedByAuth = uiState.isCurrentAuthPhoneVerified,
                    isLoading = uiState.isSavingBioData,
                    errorMessage = uiState.bioDataValidationError,
                    onSaveBioData = samajViewModel::saveMandatoryBioData
                )
            }
        }
        return
    } else {
        val isImmersiveReelsView = (uiState.currentTab == MainTab.REELS && !showDedicatedStoriesInReelsTab) ||
            (uiState.currentTab == MainTab.HOME_HISTORY && uiState.homeFeedMode == 1 && uiState.activeServiceModule == null) ||
            uiState.focusedReelId != null
        val isDedicatedStoriesView = showDedicatedStoriesInReelsTab ||
            (uiState.currentTab == MainTab.HOME_HISTORY && uiState.homeFeedMode == 3 && uiState.activeServiceModule == null) ||
            activeReelsTabStoryViewerIndex != null ||
            showReelsTabUploadStoryModal
        val isEmergencyOrSensitiveScreen =
            uiState.activeServiceModule == SamajServiceModule.BLOOD_SOS ||
                uiState.activeServiceModule == SamajServiceModule.EMERGENCY_RADAR ||
                uiState.activeEmergencyTrackingSession != null ||
                uiState.incomingEmergencyAlert != null ||
                uiState.isShowingLiveTrackingFullScreen ||
                uiState.activeCallSession != null ||
                uiState.incomingCallSession != null ||
                uiState.currentTab == MainTab.SECURE_CHAT ||
                isLiveStreamRoomOpen ||
                showCreateContentSheet ||
                uiState.showBlueTickSubscriptionDialog ||
                uiState.showReferralSheet ||
                uiState.showPostLoginBioDataModal ||
                isBioDataGateBlocking ||
                uiState.selectedMemberBioModal != null
        val shouldShowBottomBannerAd = !isImmersiveReelsView && !isDedicatedStoriesView && !isEmergencyOrSensitiveScreen && !isBioDataGateBlocking
        LaunchedEffect(
            shouldShowBottomBannerAd,
            uiState.currentTab,
            uiState.adControlConfig.masterAdsEnabled,
            uiState.adControlConfig.bannerEnabled
        ) {
            if (shouldShowBottomBannerAd && uiState.adControlConfig.masterAdsEnabled && uiState.adControlConfig.bannerEnabled) {
                samajViewModel.recordAdImpressionAnalytics(
                    adType = "banner",
                    source = uiState.currentTab.name
                )
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!isImmersiveReelsView) {
                    _RoyalTopAppBar(
                        currentTab = uiState.currentTab,
                        localizedStrings = uiState.localizedStrings,
                        isAdminLoggedIn = uiState.isAdminLoggedIn,
                        isWeakOrOfflineNetwork = isWeakOrOfflineNetwork,
                        onRefreshData = { samajViewModel.forceRefreshAllData(context) },
                        onOpenAdminDashboard = { samajViewModel.setShowAdminDashboard(true) },
                        onOpenCreateContent = { showCreateContentSheet = true },
                        onOpenSettings = { samajViewModel.setShowSettingsScreen(true) },
                        onOpenReferral = { samajViewModel.toggleReferralSheet(true) }
                    )
                }
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (shouldShowBottomBannerAd) {
                        SafeBannerAd(
                            modifier = Modifier.fillMaxWidth(),
                            adUnitId = null
                        )
                    }
                    _RoyalBottomNavigationBar(
                        currentTab = uiState.currentTab,
                        localizedStrings = uiState.localizedStrings,
                        remoteUiConfig = uiState.remoteUiConfig,
                        onSelectTab = { tab ->
                            val hostActivity = KeystoreFingerprintExtractor.findActivity(context)
                            if (uiState.currentTab == MainTab.REELS && tab != MainTab.REELS) {
                                SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "reels_tab_exit") {
                                    if (SafeAdManager.getSecondsSinceLastInterstitial() <= 2L) {
                                        samajViewModel.recordAdImpressionAnalytics(
                                            adType = "interstitial",
                                            source = "reels_tab_exit"
                                        )
                                    }
                                    if (tab != uiState.currentTab) {
                                        SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                    }
                                    if (tab == MainTab.HOME_HISTORY && uiState.activeServiceModule != null) {
                                        samajViewModel.openServiceModule(null)
                                    }
                                    samajViewModel.selectTab(tab)
                                }
                            } else {
                                if (tab != uiState.currentTab) {
                                    SafeAdManager.recordUserClick()
                                    SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                }
                                if (tab == MainTab.HOME_HISTORY && uiState.activeServiceModule != null) {
                                    samajViewModel.openServiceModule(null)
                                }
                                samajViewModel.selectTab(tab)
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                // Sirf Home Timeline Feed (homeFeedMode == 0) par compact FAB dikhao; Profile screen mein bio action aur top bar mein pehle se button maujood hai taaki Posts/Reels tabs par overlap na ho
                val showCompactFab = uiState.currentTab == MainTab.HOME_HISTORY &&
                    uiState.homeFeedMode == 0 &&
                    uiState.activeServiceModule == null

                if (showCompactFab) {
                    ExtendedFloatingActionButton(
                        onClick = { showCreateContentSheet = true },
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("create_content_fab")
                            .border(1.4.dp, HeritageGold, RoundedCornerShape(22.dp)),
                        containerColor = SaffronPrimary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(22.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Content",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "नया पोस्ट / रील डालें",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = if (isImmersiveReelsView) {
                    val reelsBottomInset = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                    Modifier
                        .fillMaxSize()
                        .padding(reelsBottomInset)
                        .consumeWindowInsets(reelsBottomInset)
                } else {
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                }
            ) {
                when (uiState.currentTab) {
                    MainTab.HOME_HISTORY -> {
                        if (uiState.activeServiceModule != null) {
                            SamajServiceModuleHostScreen(
                                uiState = uiState,
                                samajViewModel = samajViewModel,
                                onBackToHome = { samajViewModel.openServiceModule(null) },
                                onNavigateToSecretChat = {
                                    samajViewModel.openServiceModule(null)
                                    samajViewModel.selectTab(MainTab.SECURE_CHAT)
                                }
                            )
                        } else {
                            HomeHistoryScreen(
                                uiState = uiState,
                                suryavanshLineageList = samajViewModel.suryavanshLineageList,
                                maaJasmaChapters = samajViewModel.maaJasmaChapters,
                                yugaHistoryList = samajViewModel.yugaHistoryList,
                                royalKingsList = samajViewModel.royalKingsList,
                                onSelectHomeFeedMode = samajViewModel::selectHomeFeedMode,
                                onToggleFollowAuthor = samajViewModel::toggleFollowAuthor,
                                onTogglePostLike = samajViewModel::togglePostLike,
                                onAddPostComment = samajViewModel::addPostComment,
                                onToggleReelLike = samajViewModel::toggleReelLike,
                                onAddReelComment = samajViewModel::addReelComment,
                                onStoryViewed = samajViewModel::markStoryViewed,
                                onPublishOwnStory = samajViewModel::publishOwnStory,
                                onSelectHistorySection = samajViewModel::selectHistorySection,
                                onLineageSearchQueryChange = samajViewModel::updateLineageSearchQuery,
                                onSelectLineageEra = samajViewModel::selectLineageEraFilter,
                                onToggleLineageEraExpanded = samajViewModel::toggleLineageEraExpanded,
                                onAdjustFontScale = samajViewModel::adjustReaderFontScale,
                                onOpenChapter = samajViewModel::openChapterDialog,
                                onOpenReferralSheet = { samajViewModel.toggleReferralSheet(true) },
                                onNavigateToDirectory = { samajViewModel.selectTab(MainTab.DIRECTORY) },
                                onNavigateToProfileDashboard = { samajViewModel.selectTab(MainTab.PROFILE_BIODATA) },
                                onOpenCreateContentSheet = { showCreateContentSheet = true },
                                onOpenServiceModule = { module ->
                                    val isEmergencyModule =
                                        module == SamajServiceModule.BLOOD_SOS ||
                                            module == SamajServiceModule.EMERGENCY_RADAR ||
                                            uiState.activeEmergencyTrackingSession != null ||
                                            uiState.incomingEmergencyAlert != null
                                    if (isEmergencyModule || isBioDataGateBlocking) {
                                        samajViewModel.openServiceModule(module)
                                    } else {
                                        val hostActivity = KeystoreFingerprintExtractor.findActivity(context)
                                        SafeAdManager.tryShowInterstitialOnTransition(hostActivity, "service_module_open") {
                                            if (SafeAdManager.getSecondsSinceLastInterstitial() <= 2L) {
                                                samajViewModel.recordAdImpressionAnalytics(
                                                    adType = "interstitial",
                                                    source = "service_module_open"
                                                )
                                            }
                                            samajViewModel.openServiceModule(module)
                                        }
                                    }
                                },
                                onReportContent = samajViewModel::reportUgcContent,
                                onBlockUser = samajViewModel::blockUserAndHideContent,
                                onDispatchEmergencyToHelper = { helper ->
                                    samajViewModel.dispatchEmergencySignalToHelper(
                                        helper = helper,
                                        customDistressNoteHindi = uiState.selectedDistressReasonHindi
                                    )
                                },
                                onOpenLiveTrackingScreen = {
                                    samajViewModel.setShowLiveTrackingFullScreen(true)
                                },
                                liveViewerCount = liveViewerCount,
                                onOpenLiveStreamRoom = {
                                    isLiveStreamRoomOpen = true
                                },
                                onEditPost = { postId, title, subtitle, caption, newMediaUri ->
                                    samajViewModel.editFeedPost(postId, title, subtitle, caption, newMediaUri = newMediaUri)
                                },
                                onDeletePost = samajViewModel::deleteFeedPost,
                                onEditReel = { reel, title, caption, audioTrack, newMediaUri ->
                                    samajViewModel.editReel(reel.id, title, caption, audioTrack, newMediaUri = newMediaUri)
                                },
                                onDeleteReel = { reel ->
                                    samajViewModel.deleteReel(reel.id)
                                },
                                onRefreshData = { samajViewModel.forceRefreshAllData(context) },
                                onSelectLanguage = { lang -> samajViewModel.setAppLanguage(context, lang) },
                                onReconnectWebSocket = samajViewModel::reconnectRealtimeWebSocket,
                                onStartRadarVoiceCall = { member ->
                                    samajViewModel.startDirectCall(member, CallType.AUDIO)
                                },
                                onStartRadarVideoCall = { member ->
                                    samajViewModel.startDirectCall(member, CallType.VIDEO)
                                },
                                onConsumeFocusedPost = { samajViewModel.focusPostById(null) },
                                onConsumeFocusedReel = { samajViewModel.focusReelById(null) },
                                onLoadMorePosts = samajViewModel::loadMorePosts,
                                onOpenRemoteTarget = { rawTarget ->
                                    val target = rawTarget.trim()
                                    if (com.example.model.RemoteUiRouteValidator.isExternalHttpUrl(target)) {
                                        runCatching {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target))
                                            context.startActivity(intent)
                                        }
                                    } else {
                                        when (target.uppercase()) {
                                            "HOME" -> {
                                                samajViewModel.openServiceModule(null)
                                                samajViewModel.selectTab(MainTab.HOME_HISTORY)
                                                samajViewModel.selectHomeFeedMode(4)
                                            }
                                            "POSTS" -> {
                                                samajViewModel.openServiceModule(null)
                                                samajViewModel.selectTab(MainTab.HOME_HISTORY)
                                                samajViewModel.selectHomeFeedMode(0)
                                            }
                                            "REELS" -> {
                                                if (uiState.remoteUiConfig.reelsEnabled) {
                                                    samajViewModel.selectTab(MainTab.REELS)
                                                }
                                            }
                                            "STORIES" -> {
                                                if (uiState.remoteUiConfig.storiesEnabled) {
                                                    samajViewModel.selectTab(MainTab.HOME_HISTORY)
                                                    samajViewModel.selectHomeFeedMode(3)
                                                }
                                            }
                                            "DIRECTORY" -> samajViewModel.selectTab(MainTab.DIRECTORY)
                                            "CHAT" -> {
                                                if (uiState.remoteUiConfig.chatEnabled) {
                                                    samajViewModel.selectTab(MainTab.SECURE_CHAT)
                                                }
                                            }
                                            "PROFILE" -> samajViewModel.selectTab(MainTab.PROFILE_BIODATA)
                                            "MATRIMONY" -> samajViewModel.openServiceModule(SamajServiceModule.MATRIMONY)
                                            "JOBS" -> samajViewModel.openServiceModule(SamajServiceModule.JOBS_BUSINESS)
                                            "BLOOD_SOS" -> samajViewModel.openServiceModule(SamajServiceModule.BLOOD_SOS)
                                            "EMERGENCY_RADAR" -> samajViewModel.openServiceModule(SamajServiceModule.EMERGENCY_RADAR)
                                            "EVENTS" -> samajViewModel.openServiceModule(SamajServiceModule.EVENTS_CONDOLENCE)
                                            "MENTORSHIP" -> samajViewModel.openServiceModule(SamajServiceModule.EDUCATION_MENTORSHIP)
                                            "DIGITAL_ID" -> samajViewModel.openServiceModule(SamajServiceModule.DIGITAL_ID_CARD)
                                            "DONATIONS" -> samajViewModel.openServiceModule(SamajServiceModule.DONATION_RECEIPTS)
                                            "DHARMASHALA" -> samajViewModel.openServiceModule(SamajServiceModule.DHARMASHALA_BOOKING)
                                            "LEGAL_AID" -> samajViewModel.openServiceModule(SamajServiceModule.LEGAL_ADMIN_AID)
                                            "POLLS" -> samajViewModel.openServiceModule(SamajServiceModule.COMMUNITY_POLLS)
                                        }
                                    }
                                },
                                onOpenDynamicModule = { module ->
                                    samajViewModel.openDynamicModule(module)
                                }
                            )
                        }
                    }

                    MainTab.REELS -> {
                        if (showDedicatedStoriesInReelsTab) {
                            DedicatedSamajStoriesScreen(
                                stories = uiState.stories,
                                followedAuthorIds = uiState.followedAuthorIds,
                                followersCount = uiState.followersCount,
                                followingCount = uiState.followingCount,
                                onOpenStoryIndex = { idx -> activeReelsTabStoryViewerIndex = idx },
                                onOpenUploadStoryModal = { showReelsTabUploadStoryModal = true },
                                onToggleFollow = samajViewModel::toggleFollowAuthor,
                                onNavigateToProfileDashboard = { samajViewModel.selectTab(MainTab.PROFILE_BIODATA) },
                                onBackToReelsPlayer = {
                                    showDedicatedStoriesInReelsTab = false
                                    SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                },
                                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                                blueTickMemberIds = uiState.activeBlueTickMemberUids,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // 100% Full-Screen Vertical Short Video Player (no top horizontal stories carousel crowding it)
                            VerticalReelsPlayerSection(
                                reels = uiState.reels,
                                followedAuthorIds = uiState.followedAuthorIds,
                                onToggleFollow = samajViewModel::toggleFollowAuthor,
                                onToggleReelLike = samajViewModel::toggleReelLike,
                                onOpenReelComments = { reel -> activeReelIdForCommentsTab = reel.id },
                                onShareReel = { samajViewModel.toggleReferralSheet(true) },
                                modifier = Modifier.fillMaxSize(),
                                onReportReel = { reel, reason ->
                                    samajViewModel.reportUgcContent("REEL", reel.id, reel.authorName, reason)
                                },
                                onBlockReelAuthor = { reel ->
                                    samajViewModel.blockUserAndHideContent(reel.authorId, reel.authorName)
                                },
                                onOpenStoriesOption = {
                                    showDedicatedStoriesInReelsTab = true
                                },
                                currentUserUid = uiState.firebaseAuthUid ?: uiState.currentUser.uid,
                                isAdmin = uiState.isCurrentUserVerifiedSuperAdmin,
                                onEditReel = { reel, title, caption, audioTrack, newMediaUri ->
                                    samajViewModel.editReel(reel.id, title, caption, audioTrack, newMediaUri = newMediaUri)
                                },
                                onDeleteReel = { reel ->
                                    samajViewModel.deleteReel(reel.id)
                                },
                                focusedReelId = uiState.focusedReelId,
                                onConsumeFocusedReel = { samajViewModel.focusReelById(null) },
                                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                                blueTickMemberIds = uiState.activeBlueTickMemberUids,
                                onLoadMoreReels = samajViewModel::loadMoreReels
                            )
                        }
                        if (activeReelsTabStoryViewerIndex != null) {
                            FullScreenStoryViewerDialog(
                                stories = uiState.stories,
                                initialIndex = activeReelsTabStoryViewerIndex ?: 0,
                                followedAuthorIds = uiState.followedAuthorIds,
                                onToggleFollow = samajViewModel::toggleFollowAuthor,
                                onStoryViewed = samajViewModel::markStoryViewed,
                                onOpenUploadStoryModal = {
                                    activeReelsTabStoryViewerIndex = null
                                    showReelsTabUploadStoryModal = true
                                },
                                onDismiss = {
                                    activeReelsTabStoryViewerIndex = null
                                    SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                },
                                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                                blueTickMemberIds = uiState.activeBlueTickMemberUids,
                                onReportStory = { story, reason ->
                                    samajViewModel.reportUgcContent("STORY", story.id, story.authorName, reason)
                                },
                                onBlockStoryAuthor = { story ->
                                    samajViewModel.blockUserAndHideContent(story.authorId, story.authorName)
                                }
                            )
                        }
                        if (showReelsTabUploadStoryModal) {
                            UploadStoryModalDialog(
                                onPublishStory = { title, subtitle, useMaaJasma, mediaUri, creativeOverlay ->
                                    samajViewModel.publishOwnStory(title, subtitle, useMaaJasma, mediaUri, creativeOverlay)
                                    showReelsTabUploadStoryModal = false
                                    activeReelsTabStoryViewerIndex = 0
                                },
                                onDismiss = {
                                    showReelsTabUploadStoryModal = false
                                    SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                }
                            )
                        }
                        val reelForComments = uiState.reels.find { it.id == activeReelIdForCommentsTab }
                        if (reelForComments != null) {
                            SocialCommentsBottomSheet(
                                contentTitle = reelForComments.reelTitleHindi,
                                comments = reelForComments.comments,
                                onSendComment = { text -> samajViewModel.addReelComment(reelForComments.id, text) },
                                onDismiss = {
                                    activeReelIdForCommentsTab = null
                                    SamajApplication.releaseMemoryCaches(context, clearAds = false)
                                },
                                onReportComment = { comment, reason ->
                                    samajViewModel.reportUgcContent("COMMENT", comment.id, comment.authorName, reason)
                                },
                                onBlockCommentAuthor = { comment ->
                                    samajViewModel.blockUserAndHideContent("", comment.authorName)
                                },
                                verifiedSuperAdminUid = uiState.verifiedSuperAdminUid,
                                blueTickMemberIds = uiState.activeBlueTickMemberUids
                            )
                        }
                    }

                    MainTab.DIRECTORY -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            DirectoryLivePresenceSection(
                                members = uiState.filteredMembers,
                                onMemberClick = samajViewModel::showMemberBioModal
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                DirectorySearchScreen(
                                    uiState = uiState,
                                    availableStates = samajViewModel.getAvailableStates(),
                                    availableDistricts = samajViewModel.getAvailableDistricts(uiState.filterState),
                                    availableTehsilsOrCities = samajViewModel.getAvailableTehsilsOrCities(
                                        uiState.filterState,
                                        uiState.filterDistrict,
                                        uiState.filterAreaType
                                    ),
                                    availableVillages = samajViewModel.getAvailableVillages(
                                        uiState.filterState,
                                        uiState.filterDistrict,
                                        uiState.filterTehsilOrCity
                                    ),
                                    onSearchQueryChange = samajViewModel::setDirectorySearchQuery,
                                    onSelectAreaType = samajViewModel::setDirectoryAreaFilter,
                                    onSelectState = samajViewModel::setDirectoryStateFilter,
                                    onSelectDistrict = samajViewModel::setDirectoryDistrictFilter,
                                    onSelectTehsilOrCity = samajViewModel::setDirectoryTehsilFilter,
                                    onSelectVillage = samajViewModel::setDirectoryVillageFilter,
                                    onClearAllFilters = samajViewModel::clearDirectoryFilters,
                                    onStartSecretChat = samajViewModel::startOrOpenDirectChatWith,
                                    onStartVoiceCall = { member -> samajViewModel.startDirectCall(member, CallType.AUDIO) },
                                    onStartVideoCall = { member -> samajViewModel.startDirectCall(member, CallType.VIDEO) },
                                    onInspectMemberBio = samajViewModel::showMemberBioModal,
                                    onReportMember = { member, reason ->
                                        samajViewModel.reportUgcContent("MEMBER_PROFILE", member.uid, member.fullName, reason)
                                    },
                                    onBlockMember = { member ->
                                        samajViewModel.blockUserAndHideContent(member.uid, member.fullName)
                                    },
                                    onRefreshData = { samajViewModel.forceRefreshAllData(context) },
                                    onOpenProfileToSetGender = samajViewModel::openProfileToSelectGender,
                                    onLoadMoreMembers = samajViewModel::loadMoreDirectoryMembers
                                )
                            }
                        }
                    }

                    MainTab.SECURE_CHAT -> {
                        val activeRoomNow = uiState.activeChatRoom
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (activeRoomNow != null) {
                                ChatHeaderLivePresenceBar(room = activeRoomNow)
                            } else if (uiState.selectedChatSubTab == 0) {
                                ChatListLivePresenceStrip(
                                    rooms = uiState.chatRooms,
                                    onOpenRoom = { chatId -> samajViewModel.openChatRoom(chatId) }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SecureChatScreen(
                                    uiState = uiState,
                                    onSelectSubTab = samajViewModel::selectChatSubTab,
                                    onOpenChatRoom = samajViewModel::openChatRoom,
                                    onSendMessage = samajViewModel::sendChatMessage,
                                    onSendMediaMessage = samajViewModel::sendChatMediaMessage,
                                    onStartDirectCall = samajViewModel::startDirectCallFromChatRoom,
                                    onStartOrJoinGroupCall = samajViewModel::startOrJoinGroupCall,
                                    onCreateRegionalGroup = samajViewModel::createRegionalCommunityGroup,
                                    onDeleteRegionalGroup = samajViewModel::deleteRegionalCommunityGroup,
                                    onReportChat = samajViewModel::reportUgcContent,
                                    onBlockChatUser = samajViewModel::blockUserAndHideContent
                                )
                            }
                        }
                    }

                    MainTab.PROFILE_BIODATA -> {
                        ProfileBioDataScreen(
                            uiState = uiState,
                            onSetEditingMode = samajViewModel::setEditingProfile,
                            onUpdateProfilePhoto = samajViewModel::updateProfilePhoto,
                            onToggleProfileFollow = { samajViewModel.toggleFollowAuthor("self_profile_follow") },
                            onSaveProfile = samajViewModel::saveUpdatedProfile,
                            onOpenReferralSheet = { samajViewModel.toggleReferralSheet(true) },
                            onPreviewOtpLoginScreen = { samajViewModel.toggleLoginScreen(true) },
                            onSelectProfileTab = samajViewModel::selectProfileTab,
                            onOpenCreateContentSheet = { showCreateContentSheet = true },
                            onTogglePostLike = samajViewModel::togglePostLike,
                            onAddPostComment = samajViewModel::addPostComment,
                            onToggleReelLike = samajViewModel::toggleReelLike,
                            onAddReelComment = samajViewModel::addReelComment,
                            onEditPost = { postId, title, subtitle, caption, newMediaUri ->
                                samajViewModel.editFeedPost(postId, title, subtitle, caption, newMediaUri = newMediaUri)
                            },
                            onDeletePost = samajViewModel::deleteFeedPost,
                            onEditReel = { reelId, title, caption, audioTrack, newMediaUri ->
                                samajViewModel.editReel(reelId, title, caption, audioTrack, newMediaUri = newMediaUri)
                            },
                            onDeleteReel = samajViewModel::deleteReel,
                            onSharePost = { samajViewModel.toggleReferralSheet(true) },
                            onToggleDigitalIdOrientation = samajViewModel::toggleDigitalIdOrientation,
                            onSetShowDigitalIdModal = samajViewModel::setShowDigitalIdModalInProfile,
                            onUpdateBloodDonorStatus = samajViewModel::updateCurrentUserBloodDonorProfile,
                            onSubmitGenderChangeRequest = samajViewModel::submitGenderChangeRequest,
                            onOpenBlueTickSubscription = {
                                samajViewModel.setShowBlueTickSubscriptionDialog(true)
                            },
                            onTogglePublishAsProfessionalPage = samajViewModel::setPublishAsProfessionalPage,
                            onDeleteAccountAndData = samajViewModel::deleteCurrentUserAccountAndData
                        )
                    }
                }
                if (isImmersiveReelsView) {
                    AnimatedVisibility(
                        visible = isWeakOrOfflineNetwork,
                        enter = expandVertically(),
                        exit = shrinkVertically(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                    ) {
                        _SlowNetworkCacheBannerPill()
                    }
                }
                // Screen badalne ya upload sheet band karne par bhi background queue status dikhayein
                if (uiState.backgroundReelQueue.isNotEmpty()) {
                    _BackgroundReelUploadQueueBanner(
                        queueItems = uiState.backgroundReelQueue,
                        onRetry = samajViewModel::retryQueuedReelUpload,
                        onDiscard = samajViewModel::discardQueuedReelUpload,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(top = if (isImmersiveReelsView && isWeakOrOfflineNetwork) 44.dp else 8.dp, start = 12.dp, end = 12.dp)
                    )
                }
            }
        }
    }

    // GLOBAL INCOMING VOICE / LIVE VIDEO CALL OVERLAY POPUP
    val incomingCall = uiState.incomingCallSession
    if (incomingCall != null && uiState.activeCallSession == null) {
        IncomingCallOverlayDialog(
            callSession = incomingCall,
            onAccept = samajViewModel::acceptIncomingCall,
            onDecline = samajViewModel::declineIncomingCall
        )
    }

    // GLOBAL INCOMING EMERGENCY ALERT POPUP (Displayed on User B's screen whenever User A dispatches an SOS signal)
    val incomingAlert = uiState.incomingEmergencyAlert
    if (incomingAlert != null) {
        IncomingEmergencyAlertDialog(
            alert = incomingAlert,
            onAcceptAndNavigate = samajViewModel::acceptEmergencyAlertAndStartNavigation,
            onDeclineAlert = samajViewModel::declineEmergencyAlert
        )
    }

    // BLOCKING FORCE UPDATE DIALOG (SYSTEM 2)
    val isClientOutdated = uiState.simulatedClientVersionCode < uiState.versionControlConfig.minimumSupportedVersionCode
    if (isClientOutdated && !uiState.isShowingAdminDashboard && !uiState.isShowingLoginScreen) {
        BlockingForceUpdateDialog(
            currentVersionCode = uiState.simulatedClientVersionCode,
            minRequiredVersionCode = uiState.versionControlConfig.minimumSupportedVersionCode,
            latestVersionName = uiState.versionControlConfig.latestPlayStoreVersionName,
            releaseNotesHindi = uiState.versionControlConfig.releaseNotesHindi,
            playStoreUrl = uiState.versionControlConfig.playStoreUrl,
            onSimulateUpdateToLatest = {
                val targetCode = maxOf(
                    BuildConfig.VERSION_CODE,
                    uiState.versionControlConfig.minimumSupportedVersionCode
                )
                samajViewModel.setSimulatedClientVersionCode(targetCode)
            }
        )
    }

    // APP-OPEN ANNOUNCEMENT POPUP BANNER DIALOG (Admin Controlled)
    val showAppOpenPopup = uiState.popupBannerEnabled &&
        !uiState.hasDismissedPopupBannerInSession &&
        !uiState.isShowingAdminDashboard &&
        !uiState.isShowingLoginScreen &&
        !isBioDataGateBlocking &&
        !uiState.maintenanceConfig.isMaintenanceModeEnabled &&
        !uiState.remoteUiConfig.maintenanceEnabled &&
        !isClientOutdated &&
        uiState.incomingEmergencyAlert == null &&
        !(uiState.activeEmergencyTrackingSession != null && uiState.isShowingLiveTrackingFullScreen)

    if (showAppOpenPopup) {
        AppOpenAnnouncementPopupDialog(
            config = uiState.popupBannerConfig,
            onDismiss = samajViewModel::dismissPopupBannerForSession,
            onActionClick = { targetUrl ->
                samajViewModel.dismissPopupBannerForSession()
                if (targetUrl.isNotBlank()) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                }
            }
        )
    }

    // SUPER ADMIN GMAIL / PASSWORD AUTHENTICATION MODAL
    if (uiState.showAdminEmailLoginDialog) {
        AdminEmailPasswordLoginDialog(
            uiState = uiState,
            samajViewModel = samajViewModel,
            onDismiss = { samajViewModel.setShowAdminEmailLoginDialog(false) },
            onSwitchToOtpLogin = {
                samajViewModel.setShowAdminEmailLoginDialog(false)
                samajViewModel.toggleLoginScreen(true)
                samajViewModel.activateSuperAdminLoginOnOtpScreen()
            }
        )
    }

    // ACCOUNT DELETION RE-AUTHENTICATION MODAL (FirebaseAuthRecentLoginRequiredException)
    if (uiState.accountDeletion.showReauthDialog) {
        AccountReauthPromptDialog(
            state = uiState.accountDeletion,
            defaultEmail = uiState.firebaseAuthPhoneOrEmail
                ?.takeIf { it.contains("@") }
                ?: "",
            onReauthWithGoogleIdToken = samajViewModel::reauthenticateWithGoogleIdTokenAndDeleteAccount,
            onSendPhoneOtp = samajViewModel::sendReauthOtpForAccountDeletion,
            onVerifyPhoneOtp = samajViewModel::verifyReauthOtpAndDeleteAccount,
            onReauthWithEmailPassword = samajViewModel::reauthenticateWithEmailPasswordAndDeleteAccount,
            onError = samajViewModel::setAccountReauthError,
            onDismiss = samajViewModel::dismissAccountReauthDialog
        )
    }

    // GLOBAL DIGITAL SAMAJ ID CARD MODAL (When opened from Samaj Services Hub or Profile)
    if (uiState.showDigitalIdModalInProfile && uiState.currentTab != MainTab.PROFILE_BIODATA) {
        val currentUserBloodGroup = uiState.currentUserBloodGroup.label
        VerifiedDigitalIdCardModalDialog(
            member = uiState.currentUser,
            bloodGroupLabel = currentUserBloodGroup,
            meta = uiState.digitalIdCardMeta,
            isHorizontal = uiState.isDigitalIdHorizontal,
            onToggleOrientation = samajViewModel::toggleDigitalIdOrientation,
            onDismiss = { samajViewModel.setShowDigitalIdModalInProfile(false) }
        )
    }

    // CONTENT CREATION BOTTOM SHEET (POST, REEL, STORY & GO LIVE)
    if (showCreateContentSheet) {
        CreateContentBottomSheet(
            currentUser = uiState.currentUser,
            myProfessionalPage = uiState.myProfessionalPage,
            publishAsProfessionalPage = uiState.publishAsProfessionalPage,
            onTogglePublishAsProfessionalPage = samajViewModel::setPublishAsProfessionalPage,
            isUploadingReel = uiState.isUploadingReel,
            reelUploadProgress = uiState.reelUploadProgress,
            reelUploadError = uiState.reelUploadError,
            reelUploadStatusLabel = uiState.reelUploadStatusLabel,
            publishedReelIds = uiState.reels
                .filter { r ->
                    val isVideo = r.mediaType.equals("VIDEO", ignoreCase = true) || r.videoUrl.isNotBlank()
                    when {
                        isVideo -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(
                            r.videoUrl.ifBlank { r.mediaUrl }
                        )
                        r.mediaUrl.isNotBlank() -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(r.mediaUrl)
                        else -> r.useMaaJasmaPhoto
                    }
                }
                .map { it.id }
                .toSet(),
            publishedDraftKeys = uiState.reels
                .filter { r ->
                    val isVideo = r.mediaType.equals("VIDEO", ignoreCase = true) || r.videoUrl.isNotBlank()
                    when {
                        isVideo -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(
                            r.videoUrl.ifBlank { r.mediaUrl }
                        )
                        r.mediaUrl.isNotBlank() -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(r.mediaUrl)
                        else -> r.useMaaJasmaPhoto
                    }
                }
                .mapNotNull { r ->
                    com.example.data.ReelUploadQueueManager.draftFingerprint(
                        r.authorId,
                        r.reelTitleHindi,
                        r.captionHindi
                    ).takeIf { it.isNotBlank() }
                }
                .toSet(),
            publishedTitleTimestampKeys = uiState.reels
                .filter { r ->
                    val isVideo = r.mediaType.equals("VIDEO", ignoreCase = true) || r.videoUrl.isNotBlank()
                    when {
                        isVideo -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(
                            r.videoUrl.ifBlank { r.mediaUrl }
                        )
                        r.mediaUrl.isNotBlank() -> com.example.data.ReelUploadQueueManager.isValidPlayableReelUrl(r.mediaUrl)
                        else -> r.useMaaJasmaPhoto
                    }
                }
                .flatMap { r ->
                    com.example.data.ReelUploadQueueManager.titleTimestampFingerprintCandidates(
                        r.authorId,
                        r.reelTitleHindi,
                        r.createdAtMillis
                    )
                }
                .toSet(),
            pendingRetryCount = uiState.pendingRetryCount,
            onClearReelUploadError = samajViewModel::clearReelUploadError,
            onPublishFeedPost = samajViewModel::addNewFeedPost,
            onPublishReel = { title, caption, audio, visualTheme, useMaaJasma, mediaUri, creativeOverlay ->
                samajViewModel.addNewReel(
                    reelTitle = title,
                    caption = caption,
                    audioTrack = audio,
                    visualThemeId = visualTheme,
                    useMaaJasmaPhoto = useMaaJasma,
                    mediaUri = mediaUri,
                    creativeOverlay = creativeOverlay,
                    onUploadSuccess = { reelId ->
                        samajViewModel.resetReelUploadUiState("रील सफलतापूर्वक अपलोड हो गई!")
                        showCreateContentSheet = false
                        showDedicatedStoriesInReelsTab = false
                        samajViewModel.keepLiveAppOnReelsTab(reelId)
                        // रील अपलोड पूर्ण होने का साफ़ Toast संदेश दिखाएँ
                        android.widget.Toast.makeText(
                            context,
                            "रील सफलतापूर्वक अपलोड हो गई!",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        SamajApplication.releaseMemoryCaches(context, clearAds = false)
                        val hostActivity = KeystoreFingerprintExtractor.findActivity(context)
                        SafeAdManager.showInterstitialAfterReelUpload(hostActivity) {
                            if (SafeAdManager.getSecondsSinceLastInterstitial() <= 2L) {
                                samajViewModel.recordAdImpressionAnalytics(
                                    adType = "interstitial",
                                    source = "reel_upload"
                                )
                            }
                            runCatching {
                                showDedicatedStoriesInReelsTab = false
                                samajViewModel.keepLiveAppOnReelsTab(reelId)
                            }
                        }
                    },
                    onUploadFailure = { errMsg ->
                        android.widget.Toast.makeText(
                            context,
                            "⚠️ रील अपलोड विफल: $errMsg",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    },
                    onQueuedInBackground = {
                        // Upload WorkManager ForegroundService mein chal raha hai; screen exit par cancel nahi hoga
                        showCreateContentSheet = false
                        showDedicatedStoriesInReelsTab = false
                        samajViewModel.keepLiveAppOnReelsTab(null)
                        android.widget.Toast.makeText(
                            context,
                            "📤 रील बैकग्राउंड में अपलोड हो रही है — नोटिफिकेशन में 0-100% प्रगति देखें",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            },
            onPublishStory = samajViewModel::publishOwnStory,
            onStartLiveStream = { title, topic, useMaaJasma ->
                liveStreamTitle = title
                liveStreamTopic = topic
                liveStreamUseMaaJasmaBg = useMaaJasma
                liveViewerCount = 1
                isLiveStreamRoomOpen = true
            },
            onDismiss = {
                // Sheet band karne par bhi background reel upload cancel mat karein
                showCreateContentSheet = false
                SamajApplication.releaseMemoryCaches(context, clearAds = false)
            }
        )
    }

    // FULL-SCREEN LIVE STREAMING ROOM DIALOG
    if (isLiveStreamRoomOpen) {
        SamajLiveStreamRoomDialog(
            hostMember = uiState.currentUser,
            streamTitle = liveStreamTitle,
            streamTopic = liveStreamTopic,
            useMaaJasmaBackground = liveStreamUseMaaJasmaBg,
            initialViewerCount = liveViewerCount,
            onViewerCountChanged = { updatedCount ->
                liveViewerCount = updatedCount
            },
            onEndLive = {
                isLiveStreamRoomOpen = false
                liveViewerCount = 0
                SamajApplication.releaseMemoryCaches(context, clearAds = false)
            }
        )
    }

    // REFERRAL / REFER & EARN FULL-SCREEN DASHBOARD (Direct Play Store Install Referrer + 2-Stage Rewards)
    LaunchedEffect(uiState.firebaseAuthUid) {
        if (!uiState.firebaseAuthUid.isNullOrBlank()) {
            samajViewModel.recordDailyReferralActiveOpen()
        }
    }

    if (uiState.showReferralSheet) {
        ReferAndEarnScreenDialog(
            userName = uiState.currentUser.fullName.ifBlank { "समाज सदस्य" },
            referralCode = uiState.effectiveMyReferralCode,
            referredByCode = uiState.referredByCode,
            referralWalletBalance = uiState.referralWalletBalance,
            referralTotalEarnedInr = uiState.referralTotalEarnedInr,
            referralTotalWithdrawnInr = uiState.referralTotalWithdrawnInr,
            myActiveDaysCount = uiState.myActiveDates.distinct().size,
            settings = uiState.referralSettings,
            referredMembers = uiState.referredMembers,
            payoutRequests = uiState.referralPayoutRequests,
            isSubmittingPayout = uiState.isSubmittingReferralPayout,
            isApplyingReferralCode = uiState.isApplyingReferralCode,
            statusMessage = uiState.referralStatusMessage,
            errorMessage = uiState.referralErrorMessage,
            todayActiveSeconds = uiState.todayActiveSeconds,
            todayPaidSeconds = uiState.todayPaidSeconds,
            myTenDayActiveMinutes = uiState.myTenDayActiveMinutes,
            myTotalActiveMinutes = uiState.myTotalActiveMinutes,
            timeUsageWalletBalance = uiState.timeUsageWalletBalance,
            timeUsageTotalEarnedInr = uiState.timeUsageTotalEarnedInr,
            todayTimeEarningEstimateInr = uiState.todayTimeEarningEstimateInr,
            isForegroundTimerRunning = uiState.isForegroundTimerRunning,
            onShareWhatsAppOrSystem = { _, code ->
                val shareText = ReferralConfig.buildPlayStoreShareMessageHindi(
                    referralCode = code,
                    settings = uiState.referralSettings
                )

                val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage("com.whatsapp")
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                runCatching {
                    context.startActivity(whatsappIntent)
                }.onFailure {
                    runCatching {
                        context.startActivity(Intent.createChooser(fallbackIntent, "समाज बंधुओं को आमंत्रित करें"))
                    }
                }
            },
            onOpenPlayStore = { code ->
                val marketUri = Uri.parse(ReferralConfig.buildMarketReferralUriString(code))
                val webFallbackUri = Uri.parse(ReferralConfig.buildPlayStoreReferralUrl(code))
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, marketUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                } catch (_: ActivityNotFoundException) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, webFallbackUri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                    }
                } catch (_: Throwable) {
                }
            },
            onApplyManualReferralCode = { code ->
                samajViewModel.applyReferralCodeIfEligible(code, isManualEntry = true)
            },
            onSubmitReferralPayout = { upiId, holderName, amountInr ->
                samajViewModel.submitReferralPayoutRequest(upiId, holderName, amountInr)
            },
            onRefresh = { samajViewModel.refreshReferralDashboardData() },
            onDismiss = { samajViewModel.toggleReferralSheet(false) }
        )
    }

    // BLUE TICK SUBSCRIPTION DIALOG (1 Month / 6 Months / 1 Year Plans & Play Billing)
    if (uiState.showBlueTickSubscriptionDialog) {
        val hostActivity = KeystoreFingerprintExtractor.findActivity(context)
        com.example.ui.components.BlueTickSubscriptionDialog(
            currentUser = uiState.currentUser,
            plans = uiState.blueTickPlans,
            billingSnapshot = uiState.billingSnapshot,
            isProcessingPurchase = uiState.isProcessingBlueTickPurchase,
            statusMessage = uiState.blueTickStatusMessage,
            onDismissStatus = samajViewModel::dismissBlueTickStatusMessage,
            onPurchasePlan = { plan ->
                samajViewModel.purchaseBlueTickPlan(hostActivity, plan)
            },
            onRefreshStore = samajViewModel::refreshBlueTickStoreCatalog,
            onDismiss = { samajViewModel.setShowBlueTickSubscriptionDialog(false) }
        )
    }
}

@Composable
private fun _RoyalTopAppBar(
    currentTab: MainTab,
    localizedStrings: LocalizedUiStrings,
    isAdminLoggedIn: Boolean,
    isWeakOrOfflineNetwork: Boolean,
    onRefreshData: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenCreateContent: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReferral: () -> Unit
) {
    val activeTabLabel = when (currentTab) {
        MainTab.HOME_HISTORY -> localizedStrings.tabHome
        MainTab.REELS -> localizedStrings.homeModeReels
        MainTab.DIRECTORY -> localizedStrings.tabDirectory
        MainTab.SECURE_CHAT -> localizedStrings.tabChat
        MainTab.PROFILE_BIODATA -> localizedStrings.tabProfile
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(DeepMaroon, RoyalMaroon, DeepSaffron)
                    )
                )
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
        ) {
            // Top bar title + compact action buttons (overflow/border cut bachane ke liye)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "॥ ${localizedStrings.appSubtitle} ॥",
                        color = BrightGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = localizedStrings.appTitle,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isAdminLoggedIn) {
                        Surface(
                            onClick = onOpenAdminDashboard,
                            shape = RoundedCornerShape(9.dp),
                            color = DeepMaroon,
                            border = BorderStroke(1.dp, BrightGold),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("top_open_admin_console_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "एडमिन पैनल",
                                    tint = BrightGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "एडमिन",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrightGold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Live Data Refresh Button
                    Surface(
                        onClick = onRefreshData,
                        shape = RoundedCornerShape(9.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("top_refresh_data_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = localizedStrings.refreshNow,
                                tint = BrightGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // Compact "+" icon in the top header bar
                    Surface(
                        onClick = onOpenCreateContent,
                        shape = RoundedCornerShape(9.dp),
                        color = SaffronPrimary,
                        border = BorderStroke(1.2.dp, BrightGold),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("top_create_content_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "नया पोस्ट / रील डालें",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Settings & Multi-Language Drawer/Screen Button
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(9.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("topbar_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = localizedStrings.settingsTitle,
                                tint = BrightGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenReferral,
                        shape = RoundedCornerShape(9.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("top_share_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = localizedStrings.shareAppLabel,
                                tint = BrightGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
            // Golden Accent Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(HeritageGold, BrightGold, HeritageGold)
                        )
                    )
            )
        }

        AnimatedVisibility(
            visible = isWeakOrOfflineNetwork,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Surface(
                color = WarmSandSurface,
                border = BorderStroke(0.8.dp, HeritageGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slow_network_cache_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = DeepSaffron,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "धीमा इंटरनेट — कैश डेटा दिख रहा है",
                        color = RoyalMaroon,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun _SlowNetworkCacheBannerPill() {
    Surface(
        color = DeepMaroon.copy(alpha = 0.85f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
        modifier = Modifier.testTag("slow_network_cache_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = BrightGold,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "धीमा इंटरनेट — कैश डेटा दिख रहा है",
                color = BrightGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun _BackgroundReelUploadQueueBanner(
    queueItems: List<com.example.data.PendingReelUploadItem>,
    onRetry: (String) -> Unit,
    onDiscard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeItem = queueItems.firstOrNull {
        it.status == com.example.data.ReelUploadStatus.UPLOADING ||
            it.status == com.example.data.ReelUploadStatus.PENDING
    } ?: queueItems.firstOrNull() ?: return
    val isFailed = activeItem.status == com.example.data.ReelUploadStatus.FAILED
    val pct = activeItem.progressPercent.coerceIn(0, 100)
    Surface(
        color = if (isFailed) Color(0xFFFFEBEE) else DeepMaroon.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, if (isFailed) Color(0xFFC62828) else BrightGold),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("global_background_reel_queue_banner")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isFailed) {
                        "⚠️ अपलोड रुका: ${activeItem.title.ifBlank { "समाज रील" }}"
                    } else {
                        "📤 बैकग्राउंड अपलोड: ${activeItem.title.ifBlank { "समाज रील" }}"
                    },
                    color = if (isFailed) Color(0xFFB71C1C) else BrightGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!isFailed) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$pct%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            if (!isFailed) {
                LinearProgressIndicator(
                    progress = { (pct / 100f).coerceIn(0.02f, 1f) },
                    color = BrightGold,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(
                    text = activeItem.statusLabel.ifBlank { "ऐप या स्क्रीन बदलने पर भी अपलोड जारी रहेगा" },
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = activeItem.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "नेटवर्क त्रुटि — पुनः प्रयास करें।",
                    color = Color(0xFFC62828),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onRetry(activeItem.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("global_queue_retry_button")
                    ) {
                        Text("Retry करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onDiscard(activeItem.id) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("global_queue_discard_button")
                    ) {
                        Text("हटाएँ", color = Color(0xFFB71C1C), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun _RoyalBottomNavigationBar(
    currentTab: MainTab,
    localizedStrings: LocalizedUiStrings,
    remoteUiConfig: com.example.model.RemoteUiConfig = com.example.model.RemoteUiConfig(),
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = CardPureWhite,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
        modifier = Modifier.border(
            width = 1.2.dp,
            color = HeritageGold,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
        )
    ) {
        val items = buildList {
            add(
                Triple(
                    MainTab.HOME_HISTORY,
                    Icons.Default.TempleHindu to Icons.Outlined.TempleHindu,
                    remoteUiConfig.labelFor("tab_home", localizedStrings.tabHome)
                )
            )
            if (remoteUiConfig.reelsEnabled) {
                add(
                    Triple(
                        MainTab.REELS,
                        Icons.Default.PlayCircleFilled to Icons.Outlined.PlayCircleOutline,
                        remoteUiConfig.labelFor("tab_reels", localizedStrings.homeModeReels)
                    )
                )
            }
            add(
                Triple(
                    MainTab.DIRECTORY,
                    Icons.Default.Groups to Icons.Outlined.Groups,
                    remoteUiConfig.labelFor("tab_directory", localizedStrings.tabDirectory)
                )
            )
            if (remoteUiConfig.chatEnabled) {
                add(
                    Triple(
                        MainTab.SECURE_CHAT,
                        Icons.AutoMirrored.Filled.Chat to Icons.AutoMirrored.Outlined.Chat,
                        remoteUiConfig.labelFor("tab_chat", localizedStrings.tabChat)
                    )
                )
            }
            add(
                Triple(
                    MainTab.PROFILE_BIODATA,
                    Icons.Default.Badge to Icons.Outlined.Badge,
                    remoteUiConfig.labelFor("tab_profile", localizedStrings.tabProfile)
                )
            )
        }

        items.forEach { (tab, icons, label) ->
            val selected = currentTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = RoyalMaroon,
                    indicatorColor = SaffronPrimary,
                    unselectedIconColor = RoyalMaroon.copy(alpha = 0.7f),
                    unselectedTextColor = RoyalMaroon.copy(alpha = 0.75f)
                )
            )
        }
    }
}

@Composable
private fun _InviteSamajDialog(
    uiState: SamajUiState,
    playStoreUrl: String,
    onDismiss: () -> Unit,
    onShareViaSystem: () -> Unit,
    onOpenPlayStore: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardPureWhite,
            border = BorderStroke(2.dp, HeritageGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "समाज बंधुओं को आमंत्रित करें (Refer App)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "अपने गाँव, शहर और रिश्तेदारों को व्हाट्सएप या सोशल मीडिया पर सीधा गूगल प्ले स्टोर डाउनलोड लिंक भेजें ताकि संपूर्ण ओड राजपूत समाज एक मंच पर जुड़ सके।",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextDarkBrown),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = SoftGoldCream,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "आपका समाज रेफरल कोड",
                            fontSize = 11.5.sp,
                            color = RoyalMaroon
                        )
                        Text(
                            text = uiState.currentUser.referralCode,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepSaffron
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = playStoreUrl,
                            fontSize = 10.5.sp,
                            color = TextDarkBrown,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                // Direct Play Store Action Button
                OutlinedButton(
                    onClick = onOpenPlayStore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("open_play_store_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, RoyalMaroon),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SoftGoldCream.copy(alpha = 0.6f),
                        contentColor = RoyalMaroon
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = "Open on Play Store",
                        tint = DeepSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "गूगल प्ले स्टोर पर खोलें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = RoyalMaroon
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("बंद करें")
                    }
                    Button(
                        onClick = onShareViaSystem,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("share_referral_link_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("व्हाट्सएप / शेयर करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ============================================================================
// SYSTEM 1: ROYAL APP MAINTENANCE MODE SCREEN (KILL-SWITCH ACTIVE)
// ============================================================================
@Composable
fun RoyalMaintenanceModeScreen(
    config: AppMaintenanceConfig,
    onAdminLoginClick: () -> Unit
) {
    val context = LocalContext.current

    Surface(
        color = DeepMaroon,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepMaroon,
                            RoyalMaroon,
                            Color(0xFF2A0006)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Royal Sacred Crest
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(2.dp, BrightGold),
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Maintenance Icon",
                            tint = BrightGold,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "॥ जय सती शिरोमणि माता जसमा ओडन ॥",
                    color = BrightGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "समाज ऐप मेंटेनेंस कार्य प्रगति पर है",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Maintenance & Core System Upgrade",
                    color = SoftGoldCream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Information & Notice Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPureWhite),
                    border = BorderStroke(1.5.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = config.maintenanceNoticeHindi,
                            color = TextDarkBrown,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 21.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            color = WarmSandSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = null,
                                    tint = DeepSaffron,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "अपेक्षित पुनः प्रारंभ: ${config.scheduledResumeTime}",
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = {
                                try {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${config.emergencyContactPhone}"))
                                    context.startActivity(dialIntent)
                                } catch (_: Exception) {}
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DeepMaroon)
                        ) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "आपातकालीन हेल्पलाइन: ${config.emergencyContactPhone}",
                                color = DeepMaroon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Secure Chief Administrator Login Button at Bottom
            OutlinedButton(
                onClick = onAdminLoginClick,
                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .testTag("maintenance_admin_login_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin Login",
                    tint = BrightGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🛡️ मुख्य प्रशासक लॉगिन (Super Admin Login)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================================
// SYSTEM 2: BLOCKING FORCE UPDATE MODAL DIALOG
// ============================================================================
@Composable
fun BlockingForceUpdateDialog(
    currentVersionCode: Int,
    minRequiredVersionCode: Int,
    latestVersionName: String,
    releaseNotesHindi: String,
    playStoreUrl: String,
    onSimulateUpdateToLatest: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = { /* Blocking, cannot dismiss until updated */ }) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, BrightGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("blocking_force_update_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = DeepMaroon,
                    border = BorderStroke(1.5.dp, BrightGold),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = "Force Update",
                            tint = BrightGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "॥ जय सती शिरोमणि माता जसमा ओडन ॥",
                    color = DeepSaffron,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "📲 नया ऐप संस्करण अनिवार्य है!",
                    color = RoyalMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "App Update Required to Continue",
                    color = TextMutedBrown,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = WarmSandSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("आपका वर्तमान संस्करण:", fontSize = 11.sp, color = TextMutedBrown)
                            Text("v$currentVersionCode (पुराना)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AlertCrimson)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("अनिवार्य नवीनतम संस्करण:", fontSize = 11.sp, color = TextMutedBrown)
                            Text("v$minRequiredVersionCode ($latestVersionName)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldVerified)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "नया क्या है? (Release Highlights):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = Color(0xFFF1F8E9),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = releaseNotesHindi,
                        color = TextDarkBrown,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl))
                            context.startActivity(intent)
                        } catch (e: ActivityNotFoundException) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl))
                            context.startActivity(webIntent)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("force_update_play_store_button")
                ) {
                    Icon(imageVector = Icons.Default.PlayCircleFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🚀 Google Play Store से अभी अपडेट करें",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onSimulateUpdateToLatest,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulate_force_update_success_button")
                ) {
                    Text(
                        text = "⚙️ [डेमो मोड] ऐप अपडेट सिमुलेट करें (Code: 102)",
                        fontSize = 10.sp,
                        color = TextDarkBrown
                    )
                }
            }
        }
    }
}

// ============================================================================
// APP-OPEN ANNOUNCEMENT POPUP BANNER DIALOG (SUPER ADMIN CONTROLLED)
// ============================================================================
@Composable
fun AppOpenAnnouncementPopupDialog(
    config: AppOpenPopupBannerConfig,
    onDismiss: () -> Unit,
    onActionClick: (String) -> Unit
) {
    val context = LocalContext.current
    val targetLink = config.effectiveDestinationUrl
    val mediaUrl = config.effectiveMediaUrl
    val isVideo = config.isVideoBanner && mediaUrl.isNotBlank()

    DisposableEffect(Unit) {
        onDispose {
            SamajApplication.releaseMemoryCaches(context, clearAds = false)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(2.dp, BrightGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_open_popup_announcement_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Media Container (Auto-fits natural aspect ratio without cropping)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        .background(if (isVideo) Color.Black else WarmSandSurface)
                        .let { base ->
                            if (!isVideo) {
                                base.clickable {
                                    if (targetLink.isNotBlank()) {
                                        onActionClick(targetLink)
                                    }
                                }
                            } else {
                                base
                            }
                        }
                        .testTag("popup_banner_clickable_image")
                ) {
                    if (isVideo) {
                        var videoAspectRatio by remember(mediaUrl) { mutableStateOf(16f / 9f) }
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            val safeRatio = videoAspectRatio.coerceIn(0.45f, 2.5f)
                            val targetHeight = (maxWidth / safeRatio).coerceIn(160.dp, 420.dp)
                            com.example.ui.components.InAppVideoPlayerBox(
                                videoUrl = mediaUrl,
                                autoPlay = true,
                                loop = true,
                                showControls = true,
                                resizeModeFit = true,
                                onVideoAspectRatioChanged = { ratio ->
                                    if (ratio.isFinite() && ratio > 0.2f && ratio < 5f) {
                                        videoAspectRatio = ratio
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(targetHeight)
                            )
                        }
                    } else {
                        val popupBannerRequest = remember(mediaUrl) {
                            val popupBannerModel: Any = if (mediaUrl.isNotBlank()) {
                                com.example.ui.components.toCoilImageModel(mediaUrl)
                            } else {
                                R.drawable.img_maa_jasma_shrine
                            }
                            ImageRequest.Builder(context.applicationContext)
                                .data(popupBannerModel)
                                .size(1440, 1440)
                                .precision(coil.size.Precision.INEXACT)
                                .scale(coil.size.Scale.FIT)
                                .allowRgb565(false)
                                .bitmapConfig(android.graphics.Bitmap.Config.ARGB_8888)
                                .crossfade(true)
                                .placeholder(R.drawable.img_maa_jasma_shrine)
                                .error(R.drawable.img_maa_jasma_shrine)
                                .build()
                        }
                        AsyncImage(
                            model = popupBannerRequest,
                            contentDescription = config.titleHindi,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .heightIn(max = 420.dp)
                        )
                    }

                    // Top Left Community Notice Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DeepMaroon.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, BrightGold),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "🚩 सामुदायिक सूचना (Community Notice)",
                            color = BrightGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Top Right Circular Close Icon Button [✕] (48.dp touch target)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("dismiss_popup_banner_icon_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.Black.copy(alpha = 0.68f), CircleShape)
                                .border(1.2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Popup",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Announcement Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "॥ जय सती शिरोमणि माता जसमा ओडन ॥",
                        color = DeepSaffron,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = config.titleHindi,
                        color = RoyalMaroon,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = WarmSandSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = config.descriptionHindi,
                            color = TextDarkBrown,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HeritageGold),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dismiss_popup_banner_button")
                        ) {
                            Text(
                                text = "ठीक है / बंद करें",
                                fontSize = 11.5.sp,
                                color = TextDarkBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (config.actionButtonTextHindi.isNotBlank()) {
                            Button(
                                onClick = { onActionClick(targetLink) },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("action_popup_banner_button")
                            ) {
                                Text(
                                    text = config.actionButtonTextHindi,
                                    fontSize = 11.5.sp,
                                    color = Color.White,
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
    }
}

private fun formatModerationTimestampHindi(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    return runCatching {
        java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale("hi", "IN"))
            .format(java.util.Date(epochMillis))
    }.getOrDefault("")
}

@Composable
private fun SuspendedAccountAppealScreen(
    memberName: String,
    suspensionReason: String,
    suspendedAt: Long,
    existingAppealMessage: String,
    appealStatus: String,
    appealSentAt: Long,
    isSubmittingAppeal: Boolean,
    appealStatusNotice: String?,
    onSubmitAppeal: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var appealDraft by rememberSaveable { mutableStateOf("") }
    val isPending = appealStatus.equals("PENDING", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMaroon, RoyalMaroon, Color(0xFF4A0A0A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .displayCutoutPadding()
            .imePadding()
            .padding(20.dp)
            .testTag("suspended_account_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.8.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(AlertCrimson.copy(alpha = 0.12f))
                        .border(2.dp, AlertCrimson, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Account Suspended",
                        tint = AlertCrimson,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "आपका खाता सस्पेंड कर दिया गया है\n(Account Suspended)",
                    color = RoyalMaroon,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                if (memberName.isNotBlank()) {
                    Text(
                        text = "सदस्य: $memberName",
                        color = TextMutedBrown,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                // Exact Suspension Reason Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AlertCrimson.copy(alpha = 0.08f),
                    border = BorderStroke(1.2.dp, AlertCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suspension_reason_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "सस्पेंड करने का कारण (Reason):",
                                color = AlertCrimson,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = suspensionReason.ifBlank { "समाज के नियमों के उल्लंघन या संदिग्ध जानकारी के कारण आपका खाता अस्थायी रूप से सस्पेंड किया गया है।" },
                            color = TextDarkBrown,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 19.sp
                        )
                        val suspendedDateText = formatModerationTimestampHindi(suspendedAt)
                        if (suspendedDateText.isNotBlank()) {
                            Text(
                                text = "तिथि: $suspendedDateText",
                                color = TextMutedBrown,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Pending Appeal Status & Previous Message
                if (isPending || existingAppealMessage.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldVerified.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("appeal_pending_status_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (isPending) "अपील समीक्षाधीन (PENDING)" else "पिछला संदेश",
                                    color = EmeraldVerified,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (existingAppealMessage.isNotBlank()) {
                                Text(
                                    text = existingAppealMessage,
                                    color = TextDarkBrown,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                )
                            }
                            val sentAtText = formatModerationTimestampHindi(appealSentAt)
                            if (sentAtText.isNotBlank()) {
                                Text(
                                    text = "भेजा गया: $sentAtText",
                                    color = TextMutedBrown,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }

                // Appeal Input Box
                OutlinedTextField(
                    value = appealDraft,
                    onValueChange = { if (it.length <= 1200) appealDraft = it },
                    label = {
                        Text(
                            text = "खाता पुनः चालू करने के लिए सुपर एडमिन को संदेश लिखें (Send Reopen Request)",
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = "अपना स्पष्टीकरण या अनुरोध यहाँ लिखें...",
                            fontSize = 12.5.sp,
                            color = TextMutedBrown
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    enabled = !isSubmittingAppeal,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = HeritageGold,
                        focusedLabelColor = RoyalMaroon,
                        cursorColor = RoyalMaroon,
                        focusedContainerColor = WarmSandSurface,
                        unfocusedContainerColor = WarmSandSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suspension_appeal_input")
                )

                if (!appealStatusNotice.isNullOrBlank()) {
                    val isErrorNotice = appealStatusNotice.startsWith("⚠️") || appealStatusNotice.startsWith("कृपया")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isErrorNotice) AlertCrimson.copy(alpha = 0.08f) else EmeraldVerified.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, if (isErrorNotice) AlertCrimson else EmeraldVerified),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = appealStatusNotice,
                            color = if (isErrorNotice) AlertCrimson else EmeraldVerified,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = {
                        val msg = appealDraft.trim()
                        onSubmitAppeal(msg)
                        if (msg.isNotBlank()) {
                            appealDraft = ""
                        }
                    },
                    enabled = !isSubmittingAppeal,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("send_appeal_button")
                ) {
                    if (isSubmittingAppeal) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "भेजा जा रहा है...",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Appeal",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPending) "संदेश अपडेट करें / पुनः भेजें" else "संदेश भेजें (Send Appeal)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }

                Text(
                    text = "जब तक सुपर एडमिन आपका खाता पुनः चालू नहीं करते, तब तक होम फ़ीड, चैट व अन्य सुविधाएं लॉक रहेंगी।",
                    color = TextMutedBrown,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, RoyalMaroon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("suspended_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out",
                        tint = RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "लॉग आउट करें (Sign Out)",
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DeletedAccountLockedScreen(
    memberName: String,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B0A0A), RoyalMaroon)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .padding(20.dp)
            .testTag("deleted_account_locked_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardPureWhite),
            border = BorderStroke(1.8.dp, HeritageGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(AlertCrimson.copy(alpha = 0.12f))
                        .border(2.dp, AlertCrimson, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Account Deleted",
                        tint = AlertCrimson,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "यह खाता निष्क्रिय / हटाया जा चुका है\n(Account Deactivated)",
                    color = RoyalMaroon,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                if (memberName.isNotBlank()) {
                    Text(
                        text = "सदस्य: $memberName",
                        color = TextMutedBrown,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGoldCream,
                    border = BorderStroke(1.dp, HeritageGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "आपका खाता सुपर एडमिन द्वारा हटाया (Soft Delete) गया है। आपका डेटा सुरक्षित है — यदि यह गलती से हुआ है तो कृपया पुनः रिकवरी के लिए सुपर एडमिन से संपर्क करें।",
                        color = TextDarkBrown,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("deleted_account_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "लॉग आउट करें (Sign Out)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}
