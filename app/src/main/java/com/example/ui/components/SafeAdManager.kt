package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Safe AdMob Manager for Oad Rajput Samaj.
 * - Initializes MobileAds once off the critical startup path with AtomicBoolean & try/catch.
 * - Preloads InterstitialAd safely with limited retries (max 3 attempts).
 * - Exposes showInterstitialAfterReelUpload with guaranteed single-invocation onComplete callback.
 */
object SafeAdManager {
    private const val TAG = "SafeAdManager"
    private const val MAX_RETRY_ATTEMPTS = 3

    private val isInitialized = AtomicBoolean(false)
    private val isLoading = AtomicBoolean(false)
    private val retryCount = AtomicInteger(0)

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var cachedInterstitialAd: InterstitialAd? = null

    private val appSessionStartMs: Long = System.currentTimeMillis()

    @Volatile
    private var lastInterstitialShownAtMs: Long = 0L

    @Volatile
    var isBioDataGateBlocked: Boolean = false

    /**
     * Initializes MobileAds once off the critical startup path safely.
     */
    fun initializeSdk(context: Context) {
        if (!AdConfig.ADS_ENABLED) return
        if (!isInitialized.compareAndSet(false, true)) return

        val appContext = context.applicationContext ?: context
        mainHandler.post {
            try {
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "MobileAds initialized successfully: $status")
                    preloadInterstitial(appContext)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "MobileAds initialization warning: ${t.message}")
                isInitialized.set(false)
            }
        }
    }

    /**
     * Preloads InterstitialAd safely with limited retries (max 3) and no infinite loops.
     */
    fun preloadInterstitial(context: Context) {
        if (!AdConfig.ADS_ENABLED) return
        val appContext = context.applicationContext ?: return
        val adUnitId = AdConfig.getInterstitialAdUnitId()
        if (!AdConfig.isValidAdUnitId(adUnitId)) return

        if (cachedInterstitialAd != null || !isLoading.compareAndSet(false, true)) {
            return
        }

        mainHandler.post {
            try {
                val adRequest = AdRequest.Builder().build()
                InterstitialAd.load(
                    appContext,
                    adUnitId,
                    adRequest,
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(interstitialAd: InterstitialAd) {
                            cachedInterstitialAd = interstitialAd
                            isLoading.set(false)
                            retryCount.set(0)
                            Log.d(TAG, "Interstitial ad loaded successfully.")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            cachedInterstitialAd = null
                            isLoading.set(false)
                            Log.w(TAG, "Interstitial failed to load (code=${loadAdError.code}): ${loadAdError.message}")

                            val attempts = retryCount.incrementAndGet()
                            if (attempts <= MAX_RETRY_ATTEMPTS) {
                                val backoffDelayMs = (1L shl attempts) * 2000L // 4s, 8s, 16s
                                mainHandler.postDelayed({
                                    preloadInterstitial(appContext)
                                }, backoffDelayMs)
                            } else {
                                Log.w(TAG, "Max interstitial load retry attempts ($MAX_RETRY_ATTEMPTS) reached.")
                            }
                        }
                    }
                )
            } catch (t: Throwable) {
                cachedInterstitialAd = null
                isLoading.set(false)
                Log.w(TAG, "Interstitial load exception: ${t.message}")
            }
        }
    }

    /**
     * Shows interstitial ad after reel upload if ready; otherwise or on close/error,
     * ensures [onComplete] runs exactly once via AtomicBoolean. Non-blocking when offline.
     */
    fun showInterstitialAfterReelUpload(activity: Activity?, onComplete: () -> Unit) {
        val completedFlag = AtomicBoolean(false)
        val triggerCompleteOnce = {
            if (completedFlag.compareAndSet(false, true)) {
                runCatching { onComplete() }
            }
        }

        if (!AdConfig.ADS_ENABLED || !AdConfig.SHOW_INTERSTITIAL_AFTER_REEL_UPLOAD || isBioDataGateBlocked) {
            triggerCompleteOnce()
            return
        }

        val ad = cachedInterstitialAd
        cachedInterstitialAd = null // Consume ad instance

        if (activity == null || activity.isFinishing || activity.isDestroyed || ad == null) {
            triggerCompleteOnce()
            if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                preloadInterstitial(activity.applicationContext)
            }
            return
        }

        val appContext = activity.applicationContext
        try {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }
            }
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial show exception: ${t.message}")
            triggerCompleteOnce()
            preloadInterstitial(appContext)
        }
    }

    /**
     * Tries to show an interstitial ad on app transition if policy cooldown and initial grace period have passed,
     * excluding Login/OTP, Super Admin, and Blue Tick checkout flows.
     * Ensures [onComplete] runs exactly once via AtomicBoolean.
     */
    fun tryShowInterstitialOnTransition(activity: Activity?, source: String, onComplete: () -> Unit) {
        val completedFlag = AtomicBoolean(false)
        val triggerCompleteOnce = {
            if (completedFlag.compareAndSet(false, true)) {
                runCatching { onComplete() }
            }
        }

        if (!AdConfig.ADS_ENABLED || isBioDataGateBlocked) {
            triggerCompleteOnce()
            return
        }

        val lowerSource = source.lowercase()
        if (lowerSource.contains("login") ||
            lowerSource.contains("otp") ||
            lowerSource.contains("admin") ||
            lowerSource.contains("super") ||
            lowerSource.contains("bluetick") ||
            lowerSource.contains("checkout") ||
            lowerSource.contains("subscribe") ||
            lowerSource.contains("payment") ||
            lowerSource.contains("biodata") ||
            lowerSource.contains("gate") ||
            lowerSource.contains("onboarding")) {
            triggerCompleteOnce()
            return
        }

        val now = System.currentTimeMillis()
        if (now - appSessionStartMs < AdConfig.INITIAL_AD_GRACE_MS) {
            triggerCompleteOnce()
            return
        }

        if (now - lastInterstitialShownAtMs < AdConfig.INTERSTITIAL_COOLDOWN_MS) {
            triggerCompleteOnce()
            return
        }

        val ad = cachedInterstitialAd
        cachedInterstitialAd = null // Consume ad instance

        if (activity == null || activity.isFinishing || activity.isDestroyed || ad == null) {
            triggerCompleteOnce()
            if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                preloadInterstitial(activity.applicationContext)
            }
            return
        }

        val appContext = activity.applicationContext
        try {
            lastInterstitialShownAtMs = System.currentTimeMillis()
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Interstitial failed to show on transition: ${adError.message}")
                    triggerCompleteOnce()
                    preloadInterstitial(appContext)
                }
            }
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial show exception on transition: ${t.message}")
            triggerCompleteOnce()
            preloadInterstitial(appContext)
        }
    }
}
