package ui.screens.subscription

import PURCHASE_FOREVER_ID_RU_STORE
import PURCHASE_SUB_MONTH_ID_RU_STORE
import PURCHASE_SUB_YEAR_ID_RU_STORE
import Platform
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import data.model.ProductRuStore
import data.model.ProductSubscriptionRuStore
import getPlatform
import getRuStoreProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel : ViewModel() {
    private val _priceMonth = MutableStateFlow("")
    private val _priceMonthPlusPercent = MutableStateFlow("")
    private val _priceYear = MutableStateFlow("")
    private val _priceYearPlusPercent = MutableStateFlow("")
    private val _priceForever = MutableStateFlow("")
    private val _priceForeverPlusPercent = MutableStateFlow("")
    private val _productSubRuStoreMonth = MutableStateFlow<ProductSubscriptionRuStore?>(null)
    private val _productSubRuStoreYear = MutableStateFlow<ProductSubscriptionRuStore?>(null)
    private val _isSub = MutableStateFlow(false)
    private val _storeProducts = MutableStateFlow<List<ProductRuStore>?>(null)
    private val ruStoreProvider = getRuStoreProvider()
    val priceMonth = _priceMonth.asStateFlow()
    val priceYear = _priceYear.asStateFlow()
    val priceYearPlusPercent = _priceYearPlusPercent.asStateFlow()
    val priceForever = _priceForever.asStateFlow()
    val priceForeverPlusPercent = _priceForeverPlusPercent.asStateFlow()
    val productSubRuStoreMonth = _productSubRuStoreMonth.asStateFlow()
    val productSubRuStoreYear = _productSubRuStoreYear.asStateFlow()
    val isSub = _isSub.asStateFlow()
    val storeProducts = _storeProducts.asStateFlow()

    init {
        collectSubscriprion()
        if (getPlatform().name == Platform.Name.ANDROID) {
            loadProducts()
        }
    }

    fun loadProducts() {
        _storeProducts.value = null
        viewModelScope.launch(Dispatchers.Default) {
            val products = try {
                ruStoreProvider?.initStoreProductRuStore().orEmpty()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emptyList()
            }
            getPricesRuStore(products)
            _storeProducts.value = products
        }
    }

    private fun getPricesRuStore(products: List<ProductRuStore>) {
        products.find { it.productId == PURCHASE_SUB_MONTH_ID_RU_STORE }?.let { product ->
            product.price?.let {
                val price = it / 100
                _priceMonth.value = price.toString()
                _priceYearPlusPercent.value = (price * 12).toString()
            }
            _productSubRuStoreMonth.value = product.subscription
        }

        products.find { it.productId == PURCHASE_SUB_YEAR_ID_RU_STORE }?.let { product ->
            product.price?.let innerLet@{
                val price = it / 100
                _priceYear.value = price.toString()

                val oldPrice = _priceYearPlusPercent.value.toIntOrNull() ?: return@innerLet
                _priceMonthPlusPercent.value =
                    ((oldPrice - price.toFloat()) / oldPrice * 100).toInt().toString()
            }
            _productSubRuStoreYear.value = product.subscription
        }

        products.find { it.productId == PURCHASE_FOREVER_ID_RU_STORE }?.let { product ->
            product.price?.let {
                val price = it / 100
                _priceForever.value = price.toString()
                _priceForeverPlusPercent.value = ((price / 0.3F).toInt()).toString()
            }
        }
    }

    private fun collectSubscriprion() {
        viewModelScope.launch {
            getRuStoreProvider()?.subFlow?.collect { isSub ->
                _isSub.value = isSub
            }
        }
    }
}
