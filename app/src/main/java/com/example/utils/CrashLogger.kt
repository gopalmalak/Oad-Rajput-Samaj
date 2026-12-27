package com.example.utils

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.Keep
import coil.Coil
import com.example.BuildConfig
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.CrashMonitorHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Structured crash diagnostic report synced to Firestore `app_crash_logs`
 * and displayed on-screen + inside `AdminCrashMonitorScreen`.
 */
@Keep
@IgnoreExtraProperties
data class CrashDiagnosticReport(
    val id: String = "",
    val fileName: String = "Unknown.kt",
    val lineNumber: Int = -1,
    val className: String = "",
    val methodName: String = "",
    val locationLabel: String = "Unknown.kt : ?",
    val rootExceptionType: String = "Exception",
    val rootExceptionMessage: String = "",
    val topExceptionSummary: String = "",
    val threadName: String = "main",
    val featureName: String = "App",
    val screenName: String = "App",
    val errorType: String = "UNCAUGHT_CRASH",
    val kaaranHindi: String = "",
    val kyaFixKarnaHaiHindi: String = "",
    val stackTrace: String = "",
    val aiStudioFixPrompt: String = "",
    val appVersion: String = "",
    val deviceModel: String = "",
    val userId: String = "",
    val timestampMillis: Long = 0L,
    val resolved: Boolean = false
) {
    fun timestampLabelHindi(): String {
        if (timestampMillis <= 0L) return ""
        return runCatching {
            SimpleDateFormat("dd MMM, hh:mm a", Locale("hi", "IN")).format(Date(timestampMillis))
        }.getOrElse {
            SimpleDateFormat("dd MMM, HH:mm", Locale.US).format(Date(timestampMillis))
        }
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fileName", fileName)
        put("lineNumber", lineNumber)
        put("className", className)
        put("methodName", methodName)
        put("locationLabel", locationLabel)
        put("rootExceptionType", rootExceptionType)
        put("rootExceptionMessage", rootExceptionMessage)
        put("topExceptionSummary", topExceptionSummary)
        put("threadName", threadName)
        put("featureName", featureName)
        put("screenName", screenName)
        put("errorType", errorType)
        put("kaaranHindi", kaaranHindi)
        put("kyaFixKarnaHaiHindi", kyaFixKarnaHaiHindi)
        put("stackTrace", stackTrace)
        put("aiStudioFixPrompt", aiStudioFixPrompt)
        put("appVersion", appVersion)
        put("deviceModel", deviceModel)
        put("userId", userId)
        put("timestampMillis", timestampMillis)
        put("resolved", resolved)
    }

    companion object {
        fun fromJson(obj: JSONObject): CrashDiagnosticReport {
            val fileName = obj.optString("fileName", "Unknown.kt").ifBlank { "Unknown.kt" }
            val lineNumber = obj.optInt("lineNumber", -1)
            val fallbackLoc = if (lineNumber > 0) "$fileName : $lineNumber" else fileName
            return CrashDiagnosticReport(
                id = obj.optString("id"),
                fileName = fileName,
                lineNumber = lineNumber,
                className = obj.optString("className"),
                methodName = obj.optString("methodName"),
                locationLabel = obj.optString("locationLabel", fallbackLoc).ifBlank { fallbackLoc },
                rootExceptionType = obj.optString("rootExceptionType", "Exception"),
                rootExceptionMessage = obj.optString("rootExceptionMessage"),
                topExceptionSummary = obj.optString("topExceptionSummary"),
                threadName = obj.optString("threadName", "main"),
                featureName = obj.optString("featureName", "App"),
                screenName = obj.optString("screenName", "App"),
                errorType = obj.optString("errorType", "UNCAUGHT_CRASH"),
                kaaranHindi = obj.optString("kaaranHindi"),
                kyaFixKarnaHaiHindi = obj.optString("kyaFixKarnaHaiHindi"),
                stackTrace = obj.optString("stackTrace"),
                aiStudioFixPrompt = obj.optString("aiStudioFixPrompt"),
                appVersion = obj.optString("appVersion"),
                deviceModel = obj.optString("deviceModel"),
                userId = obj.optString("userId"),
                timestampMillis = obj.optLong("timestampMillis", 0L),
                resolved = obj.optBoolean("resolved", false)
            )
        }
    }
}

/**
 * Global crash & handled error logger with structured Hindi root-cause diagnostics.
 * - Captures startup and runtime uncaught exceptions before process exit (single unified handler).
 * - Extracts the first `com.example.*` frame (`FileName.kt : LineNumber`) and root `Caused by:` exception.
 * - Classifies root cause (`कारण`) and concrete fix (`क्या Fix करना है`) in simple Hindi.
 * - Persists synchronously to SharedPreferences so the on-screen diagnostic card survives process death.
 * - Syncs structured crash reports to Firestore `app_crash_logs` (and legacy `app_error_logs`).
 */
object CrashLogger {

    private const val TAG = "CrashLogger"
    const val COLLECTION_ERROR_LOGS = "app_error_logs"
    const val COLLECTION_CRASH_LOGS = "crash_logs"
    const val COLLECTION_LEGACY_CRASH_LOGS = "app_crash_logs"

    private const val PREFS_NAME = "samaj_crash_logger_prefs"
    private const val REPORT_PREFS_NAME = "samaj_crash_report_prefs"
    private const val KEY_PENDING_LOGS = "pending_error_logs_json"
    private const val KEY_PENDING_CRASH_LOGS = "pending_crash_logs_json"
    private const val KEY_LAST_CACHE_CLEAR_NONCE = "last_applied_cache_clear_nonce"
    private const val KEY_LAST_STACK_TRACE = "last_stack_trace"
    private const val KEY_LAST_CRASH_TIME = "last_crash_time"
    private const val KEY_LAST_CRASH_REPORT_JSON = "last_crash_report_json"
    private const val KEY_LOCAL_CRASH_REPORTS_LIST = "local_crash_reports_list_json"
    private const val KEY_HAS_UNSHOWN_CRASH = "has_unshown_crash"
    private const val MAX_LOCAL_CRASH_HISTORY = 25

    private const val MAX_MESSAGE_LEN = 900
    private const val MAX_STACK_LEN = 7500
    private const val MAX_PROMPT_LEN = 9000
    private const val MAX_PENDING_LOCAL = 5
    private const val PER_SIGNATURE_COOLDOWN_MS = 60_000L
    private const val WINDOW_DURATION_MS = 60_000L
    private const val MAX_LOGS_PER_WINDOW = 10
    private const val MAX_LOGS_PER_SESSION = 40

