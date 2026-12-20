package com.example.utils

import android.content.Context
import android.os.Build
import android.util.Log
import coil.Coil
import com.example.BuildConfig
import com.example.SamajApplication
import com.example.data.FirebaseSamajRepository
import com.example.model.CrashMonitorHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.PrintWriter
import java.io.StringWriter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Lightweight global crash & handled error logger.
 * - Captures uncaught exceptions (chained cleanly with default OS handler) and handled feature errors.
 * - Rate-limits writes strictly (per-signature cooldown + global per-minute/session caps) so it never spams Firestore.
 * - Queues up to 5 compact errors locally in SharedPreferences when offline/unauthenticated and flushes after sign-in.
 * - Saves strictly to Firestore (default) collection `app_error_logs`.
 * - Handles remote cache-clear nonce sent by Super Admin via `admin_config/app_control`.
 */
object CrashLogger {

    private const val TAG = "CrashLogger"
    private const val COLLECTION_ERROR_LOGS = "app_error_logs"
    private const val PREFS_NAME = "samaj_crash_logger_prefs"
    private const val KEY_PENDING_LOGS = "pending_error_logs_json"
    private const val KEY_LAST_CACHE_CLEAR_NONCE = "last_applied_cache_clear_nonce"

    private const val MAX_MESSAGE_LEN = 900
    private const val MAX_STACK_LEN = 6000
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

    fun install(context: Context) {
        val appCtx = context.applicationContext ?: context
        appContextRef = appCtx
        if (!isInstalled.compareAndSet(false, true)) return

        runCatching {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            defaultHandler = previous
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    val stack = formatStackTrace(throwable)
                    val screen = inferScreenFromThrowable(throwable)
                    val feature = CrashMonitorHelper.normalizeFeatureName(null, "$screen ${throwable.message.orEmpty()}")
                    val message = "${throwable.javaClass.simpleName}: ${throwable.message.orEmpty()}".trim().take(MAX_MESSAGE_LEN)
                    val entryJson = buildJsonEntry(
                        screenName = screen,
                        featureName = feature,
                        errorType = "UNCAUGHT_CRASH",
                        message = message,
                        stackTrace = "[Thread: ${thread.name}]\n$stack".take(MAX_STACK_LEN),
                        userId = currentUidSafe()
                    )
                    // Persist synchronously first so the crash survives immediate process death
                    queuePendingLocally(appCtx, entryJson)
                    // Also fire best-effort immediate Firestore write if signed in
                    if (currentUidSafe().isNotBlank()) {
                        try {
                            writeJsonToFirestoreNow(appCtx, entryJson)
                            AppAnalyticsTracker.trackCrashEvent(appCtx)
                        } catch (_: Throwable) {
                            // Pending queue will flush on next app open
                        }
                    }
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

    fun logError(
        screenName: String,
        featureName: String? = null,
        message: String,
        throwable: Throwable? = null,
        errorType: String = "HANDLED"
    ) {
        runCatching {
            val ctx = appContextRef ?: return
            // Avoid infinite recursion if logging to app_error_logs itself fails
            val combinedHint = "$screenName ${featureName.orEmpty()} $message"
            if (combinedHint.contains(COLLECTION_ERROR_LOGS, ignoreCase = true) ||
                combinedHint.contains("admin_config/app_control", ignoreCase = true)
            ) {
                return
            }

            val normalizedFeature = CrashMonitorHelper.normalizeFeatureName(featureName, screenName)
            val cleanScreen = screenName.trim().ifBlank { normalizedFeature }.take(120)
            val rawMessage = message.trim().ifBlank {
                throwable?.let { "${it.javaClass.simpleName}: ${it.message.orEmpty()}" } ?: "Unknown error"
            }.take(MAX_MESSAGE_LEN)

            val now = System.currentTimeMillis()
            if (!allowByRateLimit(normalizedFeature, cleanScreen, rawMessage, now)) {
                return
            }

            val stackText = throwable?.let { formatStackTrace(it) }?.take(MAX_STACK_LEN).orEmpty()
            val uid = currentUidSafe()
            val entryJson = buildJsonEntry(
                screenName = cleanScreen,
                featureName = normalizedFeature,
                errorType = errorType.ifBlank { "HANDLED" },
                message = rawMessage,
                stackTrace = stackText,
                userId = uid
            )

            if (uid.isBlank() || !SamajApplication.ensureFirebaseInitialized(ctx)) {
                queuePendingLocally(ctx, entryJson)
                return
            }

            loggerScope.launch {
                try {
                    writeJsonToFirestoreNow(ctx, entryJson)
                } catch (t: Throwable) {
                    Log.w(TAG, "Firestore error log write skipped: ${t.message}")
                    queuePendingLocally(ctx, entryJson)
                }
            }
        }
    }

    fun flushPendingLogs() {
        val ctx = appContextRef ?: return
        if (currentUidSafe().isBlank()) return
        if (!isFlushingPending.compareAndSet(false, true)) return

        loggerScope.launch {
            try {
                if (!SamajApplication.ensureFirebaseInitialized(ctx)) return@launch
                val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val raw = prefs.getString(KEY_PENDING_LOGS, null) ?: return@launch
                val array = runCatching { JSONArray(raw) }.getOrNull() ?: return@launch
                if (array.length() == 0) return@launch

                // Clear first so partial failures don't endlessly loop
                prefs.edit().remove(KEY_PENDING_LOGS).apply()

                val uid = currentUidSafe()
                val limit = array.length().coerceAtMost(MAX_PENDING_LOCAL)
                for (i in 0 until limit) {
                    val obj = array.optJSONObject(i) ?: continue
                    if (obj.optString("userId").isBlank() && uid.isNotBlank()) {
                        obj.put("userId", uid)
                    }
                    runCatching { writeJsonToFirestoreNow(ctx, obj) }
                        .onFailure { Log.w(TAG, "Pending crash flush item failed: ${it.message}") }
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
     * When Super Admin triggers a cache clear, clears Coil memory/disk cache, video thumbnails,
     * music cache, and ad cache once on this device.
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
        if (signatureLastSentMs.size > 100) {
            signatureLastSentMs.clear()
        }
        sessionCount.incrementAndGet()
        return true
    }

    private fun buildJsonEntry(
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

    private fun queuePendingLocally(context: Context, entry: JSONObject) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(KEY_PENDING_LOGS, null)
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
            prefs.edit().putString(KEY_PENDING_LOGS, next.toString()).commit()
        }
    }

    private fun writeJsonToFirestoreNow(context: Context, obj: JSONObject) {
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

    private fun inferScreenFromThrowable(throwable: Throwable): String {
        val appFrame = throwable.stackTrace.firstOrNull { frame ->
            frame.className.startsWith("com.example.")
        } ?: return "App"
        return appFrame.className
            .substringAfterLast('.')
            .substringBefore('$')
            .take(80)
    }

    private fun currentUidSafe(): String =
        runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")
}
