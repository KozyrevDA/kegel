package ui.navigation

import androidx.navigation.NavHostController
import androidx.navigation.navOptions

class AppNavigationActions(private val navController: NavHostController) {
    fun back() {
        navController.popBackStack()
    }

    fun navigateToOnboardingScreen(popUpTo: Boolean = false) {
        navController.navigate(
            route = AppNavDestinations.OnboardingScreenDestinations,
            navOptions = navOptions {
                launchSingleTop = true
                restoreState = true
                if (popUpTo) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }

    fun navigateToMapScreen(popUpTo: Boolean = false) {
        navController.navigate(
            route = AppNavDestinations.MapScreenDestinations,
            navOptions = navOptions {
                launchSingleTop = true
                restoreState = true
                if (popUpTo) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }

    fun navigateToCreatePlanScreen(popUpTo: Boolean = false) {
        navController.navigate(
            route = AppNavDestinations.CreatePlanScreenDestinations,
            navOptions = navOptions {
                launchSingleTop = true
                restoreState = true
                if (popUpTo) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }

    fun navigateToSubscriptionScreen(popUpTo: Boolean = false) {
        navController.navigate(
            route = AppNavDestinations.SubscriptionScreenDestinations,
            navOptions = navOptions {
                launchSingleTop = true
                restoreState = true
                if (popUpTo) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }

    fun navigateToTrainingScreen(id: String, popUpTo: Boolean = false) {
        navController.navigate(
            route = AppNavDestinations.TrainingScreenDestinations(id),
            navOptions = navOptions {
                launchSingleTop = true
                restoreState = true
                if (popUpTo) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }
}