package app

import FirebaseKMP
import Platform
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import data.prefs.SharedPrefs
import di.Koin.koinConfiguration
import getLocalTime
import getNotificationsPlatform
import getPlatform
import org.koin.compose.KoinContext
import org.koin.compose.koinInject
import ui.components.KegelBottomBar
import ui.navigation.AppNavDestinations
import ui.navigation.AppNavGraph
import ui.navigation.AppNavigationActions
import ui.theme.KegelTheme

@Composable
fun App(
    onHideNav: (Boolean) -> Unit = {},
    onClickSubRuStore: (selected: Int) -> Unit = {},
) {
    KoinContext(context = koinConfiguration()) {
        val firebaseKMP: FirebaseKMP = koinInject()
        val sharedPrefs: SharedPrefs = koinInject()
        val navController = rememberNavController()
        val navigationActions = remember(navController) { AppNavigationActions(navController) }
        val routeBottom: MutableState<Any> = remember { mutableStateOf(initRoute(sharedPrefs)) }
        val heightBottomBarInPx = remember { mutableIntStateOf(0) }
        val currentRoute = remember { mutableStateOf(routeBottom.value) }
        var showBottomBar by remember { mutableStateOf(false) }
        var barsPadding by remember { mutableStateOf(true) }

        openApp(firebaseKMP)

        LaunchedEffect(Unit) {
            setFirstLaunchDate(sharedPrefs)
            scheduleReminder()
        }

        LaunchedEffect(currentRoute.value) {
            showBottomBar = when (currentRoute.value) {
                AppNavDestinations.OnboardingScreenDestinations -> false
                AppNavDestinations.CreatePlanScreenDestinations -> false
                AppNavDestinations.TrainingScreenDestinations -> {
                    onHideNav(true)
                    false
                }

                else -> {
                    onHideNav(false)
                    true
                }
            }

            barsPadding = when (currentRoute.value) {
                AppNavDestinations.TrainingScreenDestinations -> false
                else -> true
            }

            routeBottom.value = when (currentRoute.value) {
                AppNavDestinations.MapScreenDestinations -> AppNavDestinations.MapScreenDestinations
                AppNavDestinations.SubscriptionScreenDestinations -> AppNavDestinations.SubscriptionScreenDestinations
                else -> routeBottom.value
            }
        }

        KegelTheme {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppContent(
                    routeBottom = routeBottom,
                    navController = navController,
                    navigationActions = navigationActions,
                    heightBottomBarInPx = heightBottomBarInPx,
                    currentRoute = currentRoute,
                    showBottomBar = showBottomBar,
                    barsPadding = barsPadding,
                    onClickSubRuStore = onClickSubRuStore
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
    currentRoute: MutableState<Any>,
    showBottomBar: Boolean,
    barsPadding: Boolean,
    onClickSubRuStore: (selected: Int) -> Unit = {},
) {
    val initialRoute = remember { routeBottom.value }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier
            .run {
                if (getPlatform().name == Platform.Name.ANDROID && barsPadding) {
                    navigationBarsPadding()
                        .statusBarsPadding()
                } else this
            },
        bottomBar = {
            if (!showBottomBar) {
                heightBottomBarInPx.value = 0
                return@Scaffold
            }

            KegelBottomBar(
                routeBottom = routeBottom.value,
                onHeightBottomBarInPx = { px ->
                    heightBottomBarInPx.value = px
                },
                onClickBottomNav = { route ->
                    routeBottom.value = route

                    when (routeBottom.value) {
                        AppNavDestinations.MapScreenDestinations -> navigationActions.navigateToMapScreen()
                        AppNavDestinations.CreatePlanScreenDestinations -> {}
                        AppNavDestinations.SubscriptionScreenDestinations -> {
                            navigationActions.navigateToSubscriptionScreen()
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) {
        AppNavGraph(
            modifier = Modifier.padding(
                bottom = with(LocalDensity.current) {
                    (heightBottomBarInPx.value * 1.2F).toDp()
                }
            ),
            navController = navController,
            navigationActions = navigationActions,
            startDestination = initialRoute,
            snackbarHostState = snackbarHostState,
            onCurrentRoute = { currentRoute.value = it },
            onClickSubRuStore = onClickSubRuStore
        )
    }
}

private fun initRoute(sharedPrefs: SharedPrefs): Any {
    return if (sharedPrefs.isFirstLaunchApp()) {
        AppNavDestinations.OnboardingScreenDestinations
    } else {
        AppNavDestinations.MapScreenDestinations
    }
}

private fun setFirstLaunchDate(sharedPrefs: SharedPrefs) {
    if (sharedPrefs.getFirstLaunchDate() == null) {
        sharedPrefs.putFirstLaunchDate(getLocalTime().millis)
    }
}

private fun scheduleReminder() {
    getNotificationsPlatform().scheduleReminder()
}

@Composable
private fun openApp(firebaseKMP: FirebaseKMP) {
    var openApp by remember { mutableStateOf(true) }

    if (openApp) {
        openApp = false
        firebaseKMP.initialize()
    }
}