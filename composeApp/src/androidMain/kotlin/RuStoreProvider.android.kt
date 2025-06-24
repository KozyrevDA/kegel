import app.AndroidApp
import data.model.ProductRuStore
import features.billing.rustore.toMulti
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AndroidRuStoreProvider : RuStoreProvider {
    private val ruStoreManager = AndroidApp.INSTANCE.ruStoreManager
    private val _subFlow = MutableStateFlow(false)
    override val subFlow: StateFlow<Boolean> = _subFlow.asStateFlow()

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

    fun enableSub() {
        _subFlow.value = true
    }

    fun disableSub() {
        _subFlow.value = false
    }
}

actual fun getRuStoreProvider(): RuStoreProvider? = AndroidRuStoreProvider