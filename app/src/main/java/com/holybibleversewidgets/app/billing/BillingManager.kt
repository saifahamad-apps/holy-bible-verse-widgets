package com.holybibleversewidgets.app.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Google Play Billing for the optional Tip button.
 *
 * Tips are CONSUMABLE in-app products: after a successful purchase the
 * purchase is acknowledged and consumed, so the user can tip again any
 * time. The dialog tiers are fixed amounts; a custom amount is charged
 * at the largest tier that does not exceed it (never more than typed).
 *
 * PLAY CONSOLE SETUP (must be done by the app owner before tips work):
 *  1. In Play Console, create four consumable in-app products with these
 *     EXACT product IDs and prices:
 *       tip_1  -> $1  ("Kind Word")
 *       tip_3  -> $3  ("Daily Blessing")
 *       tip_5  -> $5  ("Generous Heart")
 *       tip_10 -> $10 ("Sanctuary Patron")
 *  2. Publish the app to at least the internal testing track and add
 *     license testers — product details are only queryable once the app
 *     is published to a track and the products are active.
 *  3. Until then the dialog shows a graceful "tips will be available
 *     once the app is live on Google Play" note and never crashes.
 *
 * No INTERNET permission is needed: Billing talks to Google Play
 * services on the device, not to the network directly.
 */
class BillingManager private constructor(context: Context) {

    companion object {
        private const val TAG = "BillingManager"

        /** Fixed tip tiers in USD — must match the dialog and Play Console. */
        val TIP_AMOUNTS = listOf(1, 3, 5, 10)

        fun productIdForAmount(amountUsd: Int): String =
            "tip_" + (TIP_AMOUNTS.filter { it <= amountUsd }.maxOrNull() ?: TIP_AMOUNTS.first())

        fun amountForProductId(productId: String): Int? =
            productId.removePrefix("tip_").toIntOrNull()?.takeIf { it in TIP_AMOUNTS }

        @Volatile
        private var instance: BillingManager? = null

        fun getInstance(context: Context): BillingManager =
            instance ?: synchronized(this) {
                instance ?: BillingManager(context.applicationContext).also { instance = it }
            }
    }

    /** One-shot outcome of a tip purchase launched from the dialog. */
    sealed class TipResult {
        data class Success(val amount: Int) : TipResult()
        data class Failed(val message: String) : TipResult()
        data object Canceled : TipResult()
    }

    enum class BillingStatus { LOADING, READY, UNAVAILABLE, ERROR }

    data class BillingUiState(
        val status: BillingStatus = BillingStatus.LOADING,
        val availableProductIds: Set<String> = emptySet(),
        val message: String? = null,
        val lastResult: TipResult? = null
    )

