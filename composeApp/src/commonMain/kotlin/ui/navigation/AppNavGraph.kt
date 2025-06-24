package ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import ui.screens.map.MapScreen
import ui.screens.onboarding.OnboardingScreen
import ui.screens.plan.CreatePlanScreen
import ui.screens.subscription.SubscriptionScreen
import ui.screens.training.TrainingScreen

private const val DURATION_TRANSITION = 150
private const val INIT_ALPHA = .9F
private const val TARGET_ALPHA = 1F

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    navigationActions: AppNavigationActions,
    startDestination: Any,
    snackbarHostState: SnackbarHostState,
    onCurrentRoute: (Any) -> Unit,
    onClickSubRuStore: (selected: Int) -> Unit = {},
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        composable<AppNavDestinations.OnboardingScreenDestinations>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            }
        ) {
            onCurrentRoute(AppNavDestinations.OnboardingScreenDestinations)
            Surface(color = MaterialTheme.colorScheme.background) {
                OnboardingScreen(navigationActions = navigationActions)
            }
        }

        composable<AppNavDestinations.MapScreenDestinations>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            }
        ) {
            onCurrentRoute(AppNavDestinations.MapScreenDestinations)
            Surface(color = MaterialTheme.colorScheme.background) {
                MapScreen(
                    navigationActions = navigationActions,
                    snackbarHostState = snackbarHostState,
                )
            }
        }

        composable<AppNavDestinations.CreatePlanScreenDestinations>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            }
        ) {
            onCurrentRoute(AppNavDestinations.CreatePlanScreenDestinations)
            Surface(color = MaterialTheme.colorScheme.background) {
                CreatePlanScreen(navigationActions = navigationActions)
            }
        }

        composable<AppNavDestinations.SubscriptionScreenDestinations>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            }
        ) {
            onCurrentRoute(AppNavDestinations.SubscriptionScreenDestinations)
            Surface(color = MaterialTheme.colorScheme.background) {
                SubscriptionScreen(
                    navigationActions = navigationActions,
                    onClickSubRuStore = onClickSubRuStore
                )
            }
        }

        composable<AppNavDestinations.TrainingScreenDestinations>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(DURATION_TRANSITION),
                    initialAlpha = INIT_ALPHA
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(DURATION_TRANSITION),
                    targetAlpha = TARGET_ALPHA
                )
            }
        ) {
            val args = it.toRoute<AppNavDestinations.TrainingScreenDestinations>()

            onCurrentRoute(AppNavDestinations.TrainingScreenDestinations)
            Surface(color = MaterialTheme.colorScheme.background) {
                TrainingScreen(
                    navigationActions = navigationActions,
                    snackbarHostState = snackbarHostState,
                    id = args.id
                )
            }
        }
    }
}