package ui.screens.onboarding

import androidx.lifecycle.ViewModel
import data.model.OnboardingData
import data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(private val appRepository: AppRepository) : ViewModel() {
    private val _onboardingDataData = MutableStateFlow(appRepository.getOnboardingData())
    val onboardingData = _onboardingDataData.asStateFlow()

    fun updateOnboardingData(onboardingData: OnboardingData) {
        _onboardingDataData.value = onboardingData
    }

    fun saveOnboardingData() {
        appRepository.saveOnboardingResult(_onboardingDataData.value)
        if (appRepository.getDaysList().isEmpty()) {
            appRepository.firstGenerateDays()
        }
        appRepository.putFirstLaunchApp(false)
    }
}
