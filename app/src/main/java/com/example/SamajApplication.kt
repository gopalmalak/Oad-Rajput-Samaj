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
import com.example.utils.CrashDiagnosticReport
import com.example.utils.CrashLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Custom Application class for Oad Rajput Samaj.
 * - Registers a global setDefaultUncaughtExceptionHandler to catch any uncaught startup
 *   or runtime exception, save it to SharedPreferences, and display a fallback error
 *   screen with a "Copy Error" button instead of crashing silently.
 * - Ensures the default FirebaseApp is initialized safely at process startup.
 */
class SamajApplication : Application(), ImageLoaderFactory {

    private var startedActivityCount = 0
    private val appIoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processStartTimeMs = System.currentTimeMillis()
    private val mainHandler = Handler(Looper.getMainLooper())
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
        } catch (t: Throwable) {
            Log.w(TAG, "Safe Application Firebase init warning: ${t.message}")
        }

        appIoScope.launch {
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
            runCatching {
                com.example.ui.components.AdConfig.initFromResources(this@SamajApplication)
                com.example.ui.components.SafeAdManager.clearStaleCircuitBreakerFlags(this@SamajApplication)
                com.example.ui.components.SafeAdManager.initializeSdk(this@SamajApplication)
                com.example.ui.components.AdConfigManager.startListening(this@SamajApplication)
            }.onFailure { t ->
                Log.w(TAG, "Safe AdMob startup init warning: ${t.message}")
            }
        }

        runCatching {
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                    currentActivityRef = WeakReference(activity)
                }

                override fun onActivityStarted(activity: Activity) {
                    runCatching { startedActivityCount++ }
                    currentActivityRef = WeakReference(activity)
                }

                override fun onActivityResumed(activity: Activity) {
                    currentActivityRef = WeakReference(activity)
                    showPendingCrashDialogIfAny(activity)
                }

                override fun onActivityPaused(activity: Activity) {}

                override fun onActivityStopped(activity: Activity) {
                    runCatching {
                        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
                        if (startedActivityCount == 0) {
                            trimAppMemoryCaches(clearAds = true)
                        }
                    }
                }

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

        fun releaseMemoryCaches(context: Context, clearAds: Boolean = false) {
            runCatching {
                val app = context.applicationContext as? SamajApplication
                app?.trimAppMemoryCaches(clearAds = clearAds)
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
