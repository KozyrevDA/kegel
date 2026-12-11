package data.model

import PURCHASE_FOREVER_ID_RU_STORE
import PURCHASE_SUB_MONTH_ID_RU_STORE
import PURCHASE_SUB_YEAR_ID_RU_STORE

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
) {
    companion object {
        fun generateEmptyProducts() = listOf(
            ProductRuStore(
                productId = PURCHASE_SUB_MONTH_ID_RU_STORE,
                productStatus = ProductStatusRuStore.ACTIVE,
                productType = ProductTypeRuStore.SUBSCRIPTION,
                priceLabel = null,
                price = null,
                currency = null,
                language = null,
                title = null,
                description = null,
                imageUrl = null,
                promoImageUrl = null,
                subscription = null
            ),
            ProductRuStore(
                productId = PURCHASE_SUB_YEAR_ID_RU_STORE,
                productStatus = ProductStatusRuStore.ACTIVE,
                productType = ProductTypeRuStore.SUBSCRIPTION,
                priceLabel = null,
                price = null,
                currency = null,
                language = null,
                title = null,
                description = null,
                imageUrl = null,
                promoImageUrl = null,
                subscription = null
            ),
            ProductRuStore(
                productId = PURCHASE_FOREVER_ID_RU_STORE,
                productStatus = ProductStatusRuStore.ACTIVE,
                productType = ProductTypeRuStore.NON_CONSUMABLE,
                priceLabel = null,
                price = null,
                currency = null,
                language = null,
                title = null,
                description = null,
                imageUrl = null,
                promoImageUrl = null,
                subscription = null
            )
        )
    }
}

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
    val renewalPriceLabel: String? = null,
)

data class SubscriptionPeriodRuStore(
    val years: Int,
    val months: Int,
    val days: Int,
)