    private val appContext: Context = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private var billingClient: BillingClient? = null
    private var connecting = false
    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        onPurchasesUpdated(result, purchases)
    }

    /** Connect (if needed) and fetch the tip product details. Safe to call repeatedly. */
    fun ensureConnected() {
        val client = billingClient
        if (client != null && client.isReady) {
            queryProductDetails()
            return
        }
        if (connecting) return
        connecting = true
        _state.value = _state.value.copy(status = BillingStatus.LOADING, message = null)
        val newClient = BillingClient.newBuilder(appContext)
            .setListener(purchasesListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .enableAutoServiceReconnection()
            .build()
        billingClient = newClient
        newClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    consumeUnfinishedPurchases()
                    queryProductDetails()
                } else {
                    val unavailable = result.responseCode == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ||
                        result.responseCode == BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE ||
                        result.responseCode == BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED
                    _state.value = _state.value.copy(
                        status = if (unavailable) BillingStatus.UNAVAILABLE else BillingStatus.ERROR,
                        message = friendlySetupMessage(result.responseCode)
                    )
                    Log.w(TAG, "Billing setup failed: ${result.responseCode} ${result.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                connecting = false
                _state.value = _state.value.copy(
                    status = BillingStatus.ERROR,
                    message = "Google Play connection lost. Please try again."
                )
            }
        })
    }

    /** Release the Play connection (called when the tip dialog closes). */
    fun endConnection() {
        try {
            billingClient?.endConnection()
        } catch (e: Exception) {
            Log.w(TAG, "endConnection failed", e)
        }
        billingClient = null
        connecting = false
    }

    /** Clear a delivered one-shot purchase result after the dialog handled it. */
    fun clearResult() {
        _state.value = _state.value.copy(lastResult = null)
    }

    /**
     * Start the Google Play purchase sheet for the given tip amount.
     * The amount is mapped to the nearest fixed tier that does not
     * exceed it; the exact charged amount is [productIdForAmount].
     */
    fun launchTipFlow(activity: Activity, amountUsd: Int) {
        val productId = productIdForAmount(amountUsd)
        val details = productDetailsById[productId]
        if (details == null) {
            _state.value = _state.value.copy(
                lastResult = TipResult.Failed(
                    "The \$$amountUsd tip is not available yet. " +
                        "Tips will be available once the app is live on Google Play."
                )
            )
            return
        }
        val client = billingClient
        if (client == null || !client.isReady) {
            _state.value = _state.value.copy(
                lastResult = TipResult.Failed("Google Play is not ready yet. Please try again.")
            )
            ensureConnected()
            return
        }
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build()
                )
            )
            .build()
        val result = client.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.value = _state.value.copy(
                lastResult = TipResult.Failed(friendlyBillingMessage(result.responseCode))
            )
        }
        // On OK the Play purchase sheet opens; the outcome arrives in
        // onPurchasesUpdated().
    }

    private fun queryProductDetails() {
        val client = billingClient ?: return
        val productList = TIP_AMOUNTS.map { amount ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productIdForAmount(amount))
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()
        client.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsById.clear()
                detailsResult.productDetailsList.forEach { productDetailsById[it.productId] = it }
                _state.value = _state.value.copy(
                    status = BillingStatus.READY,
                    availableProductIds = productDetailsById.keys.toSet(),
                    message = null
                )
            } else {
                _state.value = _state.value.copy(
                    status = BillingStatus.ERROR,
                    message = friendlyBillingMessage(result.responseCode)
                )
                Log.w(TAG, "queryProductDetails failed: ${result.responseCode}")
            }
        }
    }

    private fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) return
                for (purchase in purchases) {
                    handlePurchase(purchase)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(lastResult = TipResult.Canceled)
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                // A previous tip was never consumed (e.g. the app was
                // killed mid-purchase). Consume it so tipping works again.
                consumeUnfinishedPurchases()
                _state.value = _state.value.copy(
                    lastResult = TipResult.Failed(
                        "A previous tip is still being processed. Please try again in a moment."
                    )
                )
            }
            else -> {
                _state.value = _state.value.copy(
                    lastResult = TipResult.Failed(friendlyBillingMessage(result.responseCode))
                )
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                val amount = purchase.products.firstNotNullOfOrNull { amountForProductId(it) } ?: 0
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient?.acknowledgePurchase(ackParams) { ackResult ->
                        if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            consumePurchase(purchase, amount)
                        } else {
                            _state.value = _state.value.copy(
                                lastResult = TipResult.Failed(
                                    "Your payment was received, but it could not be confirmed. " +
                                        "Please reopen the tip dialog — it will be confirmed automatically."
                                )
                            )
                        }
                    }
                } else {
                    consumePurchase(purchase, amount)
                }
            }
            Purchase.PurchaseState.PENDING -> {
                _state.value = _state.value.copy(
                    lastResult = TipResult.Failed(
                        "Your payment is pending. It will complete once Google Play confirms it."
                    )
                )
            }
            else -> {
                _state.value = _state.value.copy(
                    lastResult = TipResult.Failed("This payment could not be completed.")
                )
            }
        }
    }

    private fun consumePurchase(purchase: Purchase, amount: Int) {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient?.consumeAsync(params) { result, _ ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                _state.value = _state.value.copy(lastResult = TipResult.Success(amount))
            } else {
                _state.value = _state.value.copy(
                    lastResult = TipResult.Failed(
                        "Your payment was received, but it could not be confirmed. " +
                            "Please reopen the tip dialog — it will be confirmed automatically."
                    )
                )
            }
        }
    }

    /**
     * Silently consume any already-purchased, not-yet-consumed tips
     * (e.g. the app was killed after payment). Never shows UI.
     */
    private fun consumeUnfinishedPurchases() {
        val client = billingClient ?: return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) return@queryPurchasesAsync
            for (purchase in purchases) {
                if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) continue
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    client.acknowledgePurchase(ackParams) { ackResult ->
                        if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            consumePurchaseSilently(purchase)
                        }
                    }
                } else {
                    consumePurchaseSilently(purchase)
                }
            }
        }
    }

    private fun consumePurchaseSilently(purchase: Purchase) {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient?.consumeAsync(params) { _, _ -> }
    }

    private fun friendlySetupMessage(code: Int): String = when (code) {
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
        BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED ->
            "Payments are not available on this device. Google Play is required for tips."
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_TIMEOUT,
        BillingClient.BillingResponseCode.NETWORK_ERROR ->
            "Google Play could not be reached. Please check your connection and try again."
        else -> "Google Play billing is not available right now. Please try again later."
    }

    private fun friendlyBillingMessage(code: Int): String = when (code) {
        BillingClient.BillingResponseCode.USER_CANCELED -> "Payment cancelled."
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
            "This tip is not available yet. Tips will be available once the app is live on Google Play."
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_TIMEOUT,
        BillingClient.BillingResponseCode.NETWORK_ERROR ->
            "Google Play could not be reached. Please check your connection and try again."
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
        BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED ->
            "Payments are not available on this device. Google Play is required for tips."
        BillingClient.BillingResponseCode.DEVELOPER_ERROR ->
            "Tip products are not set up yet. Tips will be available once the app is live on Google Play."
        else -> "The payment could not be completed. Please try again."
    }
}
