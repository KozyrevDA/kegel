package features.billing.rustore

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
) {
    /* Pay SDK инициализируется автоматически через meta-data манифеста
    (console_app_id_value / sdk_pay_scheme_value), поэтому клиент получаем лениво */
    private val payClient: RuStorePayClient
        get() = RuStorePayClient.instance

    private val reviewManager = RuStoreReviewManagerFactory.create(appContext)
    private val invoices = analytics.InvoiceFilter { hash ->
        val prefs = appContext.getSharedPreferences("conversion_receipts", 0)
        synchronized(this) {
            if (prefs.contains(hash)) false else {
                prefs.edit().putBoolean(hash, true).apply()
                true
            }
        }
    }

    fun onNewIntent(intent: Intent?) {
        runCatching {
            payClient.getIntentInteractor().proceedIntent(intent)
        }.onFailure { throwable ->
            Log.d(TAG, "onNewIntent(), proceedIntent error: ${throwable.message}")
        }
    }

    suspend fun initStoreProductRuStore(): List<Product> {
        if (!checkPurchasesAvailability())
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
        if (!checkPurchasesAvailability(context))
            return

        analytics.Funnel.track(analytics.Event.CHECKOUT)

        payClient.getPurchaseInteractor()
            .purchase(
                params = ProductPurchaseParams(
                    productId = ProductId(productId)
                )
            )
            .addOnSuccessListener { result ->
                Log.d(TAG, "RuStore purchase completed for ${result.productId.value}")
                runCatching {
                    if (result.productId.value == productId &&
                        invoices.accept(result.invoiceId?.value?.toString(), result.sandbox != false)) {
                        analytics.Funnel.track(analytics.Event.SUCCESS)
                    }
                }
                handlePurchaseSuccessRuStore()
            }
            .addOnFailureListener { throwable: Throwable ->
                when (throwable) {
                    is RuStorePaymentException.ProductPurchaseCancelled -> {
                        Log.d(TAG, "buySubscriptionRuStore(), purchase Cancelled")
                        analytics.Funnel.track(analytics.Event.CANCEL)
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
                            onOwned = {
                                analytics.Funnel.track(analytics.Event.RESTORED)
                                handlePurchaseAlreadyAvailableRuStore()
                            },
                            onNotOwned = {
                                analytics.Funnel.track(analytics.Event.FAILURE)
                                purchaseProblemError(null)
                            }
                        )
                    }
                }
            }
    }

    suspend fun checkingSubscribeRuStore(): Boolean? {
        if (!checkPurchasesAvailability())
            return null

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
                    continuation.resume(null)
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
        fun loadLegacy(pay: Result<List<Purchase>>) {
            fun finish(legacy: Result<List<Purchase>>) {
                mergePurchaseResults(pay, legacy) { it.grantsPremium() }
                    .fold(onResult, onError)
            }

            val task = try {
                payClient.getPurchaseInteractor().getBillingSubscriptions()
            } catch (error: Exception) {
                finish(Result.failure(error))
                return
            }
            task.addOnSuccessListener { finish(Result.success(it)) }
                .addOnFailureListener { finish(Result.failure(it)) }
        }

        val task = try {
            payClient.getPurchaseInteractor().getPurchases()
        } catch (error: Exception) {
            loadLegacy(Result.failure(error))
            return
        }
        task.addOnSuccessListener { loadLegacy(Result.success(it)) }
            .addOnFailureListener { loadLegacy(Result.failure(it)) }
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

    private fun checkPurchasesAvailability(context: Context? = null): Boolean {
        val isRuStoreInstalled = RuStoreUtils.isRuStoreInstalled(appContext)
        if (!isRuStoreInstalled) {
            context?.let { RuStoreUtils.openRuStoreDownloadInstruction(it) }
        }
        return isRuStoreInstalled
    }

    private fun Purchase.productIdValue(): String? = when (this) {
        is SubscriptionPurchase -> productId.value
        is ProductPurchase -> productId.value
        is BillingSubscription -> productId.value
        else -> null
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

// A partial response can prove access, but cannot prove that access expired.
internal fun <T> mergePurchaseResults(
    pay: Result<List<T>>,
    legacy: Result<List<T>>,
    grantsAccess: (T) -> Boolean,
): Result<List<T>> {
    val purchases = pay.getOrNull().orEmpty() + legacy.getOrNull().orEmpty()
    val failure = pay.exceptionOrNull() ?: legacy.exceptionOrNull()
    return if (failure != null && purchases.none(grantsAccess)) {
        Result.failure(failure)
    } else {
        Result.success(purchases)
    }
}
