package ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.ic_arrow
import kegel_multi.composeapp.generated.resources.ic_main
import kegel_multi.composeapp.generated.resources.ic_settings
import org.jetbrains.compose.resources.vectorResource
import ui.navigation.AppNavDestinations
import ui.theme.Charcoal

@Composable
fun KegelBottomBar(
    routeBottom: Any,
    onHeightBottomBarInPx: (px: Int) -> Unit,
    onClickBottomNav: (route: Any) -> Unit,
) {
    BottomAppBar(
        modifier = Modifier.height(54.dp)
            .border(
                width = 1.dp,
                color = Charcoal.copy(alpha = .1F)
            ),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 2.dp)
                .onGloballyPositioned { coordinates ->
                    onHeightBottomBarInPx(coordinates.size.height)
                },
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ButtonBottomNav(
                icon = vectorResource(Res.drawable.ic_main),
                isActive = routeBottom == AppNavDestinations.CreatePlanScreenDestinations,
                onClick = {
                    if (routeBottom != AppNavDestinations.CreatePlanScreenDestinations)
                        onClickBottomNav(AppNavDestinations.CreatePlanScreenDestinations)
                }
            )

            ButtonBottomNav(
                icon = vectorResource(Res.drawable.ic_arrow),
                isActive = routeBottom == AppNavDestinations.MapScreenDestinations,
                onClick = {
                    if (routeBottom != AppNavDestinations.MapScreenDestinations)
                        onClickBottomNav(AppNavDestinations.MapScreenDestinations)
                }
            )

            ButtonBottomNav(
                icon = vectorResource(Res.drawable.ic_settings),
                isActive = routeBottom == AppNavDestinations.SubscriptionScreenDestinations,
                onClick = {
                    if (routeBottom != AppNavDestinations.SubscriptionScreenDestinations)
                        onClickBottomNav(AppNavDestinations.SubscriptionScreenDestinations)
                }
            )
        }
    }
}