    private val isInstalled = AtomicBoolean(false)
    private val loggerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var appContextRef: Context? = null
    @Volatile
    private var defaultHandler: Thread.UncaughtExceptionHandler? = null
    @Volatile
    private var onCrashCapturedListener: ((CrashDiagnosticReport, Thread, Throwable) -> Unit)? = null
    @Volatile
    private var isStartupCrashChecker: (() -> Boolean)? = null

    private val signatureLastSentMs = ConcurrentHashMap<String, Long>()
    private val windowStartMs = AtomicLong(0L)
    private val windowCount = AtomicInteger(0)
    private val sessionCount = AtomicInteger(0)
    private val isFlushingPending = AtomicBoolean(false)

    private fun appVersionLabel(): String =
        runCatching { "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})" }.getOrDefault("unknown")

    private fun deviceModelLabel(): String =
        runCatching {
            val man = Build.MANUFACTURER.orEmpty().trim()
            val mod = Build.MODEL.orEmpty().trim()
            val api = Build.VERSION.SDK_INT
            val base = if (mod.startsWith(man, ignoreCase = true)) mod else "$man $mod".trim()
            "$base (API $api)"
        }.getOrDefault("Android")

    fun setCrashCapturedCallback(
        isStartupWindow: (() -> Boolean)? = null,
        listener: ((CrashDiagnosticReport, Thread, Throwable) -> Unit)?
    ) {
        // Store startup window checker only. Never invoke public UI crash dialog listeners
        // so normal users never see stack traces or AI Studio fix prompts.
        isStartupCrashChecker = isStartupWindow
        onCrashCapturedListener = null
    }

    /**
     * Detects Robolectric / JVM shadow unit-test runtimes so test-harness artifacts
     * (e.g. `SQLiteConnection.$$robo$$nativeOpen$nativeBinding` in `SQLiteEventStore`)
     * are never persisted to production `crash_logs` or `app_error_logs`.
     */
    fun isRobolectricEnvironment(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty()
        val hardware = Build.HARDWARE.orEmpty()
        val product = Build.PRODUCT.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val model = Build.MODEL.orEmpty()
        if (fingerprint.contains("robolectric", ignoreCase = true) ||
            hardware.contains("robolectric", ignoreCase = true) ||
            product.contains("robolectric", ignoreCase = true) ||
            device.contains("robolectric", ignoreCase = true) ||
            model.contains("robolectric", ignoreCase = true)
        ) {
            return true
        }
        return runCatching {
            Class.forName("org.robolectric.Robolectric", false, CrashLogger::class.java.classLoader)
            true
        }.getOrDefault(false)
    }

    /**
     * Returns true when a throwable, log message, stack trace, or device metadata belongs
     * to Robolectric or shadow test-harness noise rather than a real production device error.
     */
    fun isTestHarnessNoise(
        throwable: Throwable? = null,
        message: String = "",
        stackTrace: String = "",
        deviceModel: String = "",
        locationLabel: String = "",
        className: String = ""
    ): Boolean {
        val throwableText = buildString {
            var current = throwable
            var depth = 0
            while (current != null && depth < 8) {
                append(current.javaClass.name).append(' ')
                append(current.message.orEmpty()).append(' ')
                current.stackTrace.take(15).forEach { frame ->
                    append(frame.className).append('.').append(frame.methodName).append(' ')
                }
                current = current.cause
                depth++
            }
        }
        val combined = "$throwableText $message $stackTrace $deviceModel $locationLabel $className"
            .lowercase(Locale.US)
        if (combined.isBlank()) return false

        if (combined.contains("\$\$robo\$\$") ||
            combined.contains("nativeopen\$nativebinding") ||
            combined.contains("org.robolectric.") ||
            combined.contains("robolectric") ||
            combined.contains("shadowpausedlooper") ||
            combined.contains("sandboxclassloader")
        ) {
            return true
        }

        val isSqliteTransportBindingError =
            combined.contains("unsatisfiedlinkerror") &&
                (combined.contains("sqliteconnection") ||
                    combined.contains("sqliteeventstore") ||
                    combined.contains("workinitializer") ||
                    combined.contains("datatransport"))
        return isSqliteTransportBindingError
    }

    fun isTestHarnessReport(report: CrashDiagnosticReport): Boolean =
        isTestHarnessNoise(
            message = "${report.rootExceptionType} ${report.rootExceptionMessage} ${report.topExceptionSummary}",
            stackTrace = report.stackTrace,
            deviceModel = report.deviceModel,
            locationLabel = report.locationLabel,
            className = report.className
        ) || report.errorType.equals("TEST_HARNESS_NOISE", ignoreCase = true)

