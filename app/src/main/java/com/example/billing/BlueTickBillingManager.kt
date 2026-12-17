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
import com.example.model.BlueTickPlansCatalog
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
    val basePlanId: String = "",
    val offerToken: String = "",
    val formattedPrice: String,
    val productType: String,
    val title: String
)

data class BlueTickBillingSnapshot(
    val isConnected: Boolean = false,
    val isQueryingProducts: Boolean = false,
    val storeProductsById: Map<String, BlueTickBillingProductInfo> = emptyMap(),
    val statusMessage: String? = null
) {
    fun lookupStoreProduct(productId: String, basePlanId: String = ""): BlueTickBillingProductInfo? {
        val cleanProduct = productId.trim()
        val cleanBase = basePlanId.trim()
        if (cleanProduct.isBlank()) return null
        if (cleanBase.isNotBlank()) {
            storeProductsById[BlueTickPlansCatalog.catalogKey(cleanProduct, cleanBase)]?.let { return it }
        }
        return storeProductsById[cleanProduct]
    }
}

/**
 * Google Play Billing Library (v8.x) integration for Blue Tick subscriptions & plans.
 * Supports single subscription product (`blue_tick_membership`) with multiple Base Plans
 * (`plan-1-month`, `plan-6-months`, `plan-1-year`) as well as INAPP fallback, automatic
 * service reconnection, pending purchase restoration, and trusted post-purchase verification.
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

    private val rawProductDetailsById = java.util.concurrent.ConcurrentHashMap<String, ProductDetails>()
    @Volatile
    private var lastRequestedProductIds: List<String> = emptyList()

    private val billingClient: BillingClient? = runCatching {
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build()
            )
            .enableAutoServiceReconnection()
            .build()
    }.onFailure { t ->
        Log.w(TAG, "BillingClient creation warning (non-Play/restricted device): ${t.message}")
    }.getOrNull()

    fun connectAndQuery(productIds: List<String>) {
        val cleanIds = productIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        lastRequestedProductIds = cleanIds

        val client = billingClient
        if (client == null) {
            _snapshot.value = _snapshot.value.copy(
                isConnected = false,
                statusMessage = "गूगल प्ले बिलिंग इस डिवाइस पर उपलब्ध नहीं है।"
            )
            return
        }

        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (ready) {
            _snapshot.value = _snapshot.value.copy(isConnected = true)
            if (cleanIds.isNotEmpty()) {
                refreshProductsAndExistingPurchases(cleanIds)
            }
            return
        }

        try {
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    runCatching {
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
                    }.onFailure { t ->
                        Log.w(TAG, "onBillingSetupFinished warning: ${t.message}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    runCatching {
                        _snapshot.value = _snapshot.value.copy(isConnected = false)
                    }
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
            runCatching {
                if (productIds.isNotEmpty()) {
                    queryProductDetailsInternal(productIds)
                }
                restoreActivePurchasesInternal()
            }.onFailure { t ->
                Log.w(TAG, "refreshProductsAndExistingPurchases warning: ${t.message}")
                _snapshot.value = _snapshot.value.copy(isQueryingProducts = false)
            }
        }
    }

    private suspend fun queryProductDetailsInternal(productIds: List<String>) {
        val client = billingClient ?: return
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (!ready || productIds.isEmpty()) return
        _snapshot.value = _snapshot.value.copy(isQueryingProducts = true)

        val resolvedMap = mutableMapOf<String, BlueTickBillingProductInfo>()
        val resolvedSubsProductIds = mutableSetOf<String>()

        // 1. Query SUBS products first and index EVERY Base Plan offer by "productId:basePlanId"
        val subsDetails = queryDetailsForType(client, productIds, BillingClient.ProductType.SUBS)
        subsDetails.forEach { details ->
            rawProductDetailsById[details.productId] = details
            resolvedSubsProductIds += details.productId

            val offersByBasePlan = details.subscriptionOfferDetails
                .orEmpty()
                .groupBy { it.basePlanId.trim() }

            offersByBasePlan.forEach { (basePlanId, offers) ->
                // Prefer standard base-plan offer (offerId == null/blank) for canonical recurring price & token
                val selectedOffer = offers.firstOrNull { it.offerId.isNullOrBlank() } ?: offers.firstOrNull()
                if (selectedOffer != null) {
                    val phases = selectedOffer.pricingPhases.pricingPhaseList
                    val price = phases.lastOrNull()?.formattedPrice?.takeIf { it.isNotBlank() }
                        ?: phases.firstOrNull()?.formattedPrice.orEmpty()
                    val info = BlueTickBillingProductInfo(
                        productId = details.productId,
                        basePlanId = basePlanId,
                        offerToken = selectedOffer.offerToken,
                        formattedPrice = price,
                        productType = BillingClient.ProductType.SUBS,
                        title = details.name
                    )
                    resolvedMap[BlueTickPlansCatalog.catalogKey(details.productId, basePlanId)] = info
                    if (offersByBasePlan.size == 1) {
                        resolvedMap[details.productId] = info
                    }
                }
            }
        }

        // 2. Fallback to INAPP for any product IDs configured as one-time products in Play Console
        val remainingIds = productIds.filter { it !in resolvedSubsProductIds }
        if (remainingIds.isNotEmpty()) {
            val inAppDetails = queryDetailsForType(client, remainingIds, BillingClient.ProductType.INAPP)
            inAppDetails.forEach { details ->
                rawProductDetailsById[details.productId] = details
                val price = details.oneTimePurchaseOfferDetails?.formattedPrice.orEmpty()
                resolvedMap[details.productId] = BlueTickBillingProductInfo(
                    productId = details.productId,
                    basePlanId = "",
                    offerToken = "",
                    formattedPrice = price,
                    productType = BillingClient.ProductType.INAPP,
                    title = details.name
                )
            }
        }

        val currentSnapshot = _snapshot.value
        _snapshot.value = currentSnapshot.copy(
            isQueryingProducts = false,
            storeProductsById = currentSnapshot.storeProductsById + resolvedMap
        )
    }

    private suspend fun queryDetailsForType(
        client: BillingClient,
        productIds: List<String>,
        productType: String
    ): List<ProductDetails> = suspendCancellableCoroutine { cont ->
        try {
            val products = productIds.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build()
            }
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build()

            client.queryProductDetailsAsync(params) { billingResult, result ->
                if (cont.isActive) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        cont.resume(result.productDetailsList)
                    } else {
                        cont.resume(emptyList())
                    }
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "queryDetailsForType($productType) warning: ${t.message}")
            if (cont.isActive) {
                cont.resume(emptyList())
            }
        }
    }

    suspend fun launchPurchase(
        activity: Activity,
        plan: BlueTickPlan,
        userUid: String
    ): Result<Unit> {
        if (activity.isFinishing || activity.isDestroyed) {
            return Result.failure(IllegalStateException("पेमेंट स्क्रीन वर्तमान में उपलब्ध नहीं है।"))
        }
        if (!plan.isActive) {
            return Result.failure(IllegalStateException("यह प्लान वर्तमान में बंद (Inactive) है।"))
        }
        val productId = plan.googlePlayProductId.trim()
        if (productId.isBlank()) {
            return Result.failure(IllegalArgumentException("इस प्लान के लिए Google Play Product ID सेट नहीं है।"))
        }
        val targetBasePlanId = plan.resolvedGooglePlayBasePlanId

        val client = billingClient
        val ready = client != null && runCatching { client.isReady }.getOrDefault(false)
        if (client == null || !ready) {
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
            val allOffers = details.subscriptionOfferDetails.orEmpty()
            val selectedOffer = if (targetBasePlanId.isNotBlank()) {
                val matchingBaseOffers = allOffers.filter {
                    it.basePlanId.equals(targetBasePlanId, ignoreCase = true)
                }
                matchingBaseOffers.firstOrNull { it.offerId.isNullOrBlank() }
                    ?: matchingBaseOffers.firstOrNull()
            } else {
                allOffers.firstOrNull { it.offerId.isNullOrBlank() }
                    ?: allOffers.firstOrNull()
            }

            if (selectedOffer == null || selectedOffer.offerToken.isBlank()) {
                val missingLabel = targetBasePlanId.ifBlank { productId }
                return Result.failure(
                    IllegalStateException("Google Play पर बेस प्लान ($missingLabel) का ऑफ़र टोकन सक्रिय नहीं मिला।")
                )
            }
            pdParamsBuilder.setOfferToken(selectedOffer.offerToken)
        }

        val flowParamsBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(pdParamsBuilder.build()))

        if (userUid.isNotBlank()) {
            flowParamsBuilder.setObfuscatedAccountId(userUid.take(64))
        }
        val encodedProfile = listOf(plan.id.take(36), targetBasePlanId.take(26))
            .filter { it.isNotBlank() }
            .joinToString("|")
        if (encodedProfile.isNotBlank()) {
            flowParamsBuilder.setObfuscatedProfileId(encodedProfile.take(64))
        }

        val launchResult = try {
            withContext(Dispatchers.Main.immediate) {
                if (activity.isFinishing || activity.isDestroyed) {
                    null
                } else {
                    client.launchBillingFlow(activity, flowParamsBuilder.build())
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "launchBillingFlow exception: ${t.message}")
            return Result.failure(
                IllegalStateException("पेमेंट स्क्रीन खोलने में समस्या आई: ${t.message ?: "अज्ञात त्रुटि"}")
            )
        }

        if (launchResult == null) {
            return Result.failure(IllegalStateException("पेमेंट स्क्रीन बंद हो गई। कृपया पुनः प्रयास करें।"))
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
        runCatching {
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
                        runCatching { restoreActivePurchasesInternal() }
                    }
                }
                else -> {
                    onBillingStatusEvent(
                        "⚠️ गूगल प्ले भुगतान त्रुटि: ${billingResult.debugMessage.ifBlank { "कोड ${billingResult.responseCode}" }}"
                    )
                }
            }
        }.onFailure { t ->
            Log.w(TAG, "onPurchasesUpdated warning: ${t.message}")
        }
    }

    suspend fun acknowledgePurchase(purchaseToken: String): Result<Unit> {
        val client = billingClient
        val ready = client != null && runCatching { client.isReady }.getOrDefault(false)
        if (client == null || !ready || purchaseToken.isBlank()) {
            return Result.failure(IllegalStateException("BillingClient तैयार नहीं है।"))
        }
        return suspendCancellableCoroutine { cont ->
            try {
                val params = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchaseToken)
                    .build()
                client.acknowledgePurchase(params) { result ->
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
            } catch (t: Throwable) {
                Log.w(TAG, "acknowledgePurchase exception: ${t.message}")
                if (cont.isActive) {
                    cont.resume(Result.failure(t))
                }
            }
        }
    }

    private suspend fun restoreActivePurchasesInternal() {
        val client = billingClient ?: return
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (!ready) return
        val subsPurchases = queryPurchasesForType(client, BillingClient.ProductType.SUBS)
        val inAppPurchases = queryPurchasesForType(client, BillingClient.ProductType.INAPP)
        (subsPurchases + inAppPurchases)
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                runCatching { onPurchaseReadyForVerification(purchase) }
            }
    }

    private suspend fun queryPurchasesForType(client: BillingClient, productType: String): List<Purchase> =
        suspendCancellableCoroutine { cont ->
            try {
                val params = QueryPurchasesParams.newBuilder()
                    .setProductType(productType)
                    .build()
                client.queryPurchasesAsync(params) { billingResult, list ->
                    if (cont.isActive) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            cont.resume(list)
                        } else {
                            cont.resume(emptyList())
                        }
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "queryPurchasesForType($productType) warning: ${t.message}")
                if (cont.isActive) {
                    cont.resume(emptyList())
                }
            }
        }

    fun release() {
        runCatching { scope.cancel() }
        runCatching {
            val client = billingClient
            if (client != null && client.isReady) {
                client.endConnection()
            }
        }
    }
}
