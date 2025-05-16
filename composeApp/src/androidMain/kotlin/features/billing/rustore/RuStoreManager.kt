package features.billing.rustore

import AndroidSharedPreferences
import PURCHASE_FOREVER_ID_RU_STORE
import PURCHASE_SUB_MONTH_ID_RU_STORE
import PURCHASE_SUB_YEAR_ID_RU_STORE
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import ru.rustore.sdk.billingclient.RuStoreBillingClientFactory
import ru.rustore.sdk.billingclient.model.product.Product
import ru.rustore.sdk.billingclient.model.purchase.PaymentResult
import ru.rustore.sdk.billingclient.model.purchase.Purchase
import ru.rustore.sdk.billingclient.model.purchase.PurchaseState
import ru.rustore.sdk.core.util.RuStoreUtils
import ru.rustore.sdk.review.RuStoreReviewManagerFactory
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val TAG = "RuStoreManager"
private const val RU_STORE_APP_ID = "2063631792"
private const val RU_STORE_SCHEME = "com.kegel.men.exercises.rustore.scheme"

class RuStoreManager(
    private val appContext: Context,
    private val sharedPreferences: AndroidSharedPreferences,
) {
    private val billingClient = RuStoreBillingClientFactory.create(
        context = appContext,
        consoleApplicationId = RU_STORE_APP_ID,
        deeplinkScheme = RU_STORE_SCHEME
    )
    private val reviewManager = RuStoreReviewManagerFactory.create(appContext)

    fun onNewIntent(intent: Intent?) = billingClient.onNewIntent(intent)

    suspend fun initStoreProductRuStore(): List<Product> {
        if (!checkPurchasesAvailability(forced = true))
            return emptyList()

        return suspendCoroutine { continuation ->
            billingClient.products
                .getProducts(
                    productIds = listOf(
                        PURCHASE_SUB_MONTH_ID_RU_STORE,
                        PURCHASE_SUB_YEAR_ID_RU_STORE,
                        PURCHASE_FOREVER_ID_RU_STORE
                    )
                )
                .addOnSuccessListener { products: List<Product> ->
                    val ids = products.joinToString(", ") { it.productId }
                    Log.d(TAG, "onReceived(), storeProducts : $ids")
                    continuation.resume(products)
                }
                .addOnFailureListener { throwable: Throwable ->
                    Log.d(TAG, "PurchasesError : ${throwable.message}")
                    continuation.resume(emptyList())
                }
        }
    }

    fun buySubscriptionRuStore(
        productId: String,
        context: Context,
        handlePurchaseSuccessRuStore: () -> Unit,
        handlePurchaseAlreadyAvailableRuStore: () -> Unit,
        handlePurchaseCancelledRuStore: () -> Unit,
        purchaseProblemError: (errorCode: Int?) -> Unit,
    ) {
        if (!checkPurchasesAvailability(forced = true, context = context))
            return

        billingClient.purchases
            .purchaseProduct(
                productId = productId,
                quantity = 1
            )
            .addOnSuccessListener { paymentResult: PaymentResult ->
                sharedPreferences.putForcedCheck(true)
                when (paymentResult) {
                    is PaymentResult.Success -> {
                        Log.d(
                            TAG, "buySubscriptionRuStore(), PaymentResult: Success " +
                                    "purchase: ${paymentResult.productId}," +
                                    " customerInfo : ${paymentResult.orderId}"
                        )
                        handlePurchaseSuccessRuStore()
                    }

                    is PaymentResult.Cancelled -> {
                        Log.d(TAG, "buySubscriptionRuStore(), PaymentResult: Cancelled")
                        handlePurchaseCancelledRuStore()
                    }

                    is PaymentResult.Failure -> {
                        Log.d(
                            TAG, "buySubscriptionRuStore(), PaymentResult: Failure " +
                                    "errorCode: ${paymentResult.errorCode}"
                        )
                        if (paymentResult.errorCode == 40011 || paymentResult.errorCode == 40012) {
                            /*Для типа продукта non-consumable || Для типа продукта subscription.
                            У текущего клиента найдена покупка этого продукта со статусом pre_confirmed/confirmed.
                            Такой продукт уже приобретён. Более одного раза продукт не продаётся.*/
                            handlePurchaseAlreadyAvailableRuStore()
                        } else {
                            purchaseProblemError(paymentResult.errorCode)
                        }
                    }

                    PaymentResult.InvalidPaymentState -> {
                        Log.d(TAG, "buySubscriptionRuStore(), PaymentResult: InvalidPaymentState")
                        purchaseProblemError(null)
                    }
                }
            }
            .addOnFailureListener { throwable: Throwable ->
                Log.d(
                    TAG, "onError() purchaseWith(), " +
                            "purchase product : $productId, error: ${throwable.message}"
                )
                purchaseProblemError(null)
            }
    }

    suspend fun checkingSubscribeRuStore(
        forced: Boolean = sharedPreferences.getForcedCheck(),
    ): Boolean {
        if (!checkPurchasesAvailability(forced = forced))
            return false

        return suspendCoroutine { continuation ->
            billingClient.purchases
                .getPurchases()
                .addOnSuccessListener { purchases: List<Purchase> ->
                    val ids = purchases
                        .filter { it.purchaseState == PurchaseState.CONFIRMED }
                        .joinToString(", ") { it.productId }
                    Log.d(TAG, "initSubscriptionInfo(), storeProducts : $ids")

                    val isSubscribed = purchases.any { purchase ->
                        purchase.isConfirmedSubscription()
                    }
                    continuation.resume(isSubscribed)
                }
                .addOnFailureListener { throwable ->
                    Log.d(TAG, "initSubscriptionInfo(), error : ${throwable.message}")
                    continuation.resume(false)
                }
        }
    }

    fun isInstalledFromRuStore(): Boolean = with(appContext) {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val installSourceInfo = packageManager.getInstallSourceInfo(packageName)
            installSourceInfo.installingPackageName == "ru.vk.store"
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstallerPackageName(packageName) == "ru.vk.store"
        }
    }

    fun launchReview(
        handleReviewSuccessRuStore: () -> Unit,
        handleFailureSuccessRuStore: () -> Unit,
    ) {
        reviewManager.requestReviewFlow()
            .addOnSuccessListener { reviewInfo ->
                Log.d(
                    TAG,
                    "launchReview(), " +
                            "requestReviewFlow addOnSuccessListener: reviewInfo received"
                )
                reviewManager.launchReviewFlow(reviewInfo)
                    .addOnSuccessListener {
                        Log.d(
                            TAG,
                            "launchReview(), " +
                                    "launchReviewFlow addOnSuccessListener: review received"
                        )
                        handleReviewSuccessRuStore()
                    }
                    .addOnFailureListener { throwable ->
                        Log.d(
                            TAG,
                            "launchReview(), " +
                                    "launchReviewFlow addOnFailureListener: ${throwable.cause}"
                        )
                        handleFailureSuccessRuStore()
                    }
            }
            .addOnFailureListener { throwable ->
                Log.d(
                    TAG,
                    "launchReview(), " +
                            "requestReviewFlow addOnFailureListener: ${throwable.cause}"
                )
                handleFailureSuccessRuStore()
            }
    }

    private fun checkPurchasesAvailability(
        forced: Boolean,
        context: Context? = null,
    ): Boolean {
        val isRuStoreInstalled = RuStoreUtils.isRuStoreInstalled(appContext)

        return if (!isRuStoreInstalled) {
            sharedPreferences.putForcedCheck(false)
            context?.let { RuStoreUtils.openRuStoreDownloadInstruction(it) }
            false
        } else forced
    }

    private fun Purchase.isConfirmedSubscription(): Boolean {
        return purchaseState == PurchaseState.CONFIRMED &&
                productId in listOf(
            PURCHASE_SUB_MONTH_ID_RU_STORE,
            PURCHASE_SUB_YEAR_ID_RU_STORE,
            PURCHASE_FOREVER_ID_RU_STORE
        )
    }
}