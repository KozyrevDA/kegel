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
    data class TrainingScreenDestinations(val id: String)

    @Serializable
    object OnboardingScreenDestinations
}