import data.model.ProductRuStore

const val PURCHASE_SUB_MONTH_ID_RU_STORE = "TODO"
const val PURCHASE_SUB_YEAR_ID_RU_STORE = "TODO"
const val PURCHASE_FOREVER_ID_RU_STORE = "TODO"

interface RuStoreProvider {
    suspend fun initStoreProductRuStore(): List<ProductRuStore>
}

expect fun getRuStoreProvider(): RuStoreProvider?