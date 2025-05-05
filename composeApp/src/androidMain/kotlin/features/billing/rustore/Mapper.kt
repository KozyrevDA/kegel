package features.billing.rustore

import data.model.ProductRuStore
import data.model.ProductStatusRuStore
import data.model.ProductSubscriptionRuStore
import data.model.ProductTypeRuStore
import data.model.SubscriptionPeriodRuStore
import ru.rustore.sdk.billingclient.model.product.Product
import ru.rustore.sdk.billingclient.model.product.ProductStatus
import ru.rustore.sdk.billingclient.model.product.ProductStatus.ACTIVE
import ru.rustore.sdk.billingclient.model.product.ProductStatus.INACTIVE
import ru.rustore.sdk.billingclient.model.product.ProductSubscription
import ru.rustore.sdk.billingclient.model.product.ProductType
import ru.rustore.sdk.billingclient.model.product.ProductType.CONSUMABLE
import ru.rustore.sdk.billingclient.model.product.ProductType.NON_CONSUMABLE
import ru.rustore.sdk.billingclient.model.product.ProductType.SUBSCRIPTION
import ru.rustore.sdk.billingclient.model.product.SubscriptionPeriod

fun Product.toMulti() = ProductRuStore(
    productId = productId,
    productType = productType?.toMulti(),
    productStatus = productStatus.toMulti(),
    priceLabel = priceLabel,
    price = price,
    currency = currency,
    language = language,
    title = title,
    description = description,
    imageUrl = imageUrl?.toString(),
    promoImageUrl = promoImageUrl?.toString(),
    subscription = subscription?.toMulti()
)

fun ProductType.toMulti() = when (this) {
    NON_CONSUMABLE -> ProductTypeRuStore.NON_CONSUMABLE
    CONSUMABLE -> ProductTypeRuStore.CONSUMABLE
    SUBSCRIPTION -> ProductTypeRuStore.SUBSCRIPTION
}

fun ProductStatus.toMulti() = when (this) {
    ACTIVE -> ProductStatusRuStore.ACTIVE
    INACTIVE -> ProductStatusRuStore.INACTIVE
}

fun ProductSubscription.toMulti() = ProductSubscriptionRuStore(
    subscriptionPeriod = subscriptionPeriod?.toMulti(),
    freeTrialPeriod = freeTrialPeriod?.toMulti(),
    gracePeriod = gracePeriod?.toMulti(),
    introductoryPrice = introductoryPrice,
    introductoryPriceAmount = introductoryPriceAmount,
    introductoryPricePeriod = introductoryPricePeriod?.toMulti()
)

fun SubscriptionPeriod.toMulti() = SubscriptionPeriodRuStore(
    years = years,
    months = months,
    days = days
)