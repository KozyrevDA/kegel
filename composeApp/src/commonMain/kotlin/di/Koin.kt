package di

import data.prefs.SharedPrefs
import data.repository.AppRepository
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import ui.screens.map.MapViewModel
import ui.screens.plan.CreatePlanViewModel
import ui.screens.subscription.SubscriptionViewModel
import ui.screens.training.TrainingViewModel

object Koin {
    fun koinConfiguration() = koinApplication {
        modules(appModule())
    }.koin

    private fun appModule() = module {
        single { SharedPrefs() }
        single { AppRepository(get()) }

        viewModel { MapViewModel() }
        viewModel { CreatePlanViewModel() }
        viewModel { SubscriptionViewModel() }
        viewModel { TrainingViewModel() }
    }
}