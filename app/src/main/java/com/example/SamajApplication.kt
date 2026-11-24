package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

/**
 * Custom Application class for Oad Rajput Samaj.
 * Ensures the default FirebaseApp is initialized safely at process startup
 * using default google-services.json resources with a reliable manual
 * FirebaseOptions fallback so Auth, Firestore, Storage, Realtime DB, and OTP
 * never fail with "Default FirebaseApp is not initialized".
 */
class SamajApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        try {
            ensureFirebaseInitialized(this)
        } catch (t: Throwable) {
            Log.w(TAG, "Safe Application Firebase init warning: ${t.message}")
        }
        runCatching {
            com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
                .setCrashlyticsCollectionEnabled(true)
        }.onFailure { t ->
            Log.w(TAG, "Crashlytics init skipped safely: ${t.message}")
        }
    }

    companion object {
        private const val TAG = "SamajApplication"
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
