package data.repository

import data.local.Database
import data.local.entity.toModel
import data.model.OnboardingData
import data.model.toEntity
import data.prefs.SharedPrefs

class AppRepository(
    private val sharedPrefs: SharedPrefs,
    private val database: Database,
) {
    fun saveOnboardingResult(onboardingData: OnboardingData) {
        database.insert(onboardingData.toEntity())
    }

    fun getOnboardingData(): OnboardingData {
        return database.getOnboardingData()?.toModel() ?: OnboardingData()
    }

    fun putFirstLaunchApp(value: Boolean) {
        sharedPrefs.putFirstLaunchApp(value)
    }

    fun isFirstLaunchApp(): Boolean {
        return sharedPrefs.isFirstLaunchApp()
    }
}