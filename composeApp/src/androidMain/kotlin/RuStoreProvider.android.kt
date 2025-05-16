import app.AndroidApp
import data.model.ProductRuStore
import features.billing.rustore.RuStoreManager
import features.billing.rustore.toMulti

class AndroidRuStoreProvider(private val ruStoreManager: RuStoreManager) : RuStoreProvider {
    override suspend fun initStoreProductRuStore(): List<ProductRuStore> {
        return ruStoreManager.initStoreProductRuStore().map { it.toMulti() }
    }

    override fun isInstalledFromRuStore(): Boolean {
        return ruStoreManager.isInstalledFromRuStore()
    }

    override fun launchReview(
        handleReviewSuccessRuStore: () -> Unit,
        handleFailureSuccessRuStore: () -> Unit,
    ) {
        ruStoreManager.launchReview(
            handleReviewSuccessRuStore = handleReviewSuccessRuStore,
            handleFailureSuccessRuStore = handleFailureSuccessRuStore
        )
    }
}

actual fun getRuStoreProvider(): RuStoreProvider? =
    AndroidRuStoreProvider(AndroidApp.INSTANCE.ruStoreManager)