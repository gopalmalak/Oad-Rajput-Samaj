package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.OnlineMusicRepository
import com.example.ui.components.AdMobInterstitialManager
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.provider.Settings
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.example.model.ReferralConfig
import com.example.utils.CrashDiagnosticReport
import com.example.utils.CrashLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.net.URLDecoder

/**
 * Custom Application class for Oad Rajput Samaj.
 * - Registers a global setDefaultUncaughtExceptionHandler to catch any uncaught startup
 *   or runtime exception, save it to SharedPreferences, and display a fallback error
 *   screen with a "Copy Error" button instead of crashing silently.
 * - Ensures the default FirebaseApp is initialized safely at process startup.
 */
class SamajApplication : Application(), ImageLoaderFactory {

    private val appIoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processStartTimeMs = System.currentTimeMillis()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var processLifecycleObserverRegistered = false
    @Volatile
    private var currentActivityRef: WeakReference<Activity>? = null
    @Volatile
    private var activeCrashDialogRef: WeakReference<AlertDialog>? = null

    override fun onCreate() {
        super.onCreate()

        // Install single unified global UncaughtExceptionHandler FIRST so startup & runtime crashes
        // are analyzed, persisted, synced to `app_crash_logs`, and shown on screen before exit.
        runCatching {
            CrashLogger.setCrashCapturedCallback(
                isStartupWindow = { (System.currentTimeMillis() - processStartTimeMs) < 8_000L },
                listener = { report, thread, _ ->
                    handleCrashDiagnosticPresentation(report, thread)
                }
            )
            CrashLogger.install(this)
        }.onFailure { t ->
            Log.w(TAG, "CrashLogger install warning: ${t.message}")
        }

        // Wrap all SDK initializations in individual try-catch blocks
        try {
            ensureFirebaseInitialized(this)
            configureFirestorePersistentCache()
        } catch (t: Throwable) {
            Log.w(TAG, "Safe Application Firebase init warning: ${t.message}")
        }

        runCatching {
            registerNetworkQualityMonitor(this)
        }.onFailure { t ->
            Log.w(TAG, "NetworkQualityMonitor registration warning: ${t.message}")
        }

        val isRobolectricTestRun = CrashLogger.isRobolectricEnvironment()

        if (!isRobolectricTestRun) {
            runCatching {
                FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(true)
            }.onFailure { t ->
                Log.w(TAG, "FirebaseAnalytics init skipped safely: ${t.message}")
            }
        }

        _pendingInstallReferrerCode.value = getPendingReferredByCode(this)

        appIoScope.launch {
            if (!isRobolectricTestRun) {
                runCatching {
                    CrashLogger.flushPendingLogs()
                }.onFailure { t ->
                    Log.w(TAG, "CrashLogger pending flush warning: ${t.message}")
                }
                runCatching {
                    com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
                        .setCrashlyticsCollectionEnabled(true)
                }.onFailure { t ->
                    Log.w(TAG, "Crashlytics init skipped safely: ${t.message}")
                }
            }
            runCatching {
                com.example.ui.components.AdMobConfig.prepareWebViewCacheDirectories(this@SamajApplication)
                com.example.ui.components.AdConfig.initFromResources(this@SamajApplication)
                com.example.ui.components.SafeAdManager.clearStaleCircuitBreakerFlags(this@SamajApplication)
                com.example.ui.components.SafeAdManager.initializeSdk(this@SamajApplication)
                com.example.ui.components.AdConfigManager.startListening(this@SamajApplication)
                com.example.ui.components.AppRuntimeConfigManager.startListening(this@SamajApplication)
            }.onFailure { t ->
                Log.w(TAG, "Safe AdMob startup init warning: ${t.message}")
            }
            runCatching {
                fetchAndStoreDeviceAndroidId(this@SamajApplication)
                detectPlayInstallReferrerIfFirstLaunch(this@SamajApplication)
            }.onFailure { t ->
                Log.w(TAG, "Safe Install Referrer check warning: ${t.message}")
            }
            if (!isRobolectricTestRun) {
                runCatching {
                    com.example.data.ReelUploadQueueManager.resumeIncompleteUploads(this@SamajApplication)
                }.onFailure { t ->
                    Log.w(TAG, "ReelUploadQueueManager resume warning: ${t.message}")
                }
            }
        }

        // Register ProcessLifecycleOwner for accurate process-wide Online/Offline presence
        // and Refer active timer auto-resume/pause (never flips Offline during internal Activity switches).
        runCatching {
            val registerObserver = {
                if (!processLifecycleObserverRegistered) {
                    processLifecycleObserverRegistered = true
                    ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
                        override fun onStart(owner: LifecycleOwner) {
                            runCatching {
                                com.example.viewmodel.SamajViewModel.globalForegroundHook?.invoke(true)
                            }.onFailure { t ->
                                Log.w(TAG, "ProcessLifecycle onStart hook warning: ${t.message}")
                            }
                        }

                        override fun onStop(owner: LifecycleOwner) {
                            runCatching {
                                trimAppMemoryCaches(clearAds = true)
                                com.example.viewmodel.SamajViewModel.globalForegroundHook?.invoke(false)
                            }.onFailure { t ->
                                Log.w(TAG, "ProcessLifecycle onStop hook warning: ${t.message}")
                            }
                        }
                    })
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                registerObserver()
            } else {
                mainHandler.post { runCatching { registerObserver() } }
            }
        }.onFailure { t ->
            Log.w(TAG, "ProcessLifecycleOwner registration warning: ${t.message}")
        }

