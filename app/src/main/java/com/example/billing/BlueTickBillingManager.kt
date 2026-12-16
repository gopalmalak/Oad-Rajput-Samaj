package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.model.BlueTickPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class BlueTickBillingProductInfo(
    val productId: String,
    val formattedPrice: String,
    val productType: String,
    val title: String
)

data class BlueTickBillingSnapshot(
    val isConnected: Boolean = false,
    val isQueryingProducts: Boolean = false,
    val storeProductsById: Map<String, BlueTickBillingProductInfo> = emptyMap(),
    val statusMessage: String? = null
)

/**
 * Google Play Billing Library (v8.x) integration for Blue Tick subscriptions & plans.
 * Supports SUBS (recurring/prepaid subscriptions) with INAPP fallback, automatic service
 * reconnection, pending purchase restoration, and trusted post-purchase acknowledgement.
 */
class BlueTickBillingManager(
    context: Context,
    private val onPurchaseReadyForVerification: (Purchase) -> Unit,
    private val onBillingStatusEvent: (String) -> Unit = {}
) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "BlueTickBilling"
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _snapshot = MutableStateFlow(BlueTickBillingSnapshot())
    val snapshot: StateFlow<BlueTickBillingSnapshot> = _snapshot.asStateFlow()

    private val rawProductDetailsById = mutableMapOf<String, ProductDetails>()
    private var lastRequestedProductIds: List<String> = emptyList()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun connectAndQuery(productIds: List<String>) {
        val cleanIds = productIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        lastRequestedProductIds = cleanIds

        if (billingClient.isReady) {
            _snapshot.value = _snapshot.value.copy(isConnected = true)
            if (cleanIds.isNotEmpty()) {
                refreshProductsAndExistingPurchases(cleanIds)
            }
            return
        }

        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _snapshot.value = _snapshot.value.copy(
                            isConnected = true,
                            statusMessage = null
                        )
                        refreshProductsAndExistingPurchases(lastRequestedProductIds)
                    } else {
                        _snapshot.value = _snapshot.value.copy(
                            isConnected = false,
                            statusMessage = "गूगल प्ले बिलिंग उपलब्ध नहीं है (${billingResult.debugMessage.ifBlank { "कोड ${billingResult.responseCode}" }})।"
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _snapshot.value = _snapshot.value.copy(isConnected = false)
                }
            })
        } catch (t: Throwable) {
            Log.w(TAG, "Billing startConnection warning: ${t.message}")
            _snapshot.value = _snapshot.value.copy(
                isConnected = false,
                statusMessage = "गूगल प्ले बिलिंग इस डिवाइस पर उपलब्ध नहीं है।"
            )
        }
    }

    private fun refreshProductsAndExistingPurchases(productIds: List<String>) {
        scope.launch {
            if (productIds.isNotEmpty()) {
                queryProductDetailsInternal(productIds)
            }
            restoreActivePurchasesInternal()
        }
    }

    private suspend fun queryProductDetailsInternal(productIds: List<String>) {
        if (!billingClient.isReady || productIds.isEmpty()) return
        _snapshot.value = _snapshot.value.copy(isQueryingProducts = true)

        val resolvedMap = mutableMapOf<String, BlueTickBillingProductInfo>()
        // 1. Query SUBS products first
        val subsDetails = queryDetailsForType(productIds, BillingClient.ProductType.SUBS)
        subsDetails.forEach { details ->
            rawProductDetailsById[details.productId] = details
            val price = details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
                .orEmpty()
            resolvedMap[details.productId] = BlueTickBillingProductInfo(
                productId = details.productId,
                formattedPrice = price,
                productType = BillingClient.ProductType.SUBS,
                title = details.name
            )
        }

        // 2. Fallback to INAPP for any product IDs configured as one-time products in Play Console
        val remainingIds = productIds.filter { it !in resolvedMap.keys }
        if (remainingIds.isNotEmpty()) {
            val inAppDetails = queryDetailsForType(remainingIds, BillingClient.ProductType.INAPP)
            inAppDetails.forEach { details ->
                rawProductDetailsById[details.productId] = details
                val price = details.oneTimePurchaseOfferDetails?.formattedPrice.orEmpty()
                resolvedMap[details.productId] = BlueTickBillingProductInfo(
                    productId = details.productId,
                    formattedPrice = price,
                    productType = BillingClient.ProductType.INAPP,
                    title = details.name
                )
            }
        }

        _snapshot.value = _snapshot.value.copy(
            isQueryingProducts = false,
            storeProductsById = resolvedMap
        )
    }

    private suspend fun queryDetailsForType(
        productIds: List<String>,
        productType: String
    ): List<ProductDetails> = suspendCancellableCoroutine { cont ->
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (cont.isActive) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    cont.resume(result.productDetailsList)
                } else {
                    cont.resume(emptyList())
                }
            }
        }
    }

    suspend fun launchPurchase(
        activity: Activity,
        plan: BlueTickPlan,
        userUid: String
    ): Result<Unit> {
        if (!plan.isActive) {
            return Result.failure(IllegalStateException("यह प्लान वर्तमान में बंद (Inactive) है।"))
        }
        val productId = plan.googlePlayProductId.trim()
        if (productId.isBlank()) {
            return Result.failure(IllegalArgumentException("इस प्लान के लिए Google Play Product ID सेट नहीं है।"))
        }

        if (!billingClient.isReady) {
            connectAndQuery(listOf(productId))
            return Result.failure(
                IllegalStateException("गूगल प्ले बिलिंग से कनेक्ट नहीं हो सका। कृपया Play Store लॉगिन व इंटरनेट जाँचें।")
            )
        }

        var details = rawProductDetailsById[productId]
        if (details == null) {
            queryProductDetailsInternal(listOf(productId))
            details = rawProductDetailsById[productId]
        }

        if (details == null) {
            return Result.failure(
                IllegalStateException("Google Play Console पर प्रोडक्ट ($productId) सक्रिय नहीं मिला।")
            )
        }

        val pdParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                return Result.failure(
                    IllegalStateException("इस सब्सक्रिप्शन प्लान का Play Store ऑफ़र टोकन उपलब्ध नहीं है।")
                )
            }
            pdParamsBuilder.setOfferToken(offerToken)
        }

        val flowParamsBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(pdParamsBuilder.build()))

        if (userUid.isNotBlank()) {
            flowParamsBuilder.setObfuscatedAccountId(userUid.take(64))
            flowParamsBuilder.setObfuscatedProfileId(plan.id.take(64))
        }

        val launchResult = withContext(Dispatchers.Main.immediate) {
            billingClient.launchBillingFlow(activity, flowParamsBuilder.build())
        }

        return if (launchResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Result.success(Unit)
        } else {
            Result.failure(
                IllegalStateException(
                    "पेमेंट शुरू नहीं हो सका: ${launchResult.debugMessage.ifBlank { "कोड ${launchResult.responseCode}" }}"
                )
            )
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases.orEmpty().forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> {
                            onPurchaseReadyForVerification(purchase)
                        }
                        Purchase.PurchaseState.PENDING -> {
                            onBillingStatusEvent(
                                "⏳ भुगतान पेंडिंग है। Play Store द्वारा कन्फर्म होते ही ब्लू टिक सक्रिय हो जाएगा।"
                            )
                        }
                        else -> Unit
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onBillingStatusEvent("ℹ️ भुगतान रद्द किया गया। आप बिना प्लान के भी ऐप का पूरा उपयोग जारी रख सकते हैं।")
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch {
                    restoreActivePurchasesInternal()
                }
            }
            else -> {
                onBillingStatusEvent(
                    "⚠️ गूगल प्ले भुगतान त्रुटि: ${billingResult.debugMessage.ifBlank { "कोड ${billingResult.responseCode}" }}"
                )
            }
        }
    }

    suspend fun acknowledgePurchase(purchaseToken: String): Result<Unit> {
        if (!billingClient.isReady || purchaseToken.isBlank()) {
            return Result.failure(IllegalStateException("BillingClient तैयार नहीं है।"))
        }
        return suspendCancellableCoroutine { cont ->
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { result ->
                if (cont.isActive) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        cont.resume(Result.success(Unit))
                    } else {
                        cont.resume(
                            Result.failure(
                                IllegalStateException("Acknowledge failed: ${result.debugMessage}")
                            )
                        )
                    }
                }
            }
        }
    }

    private suspend fun restoreActivePurchasesInternal() {
        if (!billingClient.isReady) return
        val subsPurchases = queryPurchasesForType(BillingClient.ProductType.SUBS)
        val inAppPurchases = queryPurchasesForType(BillingClient.ProductType.INAPP)
        (subsPurchases + inAppPurchases)
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                onPurchaseReadyForVerification(purchase)
            }
    }

    private suspend fun queryPurchasesForType(productType: String): List<Purchase> =
        suspendCancellableCoroutine { cont ->
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(productType)
                .build()
            billingClient.queryPurchasesAsync(params) { billingResult, list ->
                if (cont.isActive) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        cont.resume(list)
                    } else {
                        cont.resume(emptyList())
                    }
                }
            }
        }

    fun release() {
        scope.cancel()
        runCatching {
            if (billingClient.isReady) {
                billingClient.endConnection()
            }
        }
    }
}
