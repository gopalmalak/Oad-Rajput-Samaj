package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * Custom Application class for Oad Rajput Samaj.
 * Ensures the default FirebaseApp is initialized safely at process startup
 * before any Activity, ViewModel, Google Sign-In, or Auth call executes.
 */
class SamajApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ensureFirebaseInitialized(this)
    }

    companion object {
        private const val TAG = "SamajApplication"
        private val initLock = Any()

        /**
         * Safely initializes the default [FirebaseApp] if not already initialized.
         * Returns `true` when at least one [FirebaseApp] instance is ready in this process.
         */
        fun ensureFirebaseInitialized(context: Context): Boolean {
            val appContext = context.applicationContext ?: context
            return try {
                if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    return true
                }
                synchronized(initLock) {
                    if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                        return true
                    }
                    val initialized = FirebaseApp.initializeApp(appContext)
                    val ready = initialized != null || FirebaseApp.getApps(appContext).isNotEmpty()
                    if (!ready) {
                        Log.e(
                            TAG,
                            "FirebaseApp.initializeApp returned null. Verify google-services.json resources are bundled for ${appContext.packageName}."
                        )
                    } else {
                        Log.i(TAG, "Default FirebaseApp initialized successfully for ${appContext.packageName}")
                    }
                    ready
                }
            } catch (t: Throwable) {
                Log.e(TAG, "FirebaseApp initialization error: ${t.message}", t)
                runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
            }
        }
    }
}
