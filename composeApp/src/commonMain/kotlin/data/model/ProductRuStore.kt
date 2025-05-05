package data.model

data class ProductRuStore(
    val productId: String,
    val productType: ProductTypeRuStore?,
    val productStatus: ProductStatusRuStore,
    val priceLabel: String?,
    val price: Int?,
    val currency: String?,
    val language: String?,
    val title: String?,
    val description: String?,
    val imageUrl: String?,
    val promoImageUrl: String?,
    val subscription: ProductSubscriptionRuStore?,
)

enum class ProductTypeRuStore {
    NON_CONSUMABLE,
    CONSUMABLE,
    SUBSCRIPTION
}

enum class ProductStatusRuStore {
    ACTIVE,
    INACTIVE
}

data class ProductSubscriptionRuStore(
    val subscriptionPeriod: SubscriptionPeriodRuStore?,
    val freeTrialPeriod: SubscriptionPeriodRuStore?,
    val gracePeriod: SubscriptionPeriodRuStore?,
    val introductoryPrice: String?,
    val introductoryPriceAmount: String?,
    val introductoryPricePeriod: SubscriptionPeriodRuStore?,
)

data class SubscriptionPeriodRuStore(
    val years: Int,
    val months: Int,
    val days: Int,
)