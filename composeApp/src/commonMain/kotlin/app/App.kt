package app

import Platform
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import di.Koin.koinConfiguration
import getPlatform
import org.koin.compose.KoinContext
import ui.components.KegelBottomBar
import ui.navigation.AppNavDestinations
import ui.navigation.AppNavGraph
import ui.navigation.AppNavigationActions
import ui.theme.KegelTheme

@Composable
fun App() {
    KoinContext(context = koinConfiguration()) {
        val navController = rememberNavController()
        val navigationActions = remember(navController) { AppNavigationActions(navController) }
        val routeBottom: MutableState<Any> = remember {
            mutableStateOf(AppNavDestinations.OnboardingScreenDestinations)
        }
        val heightBottomBarInPx = remember { mutableIntStateOf(0) }

        KegelTheme {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppContent(
                    routeBottom = routeBottom,
                    navController = navController,
                    navigationActions = navigationActions,
                    heightBottomBarInPx = heightBottomBarInPx,
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    routeBottom: MutableState<Any>,
    navigationActions: AppNavigationActions,
    navController: NavHostController,
    heightBottomBarInPx: MutableState<Int>,
) {
    val initialRoute = remember { routeBottom.value }

    Scaffold(
        modifier = Modifier
            .run {
                if (getPlatform().name == Platform.Name.ANDROID) {
                    navigationBarsPadding()
                        .statusBarsPadding()
                } else this
            },
        bottomBar = {
            KegelBottomBar(
                routeBottom = routeBottom.value,
                onHeightBottomBarInPx = { px ->
                    heightBottomBarInPx.value = px
                },
                onClickBottomNav = { route ->
                    routeBottom.value = route

                    when (routeBottom.value) {
                        AppNavDestinations.MapScreenDestinations -> navigationActions.navigateToOnboardingScreen()
                        AppNavDestinations.CreatePlanScreenDestinations -> navigationActions.navigateToCreatePlanScreen()
                        AppNavDestinations.SubscriptionScreenDestinations -> navigationActions.navigateToSubscriptionScreen()
                    }
                }
            )
        }
    ) {
        AppNavGraph(
            modifier = Modifier.padding(
                bottom = with(LocalDensity.current) {
                    (heightBottomBarInPx.value * 1.2F).toDp()
                }
            ),
            navController = navController,
            navigationActions = navigationActions,
            startDestination = initialRoute
        )
    }
}