        runCatching {
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                    currentActivityRef = WeakReference(activity)
                }

                override fun onActivityStarted(activity: Activity) {
                    currentActivityRef = WeakReference(activity)
                }

                override fun onActivityResumed(activity: Activity) {
                    currentActivityRef = WeakReference(activity)
                    showPendingCrashDialogIfAny(activity)
                }

                override fun onActivityPaused(activity: Activity) {}

                override fun onActivityStopped(activity: Activity) {}

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

                override fun onActivityDestroyed(activity: Activity) {
                    runCatching {
                        val dialog = activeCrashDialogRef?.get()
                        if (dialog != null && dialog.ownerActivity === activity) {
                            dialog.dismiss()
                            activeCrashDialogRef = null
                        }
                        if (currentActivityRef?.get() === activity) {
                            currentActivityRef = null
                        }
                        trimAppMemoryCaches(clearAds = false)
                    }
                }
            })
        }.onFailure { t ->
            Log.w(TAG, "ActivityLifecycleCallbacks registration warning: ${t.message}")
        }
    }

    private fun handleCrashDiagnosticPresentation(report: CrashDiagnosticReport, thread: Thread) {
        val aliveActivity = currentActivityRef?.get()
            ?.takeIf { !it.isFinishing && !it.isDestroyed }

        // If crash happened on a background thread while UI is alive, attempt immediate dialog
        if (thread !== Looper.getMainLooper().thread && aliveActivity != null) {
            runCatching {
                mainHandler.post {
                    runCatching { showCrashDiagnosticDialog(aliveActivity, report) }
                }
            }
        }

        // Relaunch into the launcher Activity with loop protection (max 1 auto-relaunch per 12s)
        runCatching {
            val prefs = getSharedPreferences("samaj_crash_report_prefs", Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val lastRelaunchMs = prefs.getLong("last_auto_relaunch_ms", 0L)
            if (now - lastRelaunchMs > 12_000L) {
                prefs.edit().putLong("last_auto_relaunch_ms", now).commit()
                val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION
                    )
                }
                if (launchIntent != null) {
                    startActivity(launchIntent)
                }
            }
        }.onFailure { t ->
            Log.w(TAG, "Crash diagnostic relaunch skipped: ${t.message}")
        }
    }

    private fun showPendingCrashDialogIfAny(activity: Activity) {
        runCatching {
            if (activity.isFinishing || activity.isDestroyed) return
            val existing = activeCrashDialogRef?.get()
            if (existing != null && existing.isShowing) return
            val report = CrashLogger.getLastUnshownCrashReport(this) ?: return
            mainHandler.post {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    showCrashDiagnosticDialog(activity, report)
                }
            }
        }.onFailure { t ->
            Log.w(TAG, "showPendingCrashDialogIfAny warning: ${t.message}")
        }
    }

    private fun showCrashDiagnosticDialog(activity: Activity, report: CrashDiagnosticReport) {
        runCatching {
            if (activity.isFinishing || activity.isDestroyed) return
            activeCrashDialogRef?.get()?.takeIf { it.isShowing }?.dismiss()

            val density = activity.resources.displayMetrics.density
            fun dp(value: Int): Int = (value * density + 0.5f).toInt()

            val rootScroll = ScrollView(activity).apply {
                isFillViewport = true
                setBackgroundColor(Color.parseColor("#FFF8EE"))
            }

            val container = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
            }

            // Header Banner
            val headerBox = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#6A1525"))
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), Color.parseColor("#FFD54F"))
                }
            }
            headerBox.addView(TextView(activity).apply {
                text = "⚠️ ऐप क्रैश डायग्नोस्टिक रिपोर्ट"
                setTextColor(Color.parseColor("#FFD54F"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = Typeface.DEFAULT_BOLD
            })
            headerBox.addView(TextView(activity).apply {
                text = "${report.errorType} • Thread: ${report.threadName} • ${report.timestampLabelHindi()}"
                setTextColor(Color.parseColor("#FFF0D6"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                setPadding(0, dp(3), 0, 0)
            })
            container.addView(headerBox)

            fun addSectionCard(title: String, body: String, bgHex: String, borderHex: String, titleColorHex: String, isMonospace: Boolean = false) {
                val spacer = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10) }

                val card = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    layoutParams = spacer
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor(bgHex))
                        cornerRadius = dp(10).toFloat()
                        setStroke(dp(1), Color.parseColor(borderHex))
                    }
                }
                card.addView(TextView(activity).apply {
                    text = title
                    setTextColor(Color.parseColor(titleColorHex))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                    typeface = Typeface.DEFAULT_BOLD
                })
                card.addView(TextView(activity).apply {
                    text = body
                    setTextColor(if (isMonospace) Color.parseColor("#FFE0B2") else Color.parseColor("#3E2723"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isMonospace) 10.5f else 13f)
                    if (isMonospace) {
                        typeface = Typeface.MONOSPACE
                    }
                    setTextIsSelectable(true)
                    setPadding(0, dp(4), 0, 0)
                })
                container.addView(card)
            }

            // (a) Exact File & Line
            val rootDetail = if (report.rootExceptionMessage.isNotBlank()) {
                "\nCaused by: ${report.rootExceptionType}: ${report.rootExceptionMessage}"
            } else {
                "\nCaused by: ${report.rootExceptionType}"
            }
            val methodLine = if (report.className.isNotBlank()) "\n${report.className}.${report.methodName}" else ""
            addSectionCard(
                title = "(a) Exact File & Line",
                body = "${report.locationLabel}$methodLine$rootDetail",
                bgHex = "#FFEBEE",
                borderHex = "#C62828",
                titleColorHex = "#B71C1C"
            )

            // (b) Kaaran (Hindi explanation)
            addSectionCard(
                title = "(b) कारण (Kaaran)",
                body = report.kaaranHindi.ifBlank { "इस क्रैश का मुख्य कारण ऊपर दी गई फ़ाइल और लाइन नंबर पर है।" },
                bgHex = "#FFF8E1",
                borderHex = "#D4A017",
                titleColorHex = "#6A1525"
            )

            // (c) Kya Fix Karna Hai
            addSectionCard(
                title = "(c) क्या Fix करना है (Kya Fix Karna Hai)",
                body = report.kyaFixKarnaHaiHindi.ifBlank { "नीचे दिए गए बटन से AI Studio Fix Prompt कॉपी करके पेस्ट करें।" },
                bgHex = "#E8F5E9",
                borderHex = "#2E7D32",
                titleColorHex = "#1B5E20"
            )

            // Stack trace preview
            addSectionCard(
                title = "Full Stack Trace (Scrollable)",
                body = report.stackTrace.take(3500).ifBlank { "(No stack trace)" },
                bgHex = "#1D1013",
                borderHex = "#6A1525",
                titleColorHex = "#FFD54F",
                isMonospace = true
            )

            // (d) Copy Fix Prompt for AI Studio button
            val promptText = report.aiStudioFixPrompt.ifBlank { CrashLogger.buildAiStudioFixPrompt(report) }
            val copyBtn = Button(activity).apply {
                text = "Copy Fix Prompt for AI Studio"
                isAllCaps = false
                setTextColor(Color.parseColor("#FFD54F"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                typeface = Typeface.DEFAULT_BOLD
                minHeight = dp(48)
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(14) }
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#6A1525"))
                    cornerRadius = dp(10).toFloat()
                    setStroke(dp(1), Color.parseColor("#FFD54F"))
                }
                setOnClickListener {
                    runCatching {
                        val cb = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cb?.setPrimaryClip(ClipData.newPlainText("AI Studio Fix Prompt", promptText))
                        Toast.makeText(activity, "AI Studio Fix Prompt कॉपी हो गया!", Toast.LENGTH_LONG).show()
                        text = "✓ Copied! Paste in AI Studio"
                    }
                }
            }
            container.addView(copyBtn)

            val dismissBtn = Button(activity).apply {
                text = "बंद करें (Dismiss)"
                isAllCaps = false
                setTextColor(Color.parseColor("#6A1525"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.DEFAULT_BOLD
                minHeight = dp(48)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(8) }
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(10).toFloat()
                    setStroke(dp(1), Color.parseColor("#D4A017"))
                }
            }
            container.addView(dismissBtn)

            rootScroll.addView(container)

            val dialog = AlertDialog.Builder(activity)
                .setView(rootScroll)
                .setCancelable(false)
                .create()
            dialog.setOwnerActivity(activity)
            dismissBtn.setOnClickListener {
                CrashLogger.markLastCrashReportShown(this)
                runCatching { dialog.dismiss() }
                activeCrashDialogRef = null
            }
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.window?.setGravity(Gravity.CENTER)
            activeCrashDialogRef = WeakReference(dialog)
            dialog.show()
        }.onFailure { t ->
            Log.w(TAG, "showCrashDiagnosticDialog failed: ${t.message}")
        }
    }

    override fun newImageLoader(): ImageLoader {
        return runCatching {
            ImageLoader.Builder(this)
                .memoryCache {
                    MemoryCache.Builder(this)
                        .maxSizePercent(0.25)
                        .strongReferencesEnabled(true)
                        .weakReferencesEnabled(false)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "coil_image_cache"))
                        .maxSizeBytes(50L * 1024L * 1024L)
                        .build()
                }
                .allowRgb565(true)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .fetcherDispatcher(Dispatchers.IO)
                .decoderDispatcher(Dispatchers.IO)
                .transformationDispatcher(Dispatchers.Default)
                .respectCacheHeaders(false)
                .crossfade(150)
                .build()
        }.getOrElse {
            ImageLoader(this)
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
        ) {
            trimAppMemoryCaches(clearAds = level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ||
                level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        trimAppMemoryCaches(clearAds = true)
    }

    fun trimAppMemoryCaches(clearAds: Boolean) {
        runCatching { Coil.imageLoader(this).memoryCache?.clear() }
        runCatching { com.example.ui.components.Base64ImageBytesCache.clear() }
        runCatching { com.example.ui.components.VideoThumbnailCache.clear() }
        runCatching { OnlineMusicRepository.clearCache() }
        if (clearAds) {
            runCatching { AdMobInterstitialManager.clearCachedAd() }
        }
    }

    companion object {
        private const val TAG = "SamajApplication"
        private val _pendingInstallReferrerCode = MutableStateFlow("")
        val pendingInstallReferrerCode: StateFlow<String> = _pendingInstallReferrerCode.asStateFlow()

        private val _isWeakOrOfflineNetwork = MutableStateFlow(false)
        val isWeakOrOfflineNetwork: StateFlow<Boolean> = _isWeakOrOfflineNetwork.asStateFlow()

        @Volatile
        var onLoadMoreReelsHook: (() -> Unit)? = null

        @Volatile
        var onRefreshReelDocHook: ((reelId: String, onResult: (com.example.model.SocialReel?) -> Unit) -> Unit)? = null

        @Volatile
        private var firestoreCacheConfigured = false

        @Volatile
        private var serverSlowUntilMs = 0L

        @Volatile
        private var networkCallbackRegistered = false

        fun configureFirestorePersistentCache() {
            if (firestoreCacheConfigured) return
            synchronized(initLock) {
                if (firestoreCacheConfigured) return
                runCatching {
                    val settings = firestoreSettings {
                        setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder()
                                .setSizeBytes(100L * 1024L * 1024L)
                                .build()
                        )
                    }
                    FirebaseFirestore.getInstance().firestoreSettings = settings
                    firestoreCacheConfigured = true
                    Log.i(TAG, "Firestore 100MB PersistentCacheSettings enabled at startup")
                }.onFailure { t ->
                    firestoreCacheConfigured = true
                    Log.w(TAG, "Firestore PersistentCacheSettings skipped: ${t.message}")
                }
            }
        }

        fun evaluateWeakOrOfflineNetwork(context: Context): Boolean {
            val now = System.currentTimeMillis()
            val transportWeakOrOffline = runCatching {
                val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return@runCatching false
                val activeNetwork = cm.activeNetwork ?: return@runCatching true
                val caps = cm.getNetworkCapabilities(activeNetwork) ?: return@runCatching true
                val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                if (!hasInternet) return@runCatching true
                val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                if (!isValidated) return@runCatching true
                val isHighSpeedUnmetered = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                if (isHighSpeedUnmetered) return@runCatching false
                val downKbps = caps.linkDownstreamBandwidthKbps
                val congested = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                    !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_CONGESTED)
                (downKbps in 1..1499) || congested
            }.getOrDefault(false)
            return transportWeakOrOffline || (now < serverSlowUntilMs)
        }

        fun refreshNetworkQuality(context: Context) {
            _isWeakOrOfflineNetwork.value = evaluateWeakOrOfflineNetwork(context)
        }

        fun markTemporarySlowServerWindow(context: Context?, durationMs: Long = 30_000L) {
            serverSlowUntilMs = System.currentTimeMillis() + durationMs
            _isWeakOrOfflineNetwork.value = true
            if (context != null) {
                runCatching { refreshNetworkQuality(context) }
            }
        }

        fun clearTemporarySlowServerWindow(context: Context?) {
            serverSlowUntilMs = 0L
            if (context != null) {
                runCatching { refreshNetworkQuality(context) }
            } else {
                _isWeakOrOfflineNetwork.value = false
            }
        }

        private fun registerNetworkQualityMonitor(context: Context) {
            val appCtx = context.applicationContext
            refreshNetworkQuality(appCtx)
            if (networkCallbackRegistered) return
            val cm = appCtx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            networkCallbackRegistered = true
            runCatching {
                cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        refreshNetworkQuality(appCtx)
                    }

                    override fun onLost(network: Network) {
                        refreshNetworkQuality(appCtx)
                    }

                    override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                        refreshNetworkQuality(appCtx)
                    }
                })
            }.onFailure {
                networkCallbackRegistered = false
            }
        }

        fun releaseMemoryCaches(context: Context, clearAds: Boolean = false) {
            runCatching {
                val app = context.applicationContext as? SamajApplication
                app?.trimAppMemoryCaches(clearAds = clearAds)
            }
        }

        fun getDeviceAndroidId(context: Context): String {
            return runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val cached = prefs.getString(ReferralConfig.KEY_DEVICE_ANDROID_ID, "").orEmpty()
                if (cached.isNotBlank()) {
                    cached
                } else {
                    fetchAndStoreDeviceAndroidId(context)
                }
            }.getOrDefault("")
        }

        private fun fetchAndStoreDeviceAndroidId(context: Context): String {
            return runCatching {
                val rawId = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ANDROID_ID
                ).orEmpty().trim()
                if (rawId.isNotBlank()) {
                    context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(ReferralConfig.KEY_DEVICE_ANDROID_ID, rawId)
                        .apply()
                }
                rawId
            }.getOrDefault("")
        }

        private fun extractNormalizedInstallReferrerCode(rawReferrer: String?): String {
            if (rawReferrer.isNullOrBlank()) return ""
            var pass = rawReferrer.trim()
            repeat(3) {
                val direct = ReferralConfig.extractRefCodeFromReferrerString(pass)
                if (direct.length >= 6) return direct
                if (pass.contains("referrer=", ignoreCase = true)) {
                    val sub = pass.substringAfter("referrer=").substringBefore("&")
                    val fromSub = ReferralConfig.extractRefCodeFromReferrerString(sub)
                    if (fromSub.length >= 6) return fromSub
                    pass = sub
                }
                val decoded = runCatching { URLDecoder.decode(pass, "UTF-8") }.getOrDefault(pass)
                if (decoded == pass) return@repeat
                pass = decoded
            }
            return ReferralConfig.extractRefCodeFromReferrerString(pass)
        }

        fun getPendingReferredByCode(context: Context): String {
            return runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .getString(ReferralConfig.KEY_PENDING_REFERRER_CODE, "")
                    .orEmpty()
                    .trim()
                    .uppercase()
            }.getOrDefault("")
        }

        fun setPendingReferredByCode(context: Context, rawCode: String) {
            val cleaned = extractNormalizedInstallReferrerCode(rawCode)
                .ifBlank { rawCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' } }
            if (cleaned.length < 6) return
            val bounded = cleaned.take(20)
            runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(ReferralConfig.KEY_PENDING_REFERRER_CODE, bounded)
                    .apply()
            }
            _pendingInstallReferrerCode.value = bounded
        }

        fun clearPendingReferredByCode(context: Context) {
            runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .remove(ReferralConfig.KEY_PENDING_REFERRER_CODE)
                    .apply()
            }
            _pendingInstallReferrerCode.value = ""
        }

        fun getDailyActiveSeconds(context: Context, dateKey: String): Long {
            if (dateKey.isBlank()) return 0L
            return runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .getLong("${ReferralConfig.KEY_DAILY_ACTIVE_SECONDS_PREFIX}$dateKey", 0L)
                    .coerceAtLeast(0L)
            }.getOrDefault(0L)
        }

        fun setDailyActiveSeconds(context: Context, dateKey: String, seconds: Long) {
            if (dateKey.isBlank()) return
            runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong("${ReferralConfig.KEY_DAILY_ACTIVE_SECONDS_PREFIX}$dateKey", seconds.coerceAtLeast(0L))
                    .apply()
            }
        }

        fun addDailyActiveSeconds(context: Context, dateKey: String, deltaSeconds: Long): Long {
            if (dateKey.isBlank() || deltaSeconds <= 0L) return getDailyActiveSeconds(context, dateKey)
            return runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val dayKey = "${ReferralConfig.KEY_DAILY_ACTIVE_SECONDS_PREFIX}$dateKey"
                val nextDay = (prefs.getLong(dayKey, 0L) + deltaSeconds).coerceAtLeast(0L)
                val nextTotal = (prefs.getLong(ReferralConfig.KEY_TOTAL_LOCAL_ACTIVE_SECONDS, 0L) + deltaSeconds).coerceAtLeast(0L)
                prefs.edit()
                    .putLong(dayKey, nextDay)
                    .putLong(ReferralConfig.KEY_TOTAL_LOCAL_ACTIVE_SECONDS, nextTotal)
                    .apply()
                nextDay
            }.getOrDefault(0L)
        }

        fun getDailyPaidSeconds(context: Context, dateKey: String): Long {
            if (dateKey.isBlank()) return 0L
            return runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .getLong("${ReferralConfig.KEY_DAILY_PAID_SECONDS_PREFIX}$dateKey", 0L)
                    .coerceAtLeast(0L)
            }.getOrDefault(0L)
        }

        fun setDailyPaidSeconds(context: Context, dateKey: String, seconds: Long) {
            if (dateKey.isBlank()) return
            runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong("${ReferralConfig.KEY_DAILY_PAID_SECONDS_PREFIX}$dateKey", seconds.coerceAtLeast(0L))
                    .apply()
            }
        }

        fun getTotalActiveSecondsCached(context: Context): Long {
            return runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .getLong(ReferralConfig.KEY_TOTAL_LOCAL_ACTIVE_SECONDS, 0L)
                    .coerceAtLeast(0L)
            }.getOrDefault(0L)
        }

        fun setTotalActiveSecondsCached(context: Context, totalSeconds: Long) {
            runCatching {
                context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(ReferralConfig.KEY_TOTAL_LOCAL_ACTIVE_SECONDS, totalSeconds.coerceAtLeast(0L))
                    .apply()
            }
        }

        fun addPendingUnsyncedSeconds(context: Context, dateKey: String, deltaSeconds: Long) {
            if (dateKey.isBlank() || deltaSeconds <= 0L) return
            runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val key = "${ReferralConfig.KEY_PENDING_UNSYNCED_SECONDS_PREFIX}$dateKey"
                val next = (prefs.getLong(key, 0L) + deltaSeconds).coerceAtLeast(0L)
                val dates = (prefs.getStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, emptySet()) ?: emptySet())
                    .toMutableSet()
                dates.add(dateKey)
                prefs.edit()
                    .putLong(key, next)
                    .putStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, dates)
                    .apply()
            }
        }

        fun getPendingUnsyncedSecondsMap(context: Context): Map<String, Long> {
            return runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val dates = prefs.getStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, emptySet()).orEmpty()
                val result = LinkedHashMap<String, Long>()
                dates.forEach { d ->
                    val secs = prefs.getLong("${ReferralConfig.KEY_PENDING_UNSYNCED_SECONDS_PREFIX}$d", 0L)
                    if (secs > 0L) result[d] = secs
                }
                result
            }.getOrDefault(emptyMap())
        }

        fun consumePendingUnsyncedSeconds(context: Context, dateKey: String, syncedDelta: Long) {
            if (dateKey.isBlank() || syncedDelta <= 0L) return
            runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val key = "${ReferralConfig.KEY_PENDING_UNSYNCED_SECONDS_PREFIX}$dateKey"
                val remaining = (prefs.getLong(key, 0L) - syncedDelta).coerceAtLeast(0L)
                val dates = (prefs.getStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, emptySet()) ?: emptySet())
                    .toMutableSet()
                val editor = prefs.edit()
                if (remaining <= 0L) {
                    editor.remove(key)
                    dates.remove(dateKey)
                } else {
                    editor.putLong(key, remaining)
                }
                editor.putStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, dates)
                editor.apply()
            }
        }

        fun clearAllPendingUnsyncedSeconds(context: Context) {
            runCatching {
                val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
                val dates = prefs.getStringSet(ReferralConfig.KEY_PENDING_UNSYNCED_DATES, emptySet()).orEmpty()
                val editor = prefs.edit()
                dates.forEach { d ->
                    editor.remove("${ReferralConfig.KEY_PENDING_UNSYNCED_SECONDS_PREFIX}$d")
                }
                editor.remove(ReferralConfig.KEY_PENDING_UNSYNCED_DATES)
                editor.apply()
            }
        }

        private fun detectPlayInstallReferrerIfFirstLaunch(context: Context) {
            val prefs = context.getSharedPreferences(ReferralConfig.PREFS_NAME, Context.MODE_PRIVATE)
            val cachedPending = getPendingReferredByCode(context)
            if (cachedPending.isNotBlank()) {
                _pendingInstallReferrerCode.value = cachedPending
            }
            if (prefs.getBoolean(ReferralConfig.KEY_INSTALL_REFERRER_CHECKED, false)) {
                return
            }

            val client = runCatching {
                InstallReferrerClient.newBuilder(context.applicationContext).build()
            }.getOrElse { t ->
                Log.w(TAG, "InstallReferrerClient build skipped: ${t.message}")
                return
            }

            runCatching {
                client.startConnection(object : InstallReferrerStateListener {
                    override fun onInstallReferrerSetupFinished(responseCode: Int) {
                        try {
                            when (responseCode) {
                                InstallReferrerClient.InstallReferrerResponse.OK -> {
                                    val rawReferrer = runCatching {
                                        client.installReferrer?.installReferrer
                                    }.getOrNull()
                                    val refCode = extractNormalizedInstallReferrerCode(rawReferrer)
                                    val editor = prefs.edit()
                                        .putBoolean(ReferralConfig.KEY_INSTALL_REFERRER_CHECKED, true)
                                    if (refCode.isNotBlank()) {
                                        editor.putString(ReferralConfig.KEY_PENDING_REFERRER_CODE, refCode)
                                        _pendingInstallReferrerCode.value = refCode
                                        Log.i(TAG, "Captured Play Install Referrer code: $refCode")
                                    }
                                    editor.apply()
                                }
                                InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED,
                                InstallReferrerClient.InstallReferrerResponse.DEVELOPER_ERROR -> {
                                    prefs.edit()
                                        .putBoolean(ReferralConfig.KEY_INSTALL_REFERRER_CHECKED, true)
                                        .apply()
                                }
                                else -> {
                                    // SERVICE_UNAVAILABLE — retry on next launch
                                    Log.w(TAG, "InstallReferrer transient responseCode=$responseCode")
                                }
                            }
                        } catch (t: Throwable) {
                            Log.w(TAG, "InstallReferrer read error: ${t.message}")
                        } finally {
                            runCatching { client.endConnection() }
                        }
                    }

                    override fun onInstallReferrerServiceDisconnected() {
                        Log.d(TAG, "InstallReferrer service disconnected")
                    }
                })
            }.onFailure { t ->
                Log.w(TAG, "InstallReferrer startConnection failed: ${t.message}")
                runCatching { client.endConnection() }
            }
        }
        private val initLock = Any()

        private fun isDefaultAppReady(appContext: Context): Boolean {
            val hasApps = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
            if (hasApps) return true
            return runCatching { FirebaseApp.getInstance() }.isSuccess
        }

        private fun buildFallbackFirebaseOptions(appContext: Context): FirebaseOptions? {
            return try {
                val appId = appContext.getString(R.string.fallback_firebase_app_id).trim()
                val apiKey = appContext.getString(R.string.fallback_firebase_api_key).trim()
                val projectId = appContext.getString(R.string.fallback_firebase_project_id).trim()
                val gcmSenderId = appContext.getString(R.string.fallback_firebase_gcm_sender_id).trim()
                val storageBucket = appContext.getString(R.string.fallback_firebase_storage_bucket).trim()
                val databaseUrl = appContext.getString(R.string.fallback_firebase_database_url).trim()

                if (appId.isBlank() || apiKey.isBlank() || projectId.isBlank()) {
                    null
                } else {
                    val builder = FirebaseOptions.Builder()
                        .setApplicationId(appId)
                        .setApiKey(apiKey)
                        .setProjectId(projectId)
                    if (gcmSenderId.isNotBlank()) builder.setGcmSenderId(gcmSenderId)
                    if (storageBucket.isNotBlank()) builder.setStorageBucket(storageBucket)
                    if (databaseUrl.isNotBlank()) builder.setDatabaseUrl(databaseUrl)
                    builder.build()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Unable to read fallback FirebaseOptions resources: ${t.message}")
                null
            }
        }

        fun ensureFirebaseInitialized(context: Context): Boolean {
            val appContext = context.applicationContext ?: context
            if (isDefaultAppReady(appContext)) {
                return true
            }
            return synchronized(initLock) {
                if (isDefaultAppReady(appContext)) {
                    return@synchronized true
                }

                try {
                    val initialized = FirebaseApp.initializeApp(appContext)
                    if (initialized != null || isDefaultAppReady(appContext)) {
                        Log.i(TAG, "Default FirebaseApp initialized via google-services for ${appContext.packageName}")
                        return@synchronized true
                    }
                } catch (e: IllegalStateException) {
                    if (isDefaultAppReady(appContext)) return@synchronized true
                    Log.w(TAG, "Default FirebaseApp.initializeApp threw IllegalStateException: ${e.message}")
                } catch (t: Throwable) {
                    Log.w(TAG, "Default FirebaseApp.initializeApp failed: ${t.message}")
                }

                try {
                    val resourceOptions = FirebaseOptions.fromResource(appContext)
                    if (resourceOptions != null) {
                        FirebaseApp.initializeApp(appContext, resourceOptions)
                        if (isDefaultAppReady(appContext)) {
                            Log.i(TAG, "Default FirebaseApp initialized via FirebaseOptions.fromResource")
                            return@synchronized true
                        }
                    }
                } catch (e: IllegalStateException) {
                    if (isDefaultAppReady(appContext)) return@synchronized true
                    Log.w(TAG, "FirebaseOptions.fromResource init threw IllegalStateException: ${e.message}")
                } catch (t: Throwable) {
                    Log.w(TAG, "FirebaseOptions.fromResource init failed: ${t.message}")
                }

                try {
                    val fallbackOptions = buildFallbackFirebaseOptions(appContext)
                    if (fallbackOptions != null) {
                        FirebaseApp.initializeApp(appContext, fallbackOptions)
                        if (isDefaultAppReady(appContext)) {
                            Log.i(TAG, "Default FirebaseApp initialized via manual FirebaseOptions fallback for ${appContext.packageName}")
                            return@synchronized true
                        }
                    }
                } catch (e: IllegalStateException) {
                    if (isDefaultAppReady(appContext)) return@synchronized true
                    Log.w(TAG, "Manual FirebaseOptions init threw IllegalStateException: ${e.message}")
                } catch (t: Throwable) {
                    Log.e(TAG, "Manual FirebaseOptions fallback failed: ${t.message}", t)
                }

                isDefaultAppReady(appContext)
            }
        }
    }
}
