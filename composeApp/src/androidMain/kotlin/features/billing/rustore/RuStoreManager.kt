package features.billing.rustore

import AndroidSharedPreferences
import PURCHASE_FOREVER_ID_RU_STORE
import PURCHASE_SUB_MONTH_ID_RU_STORE
import PURCHASE_SUB_YEAR_ID_RU_STORE
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.Date
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import ru.rustore.sdk.core.util.RuStoreUtils
import ru.rustore.sdk.pay.RuStorePayClient
import ru.rustore.sdk.pay.model.BillingSubscription
import ru.rustore.sdk.pay.model.Product
import ru.rustore.sdk.pay.model.ProductId
import ru.rustore.sdk.pay.model.ProductPurchase
import ru.rustore.sdk.pay.model.ProductPurchaseParams
import ru.rustore.sdk.pay.model.ProductPurchaseStatus
import ru.rustore.sdk.pay.model.Purchase
import ru.rustore.sdk.pay.model.RuStorePaymentException
import ru.rustore.sdk.pay.model.SubscriptionPurchase
import ru.rustore.sdk.pay.model.SubscriptionPurchaseStatus
import ru.rustore.sdk.review.RuStoreReviewManagerFactory

private const val TAG = "RuStoreManager"
private const val OWNED_RECHECK_DELAY_MILLIS = 2_000L

private val PREMIUM_PRODUCT_IDS = listOf(
    PURCHASE_SUB_MONTH_ID_RU_STORE,
    PURCHASE_SUB_YEAR_ID_RU_STORE,
    PURCHASE_FOREVER_ID_RU_STORE
)

