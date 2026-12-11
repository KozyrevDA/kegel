package features.billing.rustore

import data.model.ProductRuStore
import data.model.ProductStatusRuStore
import data.model.ProductSubscriptionRuStore
import data.model.ProductTypeRuStore
import data.model.SubscriptionPeriodRuStore
import java.text.NumberFormat
import java.util.Currency
import ru.rustore.sdk.pay.model.GracePeriod
import ru.rustore.sdk.pay.model.MainPeriod
import ru.rustore.sdk.pay.model.Product
import ru.rustore.sdk.pay.model.ProductType
import ru.rustore.sdk.pay.model.PromoPeriod
import ru.rustore.sdk.pay.model.SubscriptionInfo
import ru.rustore.sdk.pay.model.TrialPeriod

fun Product.toMulti() = ProductRuStore(
    productId = productId.value,
    productType = type.toMulti(),
    /*Pay SDK возвращает только активные продукты, отдельного статуса в модели нет*/
    productStatus = ProductStatusRuStore.ACTIVE,
    priceLabel = amountLabel.value,
    price = price?.value,
    currency = currency?.value,
    language = null,
    title = title?.value,
    description = description?.value,
    imageUrl = imageUrl?.value,
    promoImageUrl = promoImageUrl?.value,
    subscription = subscriptionInfo?.toMulti()
)

fun ProductType.toMulti() = when (this) {
    ProductType.NON_CONSUMABLE_PRODUCT -> ProductTypeRuStore.NON_CONSUMABLE
    ProductType.CONSUMABLE_PRODUCT -> ProductTypeRuStore.CONSUMABLE
    ProductType.SUBSCRIPTION -> ProductTypeRuStore.SUBSCRIPTION
}

fun SubscriptionInfo.toMulti(): ProductSubscriptionRuStore {
    val mainPeriod = periods.filterIsInstance<MainPeriod>().firstOrNull()
    val trialPeriod = periods.filterIsInstance<TrialPeriod>().firstOrNull()
    val promoPeriod = periods.filterIsInstance<PromoPeriod>().firstOrNull()
    val gracePeriod = periods.filterIsInstance<GracePeriod>().firstOrNull()

    return ProductSubscriptionRuStore(
        subscriptionPeriod = mainPeriod?.duration?.toSubscriptionPeriodRuStore(),
        freeTrialPeriod = trialPeriod?.duration?.toSubscriptionPeriodRuStore(),
        gracePeriod = gracePeriod?.duration?.toSubscriptionPeriodRuStore(),
        /*promo-период = вводная (introductory) цена: price приходит в копейках,
        как и introductoryPriceAmount в старом billingclient SDK*/
        introductoryPrice = promoPeriod?.price?.let { "${it / 100} ₽" },
        introductoryPriceAmount = promoPeriod?.price?.toString(),
        introductoryPricePeriod = promoPeriod?.duration?.toSubscriptionPeriodRuStore(),
        renewalPriceLabel = mainPeriod?.let { period ->
            runCatching {
                NumberFormat.getCurrencyInstance().apply {
                    currency = Currency.getInstance(period.currency)
                }.format(period.price / 100.0)
            }.getOrNull()
        },
    )
}

/*Периоды в Pay SDK приходят строкой в формате ISO 8601, например "P1M", "P7D", "P1Y2M10D"*/
fun String.toSubscriptionPeriodRuStore(): SubscriptionPeriodRuStore? {
    val match = Regex(
        pattern = "^P(?:(\\d+)Y)?(?:(\\d+)M)?(?:(\\d+)W)?(?:(\\d+)D)?(?:T.*)?$",
        option = RegexOption.IGNORE_CASE
    ).find(trim()) ?: return null

    val (years, months, weeks, days) = match.destructured

    return SubscriptionPeriodRuStore(
        years = years.toIntOrNull() ?: 0,
        months = months.toIntOrNull() ?: 0,
        days = (days.toIntOrNull() ?: 0) + (weeks.toIntOrNull() ?: 0) * 7
    )
}