    fun install(context: Context) {
        val appCtx = context.applicationContext ?: context
        appContextRef = appCtx
        if (isRobolectricEnvironment()) {
            Log.d(TAG, "Skipping CrashLogger production uncaught handler under Robolectric test harness")
            return
        }
        if (!isInstalled.compareAndSet(false, true)) return

        runCatching {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            defaultHandler = previous
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    val isStartup = runCatching { isStartupCrashChecker?.invoke() == true }.getOrDefault(false)
                    val report = analyzeThrowable(
                        throwable = throwable,
                        threadName = thread.name.orEmpty().ifBlank { "unknown" },
                        errorType = if (isStartup) "STARTUP_CRASH" else "UNCAUGHT_CRASH"
                    )
                    if (isRobolectricEnvironment() || isTestHarnessNoise(
                            throwable = throwable,
                            message = "${report.rootExceptionType}: ${report.rootExceptionMessage}",
                            stackTrace = report.stackTrace,
                            deviceModel = report.deviceModel,
                            locationLabel = report.locationLabel,
                            className = report.className
                        )
                    ) {
                        Log.w(
                            TAG,
                            "Ignored test-harness exception at ${report.locationLabel}: ${report.rootExceptionType}"
                        )
                        return@setDefaultUncaughtExceptionHandler
                    }
                    // Persist silently & synchronously BEFORE process exit for Super Admin Crash Monitor
                    saveLastCrashReport(appCtx, report, markUnshown = false)
                    Log.e(
                        TAG,
                        "FATAL ${report.errorType} at ${report.locationLabel} | ${report.rootExceptionType}: ${report.rootExceptionMessage}\n${report.stackTrace}",
                        throwable
                    )

                    val legacyEntry = buildLegacyJsonEntry(
                        screenName = report.screenName,
                        featureName = report.featureName,
                        errorType = "UNCAUGHT_CRASH",
                        message = "[${report.locationLabel}] ${report.rootExceptionType}: ${report.rootExceptionMessage}".take(MAX_MESSAGE_LEN),
                        stackTrace = "[Thread: ${report.threadName}]\n${report.stackTrace}".take(MAX_STACK_LEN),
                        userId = report.userId
                    )
                    queuePendingLocally(appCtx, KEY_PENDING_LOGS, legacyEntry)
                    queuePendingLocally(appCtx, KEY_PENDING_CRASH_LOGS, report.toJson())

                    // Best-effort immediate Firestore sync if Firebase is ready
                    if (SamajApplication.ensureFirebaseInitialized(appCtx)) {
                        try {
                            writeCrashReportToFirestoreNow(appCtx, report)
                            if (report.userId.isNotBlank()) {
                                writeLegacyJsonToFirestoreNow(appCtx, legacyEntry)
                                AppAnalyticsTracker.trackCrashEvent(appCtx)
                            }
                        } catch (_: Throwable) {
                            // Pending queue will flush automatically on next app launch/sign-in
                        }
                    }

                    // Crash reports are shown strictly inside the authenticated Super Admin Panel.
                    // Never trigger public popups on normal user screens.
                } catch (t: Throwable) {
                    Log.w(TAG, "Uncaught crash capture warning: ${t.message}")
                } finally {
                    previous?.uncaughtException(thread, throwable)
                }
            }
        }.onFailure { t ->
            Log.w(TAG, "Failed to install CrashLogger handler: ${t.message}")
        }
    }

    /**
     * Walks the `Caused by:` chain to find the root exception, extracts the first `com.example.*`
     * Kotlin frame (`FileName.kt : LineNumber`), and classifies the cause & fix in simple Hindi.
     */
    fun analyzeThrowable(
        throwable: Throwable,
        threadName: String = Thread.currentThread().name.orEmpty().ifBlank { "main" },
        errorType: String = "UNCAUGHT_CRASH"
    ): CrashDiagnosticReport {
        val fullStack = formatStackTrace(throwable)
        val causeChain = mutableListOf<Throwable>()
        val visited = mutableSetOf<Throwable>()
        var current: Throwable? = throwable
        while (current != null && visited.add(current)) {
            causeChain.add(current)
            current = current.cause
        }
        val rootCause = causeChain.lastOrNull() ?: throwable

        // Prefer the first com.example.* frame inside the root cause, otherwise scan outward
        val appFrame = causeChain.asReversed()
            .asSequence()
            .flatMap { it.stackTrace.asSequence() }
            .firstOrNull { frame ->
                frame.className.startsWith("com.example.") &&
                    !frame.className.startsWith("com.example.utils.CrashLogger")
            } ?: causeChain.asReversed()
            .asSequence()
            .flatMap { it.stackTrace.asSequence() }
            .firstOrNull { frame -> frame.className.startsWith("com.example.") }

        val rawClassName = appFrame?.className.orEmpty()
        val rawFileName = appFrame?.fileName.orEmpty().trim()
        val derivedFileName = if (
            rawFileName.isNotBlank() &&
            !rawFileName.equals("SourceFile", ignoreCase = true) &&
            !rawFileName.equals("Unknown Source", ignoreCase = true)
        ) {
            rawFileName
        } else if (rawClassName.isNotBlank()) {
            val simple = rawClassName.substringAfterLast('.').substringBefore('$')
            if (simple.isNotBlank()) "$simple.kt" else "Unknown.kt"
        } else {
            "Unknown.kt"
        }
        val lineNumber = appFrame?.lineNumber ?: -1
        val locationLabel = if (lineNumber > 0) "$derivedFileName : $lineNumber" else derivedFileName
        val methodName = appFrame?.methodName.orEmpty()
        val screenName = if (rawClassName.isNotBlank()) {
            rawClassName.substringAfterLast('.').substringBefore('$').take(80)
        } else {
            "App"
        }

        val rootType = rootCause.javaClass.simpleName.ifBlank { rootCause.javaClass.name }
        val rootMsg = rootCause.message.orEmpty().trim().take(MAX_MESSAGE_LEN)
        val topType = throwable.javaClass.simpleName.ifBlank { throwable.javaClass.name }
        val topMsg = throwable.message.orEmpty().trim().take(MAX_MESSAGE_LEN)
        val topSummary = if (topMsg.isNotBlank()) "$topType: $topMsg" else topType

        val feature = CrashMonitorHelper.normalizeFeatureName(null, "$screenName $rawClassName $rootMsg $topMsg")
        val (kaaranHindi, kyaFixHindi) = classifyInHindi(
            rootType = rootType,
            rootMessage = rootMsg,
            topType = topType,
            topMessage = topMsg,
            locationLabel = locationLabel,
            fullStack = fullStack
        )

        val now = System.currentTimeMillis()
        val docId = "crash_${now}_${UUID.randomUUID().toString().take(8)}"
        val appVersion = appVersionLabel().take(60)
        val deviceModel = deviceModelLabel().take(100)
        val uid = currentUidSafe().take(128)
        val trimmedStack = fullStack.take(MAX_STACK_LEN)

        val tempReport = CrashDiagnosticReport(
            id = docId,
            fileName = derivedFileName,
            lineNumber = lineNumber,
            className = rawClassName,
            methodName = methodName,
            locationLabel = locationLabel,
            rootExceptionType = rootType,
            rootExceptionMessage = rootMsg,
            topExceptionSummary = topSummary,
            threadName = threadName.take(64),
            featureName = feature.take(40),
            screenName = screenName.take(120),
            errorType = errorType.take(24),
            kaaranHindi = kaaranHindi,
            kyaFixKarnaHaiHindi = kyaFixHindi,
            stackTrace = trimmedStack,
            aiStudioFixPrompt = "",
            appVersion = appVersion,
            deviceModel = deviceModel,
            userId = uid,
            timestampMillis = now,
            resolved = false
        )
        return tempReport.copy(aiStudioFixPrompt = buildAiStudioFixPrompt(tempReport).take(MAX_PROMPT_LEN))
    }

    private fun classifyInHindi(
        rootType: String,
        rootMessage: String,
        topType: String,
        topMessage: String,
        locationLabel: String,
        fullStack: String
    ): Pair<String, String> {
        val combined = "$rootType $rootMessage $topType $topMessage".lowercase(Locale.US)
        val stackLower = fullStack.lowercase(Locale.US)
        return when {
            rootType.contains("NullPointerException", ignoreCase = true) ->
                "($locationLabel) पर किसी खाली (null) डेटा या ऑब्जेक्ट का उपयोग करने से ऐप क्रैश हो गया।" to
                    "$locationLabel पर null-check (`?.` या `?:`) लगाएँ और सुनिश्चित करें कि उपयोग से पहले मान खाली न हो।"

            rootType.contains("ClassNotFoundException", ignoreCase = true) ||
                rootType.contains("NoClassDefFoundError", ignoreCase = true) ->
                "ऐप को रनटाइम पर एक जरूरी क्लास नहीं मिली (${rootMessage.take(120)}) — अक्सर यह R8/ProGuard द्वारा क्लास हटा देने से होता है।" to
                    "`app/proguard-rules.pro` में इस क्लास/पैकेज के लिए `-keep` नियम जोड़ें और `android.enableR8.fullMode=false` चालू रखें।"

            rootType.contains("NoSuchMethodError", ignoreCase = true) ||
                rootType.contains("AbstractMethodError", ignoreCase = true) ||
                rootType.contains("IncompatibleClassChangeError", ignoreCase = true) ->
                "किसी लाइब्रेरी या मेथड का वर्ज़न मेल नहीं खा रहा है या R8 ने कंस्ट्रक्टर/मेथड बदल दिया है।" to
                    "`libs.versions.toml` / `build.gradle.kts` में लाइब्रेरी वर्ज़न जाँचें और `proguard-rules.pro` में संबंधित क्लास को `-keep` करें।"

            rootType.contains("OutOfMemoryError", ignoreCase = true) ->
                "मोबाइल की RAM भर गई (अक्सर बड़ी इमेज, Base64 फ़ोटो या वीडियो एक साथ लोड करने से)।" to
                    "$locationLabel पर इमेज का आकार छोटा (downsample) करें, Coil कैश का उपयोग करें और बड़े बिटमैप उपयोग के बाद रीसायकल करें।"

            rootType.contains("UninitializedPropertyAccessException", ignoreCase = true) ->
                "`lateinit` वेरिएबल को मान देने (initialize करने) से पहले ही उपयोग कर लिया गया।" to
                    "$locationLabel पर उपयोग से पहले वेरिएबल को initialize करें या `::var.isInitialized` जाँचें / nullable टाइप उपयोग करें।"

            rootType.contains("IndexOutOfBoundsException", ignoreCase = true) ||
                rootType.contains("StringIndexOutOfBoundsException", ignoreCase = true) ->
                "किसी लिस्ट या स्ट्रिंग में ऐसे नंबर (index) पर डेटा माँगा गया जो मौजूद ही नहीं है।" to
                    "$locationLabel पर `.getOrNull(index)` या `if (index in list.indices)` लगाकर सीमा जाँचें।"

            rootType.contains("ClassCastException", ignoreCase = true) ->
                "एक प्रकार के डेटा को जबरदस्ती दूसरे गलत प्रकार में बदला (cast) गया।" to
                    "$locationLabel पर `as` की जगह सुरक्षित `as?` का उपयोग करें और सही डेटा टाइप जाँचें।"

            rootType.contains("NumberFormatException", ignoreCase = true) ->
                "गलत टेक्स्ट या खाली स्ट्रिंग को नंबर (Int/Long/Double) में बदलने की कोशिश की गई।" to
                    "$locationLabel पर `.toInt()` की जगह `.toIntOrNull() ?: 0` का उपयोग करें।"

            rootType.contains("SecurityException", ignoreCase = true) ->
                "Android ने सुरक्षा/परमिशन (जैसे Camera, Location, Mic या Notification) के अभाव में यह कार्य रोक दिया।" to
                    "`AndroidManifest.xml` में परमिशन घोषित करें और उपयोग से पहले runtime permission माँगकर `SecurityException` हैंडल करें।"

            rootType.contains("ActivityNotFoundException", ignoreCase = true) ->
                "जिस स्क्रीन या बाहरी ऐप (Intent) को खोलने की कोशिश की गई वह इस फ़ोन में उपलब्ध नहीं है।" to
                    "$locationLabel पर `startActivity()` को `runCatching { ... }` में रखें और Intent भेजने से पहले उपलब्धता जाँचें।"

            rootType.contains("NetworkOnMainThreadException", ignoreCase = true) ->
                "इंटरनेट/नेटवर्क कॉल को सीधे Main (UI) थ्रेड पर चला दिया गया।" to
                    "$locationLabel के नेटवर्क कोड को `withContext(Dispatchers.IO) { ... }` में चलाएँ।"

            rootType.contains("BadTokenException", ignoreCase = true) ->
                "बंद हो चुकी या Destroy हो रही स्क्रीन (Activity) पर Dialog या Popup दिखाने की कोशिश हुई।" to
                    "Dialog दिखाने से पहले `if (!activity.isFinishing && !activity.isDestroyed)` जाँचें।"

            rootType.contains("ConcurrentModificationException", ignoreCase = true) ->
                "किसी लिस्ट पर लूप चलाते समय उसी लिस्ट में डेटा जोड़ा या हटाया गया।" to
                    "लूप चलाने से पहले लिस्ट की कॉपी (`.toList()`) लें या थ्रेड-सेफ कलेक्शन उपयोग करें।"

            combined.contains("firebase") && (combined.contains("not initialized") || combined.contains("default firebaseapp")) ->
                "Firebase शुरू (initialize) होने से पहले ही Firestore/Auth का उपयोग कर लिया गया।" to
                    "कॉल से पहले `SamajApplication.ensureFirebaseInitialized(context)` सुनिश्चित करें और `google-services.json` जाँचें।"

            combined.contains("permission_denied") || combined.contains("missing or insufficient permissions") ->
                "Firestore सुरक्षा नियमों (Security Rules) ने इस डेटा को पढ़ने या लिखने की अनुमति नहीं दी।" to
                    "`firestore.rules` में यूज़र UID/एडमिन अनुमति और सही कलेक्शन पथ जाँचकर नियम डिप्लॉय करें।"

            combined.contains("failed_precondition") && combined.contains("index") ->
                "इस Firestore क्वेरी के लिए जरूरी Composite Index अभी बना नहीं है।" to
                    "क्वेरी से मल्टी-फील्ड `orderBy/where` हटाकर Kotlin में फ़िल्टर/सॉर्ट करें या Firebase Console में Index बनाएँ।"

            combined.contains("grpc") || stackLower.contains("io.grpc") || stackLower.contains("okhttchannelprovider") ->
                "Firestore के नेटवर्क चैनल (gRPC) के लोड होने में समस्या आई (अक्सर R8/ProGuard से Provider हटने के कारण)।" to
                    "`app/proguard-rules.pro` में `-keep class io.grpc.** { *; }` और `gradle.properties` में `android.enableR8.fullMode=false` सुनिश्चित करें।"

            combined.contains("admob") || stackLower.contains("gms.ads") || combined.contains("application_id") ->
                "Google AdMob SDK या विज्ञापन ID लोड होने में त्रुटि आई।" to
                    "`strings.xml` में सही `admob_app_id` और Ad Unit IDs जाँचें और Ad लोड कोड को `try-catch` में रखें।"

            combined.contains("compose") || stackLower.contains("androidx.compose") && rootType.contains("IllegalStateException", ignoreCase = true) ->
                "Jetpack Compose स्क्रीन के स्टेट या लेआउट में अवैध स्थिति (IllegalStateException) आ गई।" to
                    "$locationLabel पर `LazyColumn`/`Pager` की unique `key`, `remember` और स्टेट अपडेट की जाँच करें।"

            combined.contains("serialization") || combined.contains("jsonsyntax") || combined.contains("deserializ") ->
                "Firestore या JSON डेटा को Kotlin मॉडल में बदलते समय फ़ील्ड प्रारूप मेल नहीं खाया।" to
                    "$locationLabel के डेटा मॉडल पर `@Keep`, `@IgnoreExtraProperties` और सभी फ़ील्ड पर डिफ़ॉल्ट मान रखें।"

            combined.contains("inflate") || rootType.contains("Resources\$NotFoundException", ignoreCase = true) ->
                "कोई लेआउट XML, Drawable या String संसाधन लोड नहीं हो सका।" to
                    "$locationLabel पर रेफरेंस किए गए `R.layout`/`R.drawable`/`R.string` संसाधन की मौजूदगी जाँचें।"

            else ->
                "$locationLabel पर '$rootType' त्रुटि के कारण ऐप रुक गया${if (rootMessage.isNotBlank()) ": ${rootMessage.take(180)}" else "।"}" to
                    "नीचे दिया गया 'Copy Fix Prompt for AI Studio' बटन दबाकर AI Studio में पेस्ट करें और $locationLabel को सुरक्षित हैंडलिंग (`try-catch`/null-check) से सुधारें।"
        }
    }

    fun buildAiStudioFixPrompt(report: CrashDiagnosticReport): String {
        val trimmedStack = report.stackTrace.trim().take(3600).ifBlank { "(No stack trace captured)" }
        val rootLine = if (report.rootExceptionMessage.isNotBlank()) {
            "${report.rootExceptionType}: ${report.rootExceptionMessage}"
        } else {
            report.rootExceptionType
        }
        return buildString {
            appendLine("Fix this ${report.errorType.lowercase(Locale.US).replace('_', ' ')} in com.aistudio.oadrajputsamaj.kxmzpq:")
            appendLine("- Exact File & Line: ${report.locationLabel}")
            if (report.className.isNotBlank()) {
                appendLine("- Class / Method: ${report.className}.${report.methodName}")
            }
            appendLine("- Root Cause (Caused by): $rootLine")
            appendLine("- Feature/Module: ${report.featureName}")
            appendLine("- Thread: ${report.threadName}")
            if (report.appVersion.isNotBlank()) appendLine("- App Version: ${report.appVersion}")
            if (report.deviceModel.isNotBlank()) appendLine("- Device: ${report.deviceModel}")
            appendLine("- Kaaran (Hindi): ${report.kaaranHindi}")
            appendLine("- Kya Fix Karna Hai: ${report.kyaFixKarnaHaiHindi}")
            appendLine()
            appendLine("Full Stack Trace:")
            appendLine(trimmedStack)
            appendLine()
            appendLine("Please fix the exact root cause at ${report.locationLabel} cleanly without breaking unrelated screens, and confirm the build compiles.")
        }
    }

    fun saveLastCrashReport(context: Context, report: CrashDiagnosticReport, markUnshown: Boolean = false) {
        if (isRobolectricEnvironment() || isTestHarnessReport(report)) return
        runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            val existingArr = runCatching {
                JSONArray(prefs.getString(KEY_LOCAL_CRASH_REPORTS_LIST, null) ?: "[]")
            }.getOrElse { JSONArray() }
            val nextArr = JSONArray()
            nextArr.put(report.toJson())
            for (i in 0 until existingArr.length()) {
                if (nextArr.length() >= MAX_LOCAL_CRASH_HISTORY) break
                val item = existingArr.optJSONObject(i) ?: continue
                if (item.optString("id") != report.id) {
                    nextArr.put(item)
                }
            }
            prefs.edit()
                .putString(KEY_LAST_STACK_TRACE, report.stackTrace)
                .putLong(KEY_LAST_CRASH_TIME, report.timestampMillis)
                .putString(KEY_LAST_CRASH_REPORT_JSON, report.toJson().toString())
                .putString(KEY_LOCAL_CRASH_REPORTS_LIST, nextArr.toString())
                .putBoolean(KEY_HAS_UNSHOWN_CRASH, false)
                .commit()
        }
    }

    /**
     * Always returns null so public/user screens never pop up technical crash diagnostics.
     * Super Admin reads all saved reports via [getLocalCrashReports] inside AdminCrashMonitorScreen.
     */
    fun getLastUnshownCrashReport(context: Context): CrashDiagnosticReport? = null

    fun getLocalCrashReports(context: Context): List<CrashDiagnosticReport> {
        return runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            val result = mutableListOf<CrashDiagnosticReport>()
            val seenIds = mutableSetOf<String>()
            val rawList = prefs.getString(KEY_LOCAL_CRASH_REPORTS_LIST, null)
            if (!rawList.isNullOrBlank()) {
                val arr = JSONArray(rawList)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val report = runCatching { CrashDiagnosticReport.fromJson(obj) }.getOrNull() ?: continue
                    if (isTestHarnessReport(report)) continue
                    if (report.id.isBlank() || seenIds.add(report.id)) {
                        result.add(report)
                    }
                }
            }
            val latest = getLastCrashReport(context)
            if (latest != null && !isTestHarnessReport(latest) && (latest.id.isBlank() || seenIds.add(latest.id))) {
                result.add(0, latest)
            }
            result.sortedByDescending { it.timestampMillis }
        }.getOrDefault(emptyList())
    }

    fun markLocalCrashReportResolved(context: Context, docId: String, resolved: Boolean) {
        if (docId.isBlank()) return
        runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            val rawList = prefs.getString(KEY_LOCAL_CRASH_REPORTS_LIST, null)
            if (!rawList.isNullOrBlank()) {
                val arr = JSONArray(rawList)
                val updated = JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    if (obj.optString("id") == docId) {
                        obj.put("resolved", resolved)
                    }
                    updated.put(obj)
                }
                prefs.edit().putString(KEY_LOCAL_CRASH_REPORTS_LIST, updated.toString()).apply()
            }
            val rawLatest = prefs.getString(KEY_LAST_CRASH_REPORT_JSON, null)
            if (!rawLatest.isNullOrBlank()) {
                val latestObj = JSONObject(rawLatest)
                if (latestObj.optString("id") == docId) {
                    latestObj.put("resolved", resolved)
                    prefs.edit().putString(KEY_LAST_CRASH_REPORT_JSON, latestObj.toString()).apply()
                }
            }
        }
    }

    fun getLastCrashReport(context: Context): CrashDiagnosticReport? {
        return runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_LAST_CRASH_REPORT_JSON, null) ?: return null
            CrashDiagnosticReport.fromJson(JSONObject(rawJson))
        }.getOrNull()
    }

    fun markLastCrashReportShown(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_HAS_UNSHOWN_CRASH, false).apply()
        }
    }

    fun parseCrashLogDocument(doc: DocumentSnapshot): CrashDiagnosticReport? {
        return runCatching {
            val fileName = doc.getString("fileName").orEmpty().ifBlank { "Unknown.kt" }
            val lineNum = (doc.getLong("lineNumber") ?: -1L).toInt()
            val fallbackLoc = if (lineNum > 0) "$fileName : $lineNum" else fileName
            CrashDiagnosticReport(
                id = doc.id,
                fileName = fileName,
                lineNumber = lineNum,
                className = doc.getString("className").orEmpty(),
                methodName = doc.getString("methodName").orEmpty(),
                locationLabel = doc.getString("locationLabel").orEmpty().ifBlank { fallbackLoc },
                rootExceptionType = doc.getString("rootExceptionType").orEmpty().ifBlank { "Exception" },
                rootExceptionMessage = doc.getString("rootExceptionMessage").orEmpty(),
                topExceptionSummary = doc.getString("topExceptionSummary").orEmpty(),
                threadName = doc.getString("threadName").orEmpty().ifBlank { "main" },
                featureName = doc.getString("featureName").orEmpty().ifBlank { "App" },
                screenName = doc.getString("screenName").orEmpty().ifBlank { "App" },
                errorType = doc.getString("errorType").orEmpty().ifBlank { "UNCAUGHT_CRASH" },
                kaaranHindi = doc.getString("kaaranHindi").orEmpty(),
                kyaFixKarnaHaiHindi = doc.getString("kyaFixKarnaHaiHindi").orEmpty(),
                stackTrace = doc.getString("stackTrace").orEmpty(),
                aiStudioFixPrompt = doc.getString("aiStudioFixPrompt").orEmpty(),
                appVersion = doc.getString("appVersion").orEmpty(),
                deviceModel = doc.getString("deviceModel").orEmpty(),
                userId = doc.getString("userId").orEmpty(),
                timestampMillis = doc.getLong("timestampMillis") ?: 0L,
                resolved = doc.getBoolean("resolved") ?: false
            )
        }.getOrNull()
    }

    private val VERSION_CODE_REGEX = Regex("\\((\\d+)\\)")

    /**
     * Extracts numeric versionCode from appVersion strings such as "1.0.41 (41)".
     */
    fun extractVersionCodeFromAppVersion(appVersion: String): Int? {
        if (appVersion.isBlank()) return null
        val parenMatch = VERSION_CODE_REGEX.find(appVersion)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (parenMatch != null) return parenMatch
        return appVersion.trim().toIntOrNull()
    }

    /**
     * स्थानीय कैश से पुराने संस्करणों (versionCode < currentVersionCode) के क्रैश रिपोर्ट्स को साफ़ करता है।
     */
    fun clearOldVersionReports(
        context: Context,
        currentVersionCode: Int = com.example.BuildConfig.VERSION_CODE
    ) {
        runCatching {
            val prefs = context.getSharedPreferences(REPORT_PREFS_NAME, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_LOCAL_CRASH_REPORTS_LIST, null)
            if (!rawJson.isNullOrBlank()) {
                val arr = JSONArray(rawJson)
                val filtered = JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i)
                    if (obj != null) {
                        val verStr = obj.optString("appVersion", "")
                        val parsedCode = extractVersionCodeFromAppVersion(verStr)
                        if (parsedCode == null || parsedCode >= currentVersionCode) {
                            filtered.put(obj)
                        }
                    }
                }
                prefs.edit().putString(KEY_LOCAL_CRASH_REPORTS_LIST, filtered.toString()).apply()
            }
        }
    }

    fun markCrashLogResolved(
        context: Context,
        docId: String,
        resolved: Boolean,
        collectionName: String = COLLECTION_CRASH_LOGS,
        onComplete: ((Result<Unit>) -> Unit)? = null
    ) {
        if (docId.isBlank()) {
            onComplete?.invoke(Result.failure(IllegalArgumentException("Blank crash log ID")))
            return
        }
        markLocalCrashReportResolved(context, docId, resolved)
        runCatching {
            val db = FirebaseSamajRepository.getFirestoreInstance(context)
            val payload = hashMapOf<String, Any>(
                "resolved" to resolved,
                "resolvedByUid" to currentUidSafe(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(collectionName).document(docId)
                .update(payload)
                .addOnSuccessListener { onComplete?.invoke(Result.success(Unit)) }
                .addOnFailureListener {
                    // Fallback to legacy collection when resolving older crash reports
                    val fallbackCollection = if (collectionName == COLLECTION_CRASH_LOGS) {
                        COLLECTION_LEGACY_CRASH_LOGS
                    } else {
                        COLLECTION_CRASH_LOGS
                    }
                    db.collection(fallbackCollection).document(docId)
                        .update(payload)
                        .addOnSuccessListener { onComplete?.invoke(Result.success(Unit)) }
                        .addOnFailureListener { err -> onComplete?.invoke(Result.failure(err)) }
                }
        }.onFailure { t ->
            onComplete?.invoke(Result.failure(t))
        }
    }

    fun logError(
        screenName: String,
        featureName: String? = null,
        message: String,
        throwable: Throwable? = null,
        errorType: String = "HANDLED"
    ) {
        if (isRobolectricEnvironment()) return
        runCatching {
            val ctx = appContextRef ?: return
            // Avoid infinite recursion if logging itself fails
            val combinedHint = "$screenName ${featureName.orEmpty()} $message"
            if (combinedHint.contains(COLLECTION_ERROR_LOGS, ignoreCase = true) ||
                combinedHint.contains(COLLECTION_CRASH_LOGS, ignoreCase = true) ||
                combinedHint.contains(COLLECTION_LEGACY_CRASH_LOGS, ignoreCase = true) ||
                combinedHint.contains("admin_config/app_control", ignoreCase = true)
            ) {
                return
            }

            val normalizedFeature = CrashMonitorHelper.normalizeFeatureName(featureName, screenName)
            val cleanScreen = screenName.trim().ifBlank { normalizedFeature }.take(120)
            val rawMessage = message.trim().ifBlank {
                throwable?.let { "${it.javaClass.simpleName}: ${it.message.orEmpty()}" } ?: "Unknown error"
            }.take(MAX_MESSAGE_LEN)
            val stackText = throwable?.let { formatStackTrace(it) }?.take(MAX_STACK_LEN).orEmpty()

            // Non-fatal No-Fill या अस्थायी नेटवर्क/DNS घटनाओं को क्रैश/बग काउंटर में न जोड़ें
            if (errorType.equals("HANDLED", ignoreCase = true)) {
                val lowerMsg = "$normalizedFeature $cleanScreen $rawMessage".lowercase(Locale.US)
                val isNonFatalNoFill = (lowerMsg.contains("ad") || lowerMsg.contains("interstitial") ||
                    lowerMsg.contains("banner") || lowerMsg.contains("native")) &&
                    (lowerMsg.contains("no fill") || lowerMsg.contains("no-fill") ||
                        lowerMsg.contains("loadaderror(3)") || lowerMsg.contains("code 3") || lowerMsg.contains("कोड 3"))
                val isTransientNetwork = lowerMsg.contains("unable to resolve host") ||
                    lowerMsg.contains("network is unreachable") ||
                    lowerMsg.contains("no address associated with hostname")
                if (isNonFatalNoFill || isTransientNetwork) {
                    Log.d(TAG, "Silent non-fatal skipped [$normalizedFeature]: $rawMessage")
                    return
                }
            }

            if (isTestHarnessNoise(
                    throwable = throwable,
                    message = "$cleanScreen $rawMessage",
                    stackTrace = stackText,
                    deviceModel = deviceModelLabel()
                )
            ) {
                return
            }

            val now = System.currentTimeMillis()
            if (!allowByRateLimit(normalizedFeature, cleanScreen, rawMessage, now)) {
                return
            }

            val uid = currentUidSafe()
            val entryJson = buildLegacyJsonEntry(
                screenName = cleanScreen,
                featureName = normalizedFeature,
                errorType = errorType.ifBlank { "HANDLED" },
                message = rawMessage,
                stackTrace = stackText,
                userId = uid
            )

            if (uid.isBlank() || !SamajApplication.ensureFirebaseInitialized(ctx)) {
                queuePendingLocally(ctx, KEY_PENDING_LOGS, entryJson)
                return
            }

            loggerScope.launch {
                try {
                    writeLegacyJsonToFirestoreNow(ctx, entryJson)
                } catch (t: Throwable) {
                    Log.w(TAG, "Firestore error log write skipped: ${t.message}")
                    queuePendingLocally(ctx, KEY_PENDING_LOGS, entryJson)
                }
            }
        }
    }

    fun flushPendingLogs() {
        if (isRobolectricEnvironment()) return
        val ctx = appContextRef ?: return
        if (!isFlushingPending.compareAndSet(false, true)) return

        loggerScope.launch {
            try {
                if (!SamajApplication.ensureFirebaseInitialized(ctx)) return@launch
                val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val uid = currentUidSafe()

                // 1. Flush structured crash logs to `app_crash_logs`
                val rawCrash = prefs.getString(KEY_PENDING_CRASH_LOGS, null)
                if (!rawCrash.isNullOrBlank()) {
                    val crashArr = runCatching { JSONArray(rawCrash) }.getOrNull()
                    if (crashArr != null && crashArr.length() > 0) {
                        prefs.edit().remove(KEY_PENDING_CRASH_LOGS).apply()
                        val limit = crashArr.length().coerceAtMost(MAX_PENDING_LOCAL)
                        for (i in 0 until limit) {
                            val obj = crashArr.optJSONObject(i) ?: continue
                            if (obj.optString("userId").isBlank() && uid.isNotBlank()) {
                                obj.put("userId", uid)
                            }
                            val report = CrashDiagnosticReport.fromJson(obj)
                            if (isTestHarnessReport(report)) continue
                            runCatching { writeCrashReportToFirestoreNow(ctx, report) }
                                .onFailure { Log.w(TAG, "Pending app_crash_logs flush failed: ${it.message}") }
                        }
                    }
                }

                // 2. Flush legacy error logs to `app_error_logs` (requires authenticated user)
                if (uid.isNotBlank()) {
                    val raw = prefs.getString(KEY_PENDING_LOGS, null)
                    if (!raw.isNullOrBlank()) {
                        val array = runCatching { JSONArray(raw) }.getOrNull()
                        if (array != null && array.length() > 0) {
                            prefs.edit().remove(KEY_PENDING_LOGS).apply()
                            val limit = array.length().coerceAtMost(MAX_PENDING_LOCAL)
                            for (i in 0 until limit) {
                                val obj = array.optJSONObject(i) ?: continue
                                if (isTestHarnessNoise(
                                        message = obj.optString("message"),
                                        stackTrace = obj.optString("stackTrace"),
                                        deviceModel = obj.optString("deviceModel")
                                    )
                                ) {
                                    continue
                                }
                                if (obj.optString("userId").isBlank()) obj.put("userId", uid)
                                runCatching { writeLegacyJsonToFirestoreNow(ctx, obj) }
                                    .onFailure { Log.w(TAG, "Pending app_error_logs flush failed: ${it.message}") }
                            }
                        }
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Pending crash flush error: ${t.message}")
            } finally {
                isFlushingPending.set(false)
            }
        }
    }

    /**
     * Checks remote cache-clear nonce from `admin_config/app_control`.
     */
    fun handleRemoteCacheClearIfNeeded(context: Context, remoteNonce: Long) {
        if (remoteNonce <= 0L) return
        val appCtx = context.applicationContext ?: context
        loggerScope.launch {
            runCatching {
                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val lastNonce = prefs.getLong(KEY_LAST_CACHE_CLEAR_NONCE, 0L)
                if (remoteNonce > lastNonce) {
                    SamajApplication.releaseMemoryCaches(appCtx, clearAds = true)
                    runCatching { Coil.imageLoader(appCtx).diskCache?.clear() }
                    prefs.edit().putLong(KEY_LAST_CACHE_CLEAR_NONCE, remoteNonce).apply()
                    Log.i(TAG, "Remote cache clear applied for nonce=$remoteNonce")
                }
            }.onFailure { t ->
                Log.w(TAG, "Remote cache clear warning: ${t.message}")
            }
        }
    }

    private fun allowByRateLimit(feature: String, screen: String, message: String, nowMs: Long): Boolean {
        if (sessionCount.get() >= MAX_LOGS_PER_SESSION) return false
        val sig = "$feature|$screen|${message.take(120)}"
        val lastSent = signatureLastSentMs[sig] ?: 0L
        if (nowMs - lastSent < PER_SIGNATURE_COOLDOWN_MS) return false

        val wStart = windowStartMs.get()
        if (nowMs - wStart >= WINDOW_DURATION_MS) {
            windowStartMs.set(nowMs)
            windowCount.set(0)
        }
        if (windowCount.incrementAndGet() > MAX_LOGS_PER_WINDOW) return false

        signatureLastSentMs[sig] = nowMs
        if (signatureLastSentMs.size > 100) signatureLastSentMs.clear()
        sessionCount.incrementAndGet()
        return true
    }

    private fun buildLegacyJsonEntry(
        screenName: String,
        featureName: String,
        errorType: String,
        message: String,
        stackTrace: String,
        userId: String
    ): JSONObject {
        val docId = "err_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
        return JSONObject().apply {
            put("id", docId)
            put("screenName", screenName.take(120))
            put("featureName", featureName.take(40))
            put("errorType", errorType.take(24))
            put("message", message.take(MAX_MESSAGE_LEN))
            put("stackTrace", stackTrace.take(MAX_STACK_LEN))
            put("appVersion", appVersionLabel().take(60))
            put("deviceModel", deviceModelLabel().take(100))
            put("userId", userId.take(128))
            put("timestampMillis", System.currentTimeMillis())
        }
    }

    private fun queuePendingLocally(context: Context, prefsKey: String, entry: JSONObject) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(prefsKey, null)
            val arr = if (!existing.isNullOrBlank()) {
                runCatching { JSONArray(existing) }.getOrElse { JSONArray() }
            } else {
                JSONArray()
            }
            val next = JSONArray()
            val startIdx = (arr.length() - (MAX_PENDING_LOCAL - 1)).coerceAtLeast(0)
            for (i in startIdx until arr.length()) {
                arr.optJSONObject(i)?.let { next.put(it) }
            }
            next.put(entry)
            prefs.edit().putString(prefsKey, next.toString()).commit()
        }
    }

    private fun writeCrashReportToFirestoreNow(context: Context, report: CrashDiagnosticReport) {
        if (isRobolectricEnvironment() || isTestHarnessReport(report)) return
        val docId = report.id.ifBlank { "crash_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}" }
        val data = hashMapOf<String, Any>(
            "id" to docId,
            "fileName" to report.fileName.take(120),
            "lineNumber" to report.lineNumber,
            "className" to report.className.take(200),
            "methodName" to report.methodName.take(120),
            "locationLabel" to report.locationLabel.take(160),
            "rootExceptionType" to report.rootExceptionType.take(120),
            "rootExceptionMessage" to report.rootExceptionMessage.take(MAX_MESSAGE_LEN),
            "topExceptionSummary" to report.topExceptionSummary.take(MAX_MESSAGE_LEN),
            "threadName" to report.threadName.take(64),
            "featureName" to report.featureName.take(40),
            "screenName" to report.screenName.take(120),
            "errorType" to report.errorType.take(24),
            "kaaranHindi" to report.kaaranHindi.take(600),
            "kyaFixKarnaHaiHindi" to report.kyaFixKarnaHaiHindi.take(600),
            "stackTrace" to report.stackTrace.take(MAX_STACK_LEN),
            "aiStudioFixPrompt" to report.aiStudioFixPrompt.take(MAX_PROMPT_LEN),
            "appVersion" to report.appVersion.ifBlank { appVersionLabel() }.take(60),
            "deviceModel" to report.deviceModel.ifBlank { deviceModelLabel() }.take(100),
            "userId" to report.userId.ifBlank { currentUidSafe() }.take(128),
            "timestampMillis" to if (report.timestampMillis > 0L) report.timestampMillis else System.currentTimeMillis(),
            "resolved" to report.resolved,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val db = FirebaseSamajRepository.getFirestoreInstance(context)
        db.collection(COLLECTION_CRASH_LOGS).document(docId).set(data)
    }

    private fun writeLegacyJsonToFirestoreNow(context: Context, obj: JSONObject) {
        if (isRobolectricEnvironment() || isTestHarnessNoise(
                message = obj.optString("message"),
                stackTrace = obj.optString("stackTrace"),
                deviceModel = obj.optString("deviceModel")
            )
        ) {
            return
        }
        val docId = obj.optString("id").ifBlank {
            "err_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
        }
        val data = hashMapOf<String, Any>(
            "screenName" to obj.optString("screenName", "App").take(120),
            "featureName" to obj.optString("featureName", "App").take(40),
            "errorType" to obj.optString("errorType", "HANDLED").take(24),
            "message" to obj.optString("message", "Unknown error").take(MAX_MESSAGE_LEN),
            "stackTrace" to obj.optString("stackTrace", "").take(MAX_STACK_LEN),
            "appVersion" to obj.optString("appVersion", appVersionLabel()).take(60),
            "deviceModel" to obj.optString("deviceModel", deviceModelLabel()).take(100),
            "userId" to obj.optString("userId", currentUidSafe()).take(128),
            "timestampMillis" to obj.optLong("timestampMillis", System.currentTimeMillis()),
            "resolved" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val db = FirebaseSamajRepository.getFirestoreInstance(context)
        db.collection(COLLECTION_ERROR_LOGS).document(docId).set(data)
    }

    private fun formatStackTrace(throwable: Throwable): String {
        return runCatching {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            sw.toString()
        }.getOrDefault(throwable.toString())
    }

    private fun currentUidSafe(): String =
        runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")
}
