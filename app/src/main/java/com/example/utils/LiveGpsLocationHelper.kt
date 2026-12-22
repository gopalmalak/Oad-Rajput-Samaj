package com.example.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Live GPS helper built directly on Android's platform [LocationManager]
 * (avoids adding/uncommenting Play Services Location dependencies in Gradle).
 *
 * Guarantees:
 * - Never falls back to stale [LocationManager.getLastKnownLocation].
 * - Never returns hardcoded or `(0.0, 0.0)` coordinates.
 * - Uses [Location.distanceBetween] for exact geodesic distance in kilometres.
 */
object LiveGpsLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isGpsEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        }
    }

    fun openLocationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(intent) }
    }

    fun isValidNonZeroCoord(lat: Double?, lng: Double?): Boolean {
        if (lat == null || lng == null) return false
        if (!lat.isFinite() || !lng.isFinite()) return false
        if (lat == 0.0 && lng == 0.0) return false
        if (lat == 0.0 || lng == 0.0) return false
        return lat in -90.0..90.0 && lng in -180.0..180.0
    }

    /**
     * Calculates exact distance in kilometres using [Location.distanceBetween].
     * Returns `null` if either coordinate pair is missing, invalid, or `(0.0, 0.0)`.
     */
    fun distanceKmBetween(
        lat1: Double?,
        lng1: Double?,
        lat2: Double?,
        lng2: Double?
    ): Double? {
        if (!isValidNonZeroCoord(lat1, lng1) || !isValidNonZeroCoord(lat2, lng2)) return null
        val results = FloatArray(1)
        Location.distanceBetween(lat1!!, lng1!!, lat2!!, lng2!!, results)
        val meters = results[0]
        if (!meters.isFinite() || meters < 0f) return null
        return meters / 1000.0
    }

    fun formatDistanceKmHindi(distanceKm: Double): String {
        return when {
            distanceKm < 1.0 -> {
                val meters = (distanceKm * 1000.0).toInt().coerceAtLeast(10)
                "$meters मी दूर"
            }
            distanceKm < 10.0 -> "${"%.1f".format(distanceKm)} किमी दूर"
            else -> "${distanceKm.toInt()} किमी दूर"
        }
    }

    /**
     * Fetches a live GPS fix without using stale `getLastKnownLocation`.
     * Tries `getCurrentLocation` on API 30+ (high-accuracy GPS first, then Network),
     * and falls back to active `requestLocationUpdates` if null or on older Android versions.
     */
    suspend fun fetchLiveLocation(
        context: Context,
        timeoutMs: Long = 10_000L
    ): Result<Pair<Double, Double>> {
        if (!hasLocationPermission(context)) {
            return Result.failure(IllegalStateException("लोकेशन अनुमति आवश्यक है"))
        }
        if (!isGpsEnabled(context)) {
            return Result.failure(IllegalStateException("कृपया पहले मोबाइल का GPS चालू करें"))
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("लोकेशन सेवा उपलब्ध नहीं है"))

        val providers = buildList {
            if (hasFineLocationPermission(context) &&
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
            ) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            if (isEmpty() && runCatching { lm.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }

        if (providers.isEmpty()) {
            return Result.failure(IllegalStateException("कृपया मोबाइल में GPS (High Accuracy) चालू करें"))
        }

        // Step 1: API 30+ platform getCurrentLocation (fresh fix, never stale cache)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val gpsBudgetMs = (timeoutMs * 0.6).toLong().coerceAtLeast(3_500L)
            for (provider in providers) {
                val budget = if (provider == LocationManager.GPS_PROVIDER && providers.size > 1) {
                    gpsBudgetMs
                } else {
                    (timeoutMs * 0.5).toLong().coerceAtLeast(3_000L)
                }
                val loc = withTimeoutOrNull(budget) {
                    getCurrentLocationApi30(context, lm, provider)
                }
                if (loc != null && isValidNonZeroCoord(loc.latitude, loc.longitude)) {
                    return Result.success(loc.latitude to loc.longitude)
                }
            }
        }

        // Step 2: Active requestLocationUpdates fallback (API < 30 or when getCurrentLocation returned null)
        val fallbackLoc = withTimeoutOrNull(timeoutMs) {
            requestFreshLocationUpdate(lm, providers)
        }
        return if (fallbackLoc != null && isValidNonZeroCoord(fallbackLoc.latitude, fallbackLoc.longitude)) {
            Result.success(fallbackLoc.latitude to fallbackLoc.longitude)
        } else {
            Result.failure(
                IllegalStateException("लाइव GPS लोकेशन प्राप्त नहीं हो सकी। कृपया खुले स्थान पर पुनः प्रयास करें।")
            )
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocationApi30(
        context: Context,
        lm: LocationManager,
        provider: String
    ): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation {
                runCatching { signal.cancel() }
            }
            try {
                lm.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) {
                        cont.resume(location)
                    }
                }
            } catch (_: Exception) {
                if (cont.isActive) {
                    cont.resume(null)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocationUpdate(
        lm: LocationManager,
        providers: List<String>
    ): Location? = suspendCancellableCoroutine { cont ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (isValidNonZeroCoord(location.latitude, location.longitude) && cont.isActive) {
                    runCatching { lm.removeUpdates(this) }
                    cont.resume(location)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

            override fun onProviderEnabled(provider: String) {}

            override fun onProviderDisabled(provider: String) {}
        }

        cont.invokeOnCancellation {
            runCatching { lm.removeUpdates(listener) }
        }

        var registeredAny = false
        for (provider in providers) {
            try {
                lm.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
                registeredAny = true
            } catch (_: Exception) {
                // Ignore provider errors and continue to next provider
            }
        }

        if (!registeredAny && cont.isActive) {
            cont.resume(null)
        }
    }
}
