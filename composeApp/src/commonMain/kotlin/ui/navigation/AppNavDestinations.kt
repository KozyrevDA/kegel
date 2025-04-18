package ui.navigation

import kotlinx.serialization.Serializable

object AppNavDestinations {
    @Serializable
    object MapScreenDestinations

    @Serializable
    object CreatePlanScreenDestinations

    @Serializable
    object SubscriptionScreenDestinations

    @Serializable
    object TrainingScreenDestinations

    @Serializable
    object OnboardingScreenDestinations
}