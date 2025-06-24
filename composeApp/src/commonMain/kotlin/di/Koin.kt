package di

import data.local.Database
import data.prefs.SharedPrefs
import data.remote.config.RemoteConfig
import data.remote.config.firebase.FirebaseRemoteConfig
import data.repository.AppRepository
import getDatabaseDriverFactory
import getFirebaseKMP
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import ui.screens.map.MapViewModel
import ui.screens.onboarding.OnboardingViewModel
import ui.screens.plan.CreatePlanViewModel
import ui.screens.subscription.SubscriptionViewModel
import ui.screens.training.TrainingViewModel
import utils.week.MidnightManager

object Koin {
    fun koinConfiguration() = koinApplication {
        modules(appModule())
    }.koin

    private fun appModule() = module {
        single { SharedPrefs() }
        single { getFirebaseKMP() }
        single<RemoteConfig> { FirebaseRemoteConfig(get()) }
        single { Database(getDatabaseDriverFactory()) }
        single { AppRepository(get(), get()) }
        single { MidnightManager() }

        viewModel { OnboardingViewModel(get()) }
        viewModel { MapViewModel(get(), get(), get()) }
        viewModel { CreatePlanViewModel() }
        viewModel { SubscriptionViewModel() }
        viewModel { (id: String) ->
            TrainingViewModel(
                appRepository = get(),
                id = id
            )
        }
    }
}