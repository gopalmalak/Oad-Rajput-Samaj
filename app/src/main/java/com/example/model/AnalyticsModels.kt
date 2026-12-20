package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppHealthStatus(val labelHindi: String, val labelEnglish: String) {
    HEALTHY("स्वस्थ (Healthy)", "Healthy"),
    WARNING("चेतावनी (Warning)", "Warning"),
    CRITICAL("गंभीर (Critical)", "Critical")
}

@Keep
@IgnoreExtraProperties
data class DailyAnalyticsEntry(
    val dateKey: String = "",
    val activeUsers: Long = 0L,
    val bannerImpressions: Long = 0L,
    val interstitialImpressions: Long = 0L,
    val nativeImpressions: Long = 0L,
    val newSignups: Long = 0L,
    val crashCount: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RevenueLogEntry(
    val id: String = "",
    val planId: String = "",
    val planName: String = "",
    val amountInr: Double = 0.0,
    val uid: String = "",
    val orderId: String = "",
    val timestampMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AnalyticsManualRecord(
    val playStoreTotalInstalls: Long = 0L,
    val actualAdMobPayoutInr: Double = 0.0,
    val bannerEcpmInr: Double = 18.0,
    val interstitialEcpmInr: Double = 120.0,
    val nativeEcpmInr: Double = 45.0,
    val notesHindi: String = "",
    val lastUpdatedAtMillis: Long = 0L
) {
    fun estimatedBannerEarningsInr(impressions: Long): Double =
        (impressions.coerceAtLeast(0L) / 1000.0) * bannerEcpmInr.coerceAtLeast(0.0)

    fun estimatedInterstitialEarningsInr(impressions: Long): Double =
        (impressions.coerceAtLeast(0L) / 1000.0) * interstitialEcpmInr.coerceAtLeast(0.0)

    fun estimatedNativeEarningsInr(impressions: Long): Double =
        (impressions.coerceAtLeast(0L) / 1000.0) * nativeEcpmInr.coerceAtLeast(0.0)

    fun estimatedTotalAdEarningsInr(
        bannerImpressions: Long,
        interstitialImpressions: Long,
        nativeImpressions: Long
    ): Double =
        estimatedBannerEarningsInr(bannerImpressions) +
            estimatedInterstitialEarningsInr(interstitialImpressions) +
            estimatedNativeEarningsInr(nativeImpressions)
}

data class PlanRevenueBreakdown(
    val tierLabel: String,
    val count: Int,
    val totalInr: Double
)

data class AppHealthRevenueSnapshot(
    val totalRegisteredUsers: Long = 0L,
    val dailyActiveUsers: Long = 0L,
    val weeklyActiveUsers: Long = 0L,
    val totalActiveSessionsSum: Long = 0L,
    val totalNewSignups: Long = 0L,
    val totalCrashCount: Long = 0L,
    val crashFreeRatioPercent: Double = 100.0,
    val healthStatus: AppHealthStatus = AppHealthStatus.HEALTHY,
    val activeBlueTickSubscribers: Long = 0L,
    val totalBlueTickRevenueInr: Double = 0.0,
    val revenueBreakdownByPlan: List<PlanRevenueBreakdown> = listOf(
        PlanRevenueBreakdown("₹49", 0, 0.0),
        PlanRevenueBreakdown("₹499", 0, 0.0),
        PlanRevenueBreakdown("₹999", 0, 0.0)
    ),
    val recentRevenueLogs: List<RevenueLogEntry> = emptyList(),
    val bannerImpressions: Long = 0L,
    val interstitialImpressions: Long = 0L,
    val nativeImpressions: Long = 0L,
    val dailyTrend: List<DailyAnalyticsEntry> = emptyList(),
    val manualRecord: AnalyticsManualRecord = AnalyticsManualRecord(),
    val lastRefreshedAtMillis: Long = 0L,
    val partialWarning: String? = null
)