class RuStoreManager(
    private val appContext: Context,
    private val sharedPreferences: AndroidSharedPreferences,
) {
    /* Pay SDK инициализируется автоматически через meta-data манифеста
    (console_app_id_value / sdk_pay_scheme_value), поэтому клиент получаем лениво */
    private val payClient: RuStorePayClient
        get() = RuStorePayClient.instance

    private val reviewManager = RuStoreReviewManagerFactory.create(appContext)

    fun onNewIntent(intent: Intent?) {
        runCatching {
            payClient.getIntentInteractor().proceedIntent(intent)
        }.onFailure { throwable ->
            Log.d(TAG, "onNewIntent(), proceedIntent error: ${throwable.message}")
        }
    }

    suspend fun initStoreProductRuStore(): List<Product> {
        if (!checkPurchasesAvailability(forced = true))
            return emptyList()

        return suspendCoroutine { continuation ->
            payClient.getProductInteractor()
                .getProducts(
                    productsId = PREMIUM_PRODUCT_IDS.map { ProductId(it) }
                )
                .addOnSuccessListener { products: List<Product> ->
                    val ids = products.joinToString(", ") { it.productId.value }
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

        payClient.getPurchaseInteractor()
            .purchase(
                params = ProductPurchaseParams(
                    productId = ProductId(productId)
                )
            )
            .addOnSuccessListener { result ->
                sharedPreferences.putForcedCheck(true)
                Log.d(
                    TAG, "buySubscriptionRuStore(), purchase Success " +
                            "purchase: ${result.productId.value}," +
                            " orderId : ${result.orderId?.value}"
                )
                handlePurchaseSuccessRuStore()
            }
            .addOnFailureListener { throwable: Throwable ->
                sharedPreferences.putForcedCheck(true)
                when (throwable) {
                    is RuStorePaymentException.ProductPurchaseCancelled -> {
                        Log.d(TAG, "buySubscriptionRuStore(), purchase Cancelled")
                        handlePurchaseCancelledRuStore()
                    }

                    else -> {
                        Log.d(
                            TAG, "onError() purchase(), " +
                                    "purchase product : $productId, error: ${throwable.message}"
                        )
                        /*В Pay SDK нет отдельного кода "продукт уже куплен" (аналог 40011/40012
                        старого SDK), поэтому перепроверяем список покупок: если продукт уже
                        активен у пользователя — считаем покупку доступной*/
                        checkProductOwned(
                            productId = productId,
                            onOwned = handlePurchaseAlreadyAvailableRuStore,
                            onNotOwned = { purchaseProblemError(null) }
                        )
                    }
                }
            }
    }

    suspend fun checkingSubscribeRuStore(
        forced: Boolean = sharedPreferences.getForcedCheck(),
    ): Boolean {
        if (!checkPurchasesAvailability(forced = forced))
            return false

        return suspendCoroutine { continuation ->
            getAllPurchases(
                onResult = { purchases ->
                    val ids = purchases
                        .filter { it.grantsPremium() }
                        .joinToString(", ") { it.productIdValue().orEmpty() }
                    Log.d(TAG, "initSubscriptionInfo(), active purchases : $ids")

                    val isSubscribed = purchases.any { purchase ->
                        purchase.grantsPremium()
                    }
                    continuation.resume(isSubscribed)
                },
                onError = { throwable ->
                    Log.d(TAG, "initSubscriptionInfo(), error : ${throwable.message}")
                    continuation.resume(false)
                }
            )
        }
    }

    /*Покупки Pay SDK и подписки, купленные через старый BillingClient SDK, живут в разных
    списках: getPurchases() возвращает только покупки Pay SDK, подписки старого SDK
    приходят отдельным методом getBillingSubscriptions(). Без второго вызова премиум
    существующих подписчиков потеряется после обновления приложения*/
    private fun getAllPurchases(
        onResult: (List<Purchase>) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        payClient.getPurchaseInteractor()
            .getPurchases()
            .addOnSuccessListener { purchases: List<Purchase> ->
                Log.d(TAG, "getAllPurchases(), payPurchases : ${purchases.map { it.logString() }}")
                payClient.getPurchaseInteractor()
                    .getBillingSubscriptions()
                    .addOnSuccessListener { billingSubscriptions ->
                        Log.d(
                            TAG, "getAllPurchases(), billingSubscriptions : " +
                                    "${billingSubscriptions.map { it.logString() }}"
                        )
                        onResult(purchases + billingSubscriptions)
                    }
                    .addOnFailureListener { throwable ->
                        Log.d(TAG, "getAllPurchases(), billingSubscriptions error : ${throwable.message}")
                        onResult(purchases)
                    }
            }
            .addOnFailureListener(onError)
    }

    private fun Purchase.logString(): String =
        "${productIdValue()}/${javaClass.simpleName}/${statusValue()}"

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

    private fun checkProductOwned(
        productId: String,
        onOwned: () -> Unit,
        onNotOwned: () -> Unit,
    ) {
        /*Задержка даёт платежу в статусе PROCESSING/EXECUTING шанс дойти до
        PAID/CONFIRMED, прежде чем мы сообщим об ошибке покупки*/
        Handler(Looper.getMainLooper()).postDelayed({
            runCatching {
                getAllPurchases(
                    onResult = { purchases ->
                        val owned = purchases.any { purchase ->
                            purchase.productIdValue() == productId && purchase.grantsPremium()
                        }
                        if (owned) onOwned() else onNotOwned()
                    },
                    onError = {
                        onNotOwned()
                    }
                )
            }.onFailure {
                onNotOwned()
            }
        }, OWNED_RECHECK_DELAY_MILLIS)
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

    private fun Purchase.productIdValue(): String? = when (this) {
        is SubscriptionPurchase -> productId.value
        is ProductPurchase -> productId.value
        is BillingSubscription -> productId.value
        else -> null
    }

    private fun Purchase.statusValue(): String = when (this) {
        is SubscriptionPurchase -> status.name
        is ProductPurchase -> status.name
        is BillingSubscription -> status.name
        else -> "UNKNOWN"
    }

    /*Премиум даёт либо активная подписка, либо купленный non-consumable продукт "навсегда".
    Подписка с отключённым автопродлением в Pay SDK остаётся ACTIVE до конца оплаченного
    периода (CANCELLED означает отменённый неоплаченный счёт, CLOSED — завершённую подписку).
    Для подписок старого BillingClient SDK дополнительно доверяем неистёкшей expirationDate*/
    private fun Purchase.grantsPremium(): Boolean = when (this) {
        is SubscriptionPurchase ->
            productId.value in PREMIUM_PRODUCT_IDS &&
                    status == SubscriptionPurchaseStatus.ACTIVE

        is BillingSubscription ->
            productId.value in PREMIUM_PRODUCT_IDS &&
                    (status == SubscriptionPurchaseStatus.ACTIVE ||
                            expirationDate?.after(Date()) == true)

        is ProductPurchase ->
            productId.value == PURCHASE_FOREVER_ID_RU_STORE &&
                    (status == ProductPurchaseStatus.CONFIRMED ||
                            status == ProductPurchaseStatus.PAID)

        else -> false
    }
}
