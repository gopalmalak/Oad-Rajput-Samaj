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

import android.app.Activity
import android.os.Bundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Custom Application class for Oad Rajput Samaj.
 * - Ensures the default FirebaseApp is initialized safely at process startup
 *   using default google-services.json resources with a reliable manual
 *   FirebaseOptions fallback so Auth, Firestore, Storage, Realtime DB, and OTP
 *   never fail with "Default FirebaseApp is not initialized".
 * - Configures a memory-conscious Coil [ImageLoader] (bounded RAM/disk cache + RGB_565)
 *   and aggressively releases bitmap & media caches on [onTrimMemory] / [onLowMemory]
 *   and activity backgrounding to keep anonymous RSS, swap, and graphics memory low.
 */
class SamajApplication : Application(), ImageLoaderFactory {

    private var startedActivityCount = 0

    private val appIoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        try {
            ensureFirebaseInitialized(this)
        } catch (t: Throwable) {
            Log.w(TAG, "Safe Application Firebase init warning: ${t.message}")
        }
        runCatching {
            com.example.utils.CrashLogger.install(this)
        }.onFailure { t ->
            Log.w(TAG, "CrashLogger install warning: ${t.message}")
        }
        // Offload non-blocking startup work (Crashlytics, AdMob config, circuit breaker cleanup, remote listeners) off the Main thread with safe try-catch
        appIoScope.launch {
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

        // Automatic lifecycle-aware memory cleanup whenever all activities are stopped (backgrounded)
        runCatching {
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityStarted(activity: Activity) {
                    runCatching { startedActivityCount++ }
                }

                override fun onActivityStopped(activity: Activity) {
                    runCatching {
                        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
                        if (startedActivityCount == 0) {
                            trimAppMemoryCaches(clearAds = true)
                        }
                    }
                }

                override fun onActivityDestroyed(activity: Activity) {
                    runCatching { trimAppMemoryCaches(clearAds = false) }
                }

                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
                override fun onActivityResumed(activity: Activity) {}
                override fun onActivityPaused(activity: Activity) {}
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            })
        }.onFailure { t ->
            Log.w(TAG, "ActivityLifecycleCallbacks registration warning: ${t.message}")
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

        /**
         * Safely releases memory caches (Coil bitmap memory cache, video thumbnails, online music metadata)
         * across screen transitions, dialog closes, and tab switches.
         */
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

        /**
         * Safely initializes the default [FirebaseApp] if not already initialized.
         * Tries:
         * 1. Existing initialized [FirebaseApp]
         * 2. Standard `FirebaseApp.initializeApp(appContext)` (from google-services.json)
         * 3. Explicit `FirebaseOptions.fromResource(appContext)`
         * 4. Manual fallback `FirebaseOptions.Builder` from `firebase_fallback_config.xml`
         */
        fun ensureFirebaseInitialized(context: Context): Boolean {
            val appContext = context.applicationContext ?: context
            if (isDefaultAppReady(appContext)) {
                return true
            }
            return synchronized(initLock) {
                if (isDefaultAppReady(appContext)) {
                    return@synchronized true
                }

                // 1. Standard google-services.json resource initialization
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

                // 2. Explicit FirebaseOptions.fromResource fallback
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

                // 3. Manual FirebaseOptions fallback (ensures release builds work even if google-services plugin skipped resources)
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
