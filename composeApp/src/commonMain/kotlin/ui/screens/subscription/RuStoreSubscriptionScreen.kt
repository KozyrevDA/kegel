package ui.screens.subscription

import PURCHASE_FOREVER_ID_RU_STORE
import PURCHASE_SUB_MONTH_ID_RU_STORE
import PURCHASE_SUB_YEAR_ID_RU_STORE
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
import ui.theme.Coral
import ui.theme.DividerGray
import ui.theme.Ember
import ui.theme.Graphite
import ui.theme.White
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import data.model.ProductRuStore
import data.model.ProductTypeRuStore
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.pay_access_active
import kegel_multi.composeapp.generated.resources.pay_back_to_plan
import kegel_multi.composeapp.generated.resources.pay_checkout
import kegel_multi.composeapp.generated.resources.pay_forever
import kegel_multi.composeapp.generated.resources.pay_manage
import kegel_multi.composeapp.generated.resources.pay_month
import kegel_multi.composeapp.generated.resources.pay_no_prices
import kegel_multi.composeapp.generated.resources.pay_renewal_note
import kegel_multi.composeapp.generated.resources.pay_retry
import kegel_multi.composeapp.generated.resources.pay_title
import kegel_multi.composeapp.generated.resources.pay_year
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val SUBSCRIPTIONS_URI = "rustore://profile/subscriptions"
private const val SUBSCRIPTIONS_HELP = "https://www.rustore.ru/help/users/purchases-and-returns/subscription-management"

private enum class StorePlan(val productId: String, val purchaseIndex: Int, val label: StringResource) {
    MONTHLY(PURCHASE_SUB_MONTH_ID_RU_STORE, 0, Res.string.pay_month),
    ANNUAL(PURCHASE_SUB_YEAR_ID_RU_STORE, 1, Res.string.pay_year),
    LIFETIME(PURCHASE_FOREVER_ID_RU_STORE, 2, Res.string.pay_forever);

    fun priceFrom(product: ProductRuStore): String? = when (this) {
        MONTHLY, ANNUAL -> product.subscription?.renewalPriceLabel
            ?.takeIf { product.productType == ProductTypeRuStore.SUBSCRIPTION && it.isNotBlank() }
        LIFETIME -> product.priceLabel
            ?.takeIf { product.productType == ProductTypeRuStore.NON_CONSUMABLE && it.isNotBlank() }
    }
}

@Composable
internal fun RuStoreSubscriptionScreen(
    products: List<ProductRuStore>?,
    hasAccess: Boolean,
    onPurchase: (Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        analytics.Funnel.track(analytics.Event.OFFER)
    }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val plans = StorePlan.entries.mapNotNull { plan ->
        val product = products?.firstOrNull { it.productId == plan.productId }
        product?.let(plan::priceFrom)?.let { price -> plan to price }
    }
    val selectedPlan = plans.firstOrNull { (plan, _) -> plan.productId == selected }?.first

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(Res.string.pay_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        when {
            hasAccess -> Text(stringResource(Res.string.pay_access_active))
            products == null -> CircularProgressIndicator()
            plans.isEmpty() -> {
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    analytics.Funnel.track(analytics.Event.NO_PRICES)
                }
                Text(stringResource(Res.string.pay_no_prices))
                TextButton(onClick = onRetry) { Text(stringResource(Res.string.pay_retry)) }
            }
            else -> {
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for ((plan, price) in plans) {
                        val isSelected = selected == plan.productId
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (isSelected) Coral else DividerGray),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (isSelected) Ember.copy(alpha = .18f) else Graphite,
                                contentColor = White
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        if (!isSelected) analytics.Funnel.track(when (plan) {
                                            StorePlan.MONTHLY -> analytics.Event.MONTH
                                            StorePlan.ANNUAL -> analytics.Event.YEAR
                                            StorePlan.LIFETIME -> analytics.Event.FOREVER
                                        })
                                        selected = plan.productId
                                    },
                                ).heightIn(min = 68.dp).padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(selected = isSelected, onClick = null)
                                Text(stringResource(plan.label, price), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
                if (plans.any { (plan, _) -> plan != StorePlan.LIFETIME }) {
                    Text(stringResource(Res.string.pay_renewal_note), style = MaterialTheme.typography.bodyMedium)
                }
                Button(
                    onClick = { selectedPlan?.let { onPurchase(it.purchaseIndex) } },
                    enabled = selectedPlan != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Ember, contentColor = White),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                ) {
                    Text(stringResource(Res.string.pay_checkout), fontWeight = FontWeight.Bold)
                }
            }
        }
        TextButton(onClick = {
            try {
                uriHandler.openUri(SUBSCRIPTIONS_URI)
            } catch (_: IllegalArgumentException) {
                uriHandler.openUri(SUBSCRIPTIONS_HELP)
            }
        }) {
            Text(stringResource(Res.string.pay_manage))
        }
        TextButton(onClick = onBack) { Text(stringResource(Res.string.pay_back_to_plan)) }
        analytics.MeasurementChoice()
    }
}
