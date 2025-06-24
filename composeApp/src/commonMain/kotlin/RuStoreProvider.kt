import data.model.ProductRuStore
import kotlinx.coroutines.flow.StateFlow

const val PURCHASE_SUB_MONTH_ID_RU_STORE = "Kegel_monthly_subscription"
const val PURCHASE_SUB_YEAR_ID_RU_STORE = "Kegel_annual_subscription"
const val PURCHASE_FOREVER_ID_RU_STORE = "Kegel_forever"

interface RuStoreProvider {
    val subFlow: StateFlow<Boolean>

    suspend fun initStoreProductRuStore(): List<ProductRuStore>
    fun isInstalledFromRuStore(): Boolean
    fun launchReview(
        handleReviewSuccessRuStore: () -> Unit,
        handleFailureSuccessRuStore: () -> Unit,
    )
}

expect fun getRuStoreProvider(): RuStoreProvider?