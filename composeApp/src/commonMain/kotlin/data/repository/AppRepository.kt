package data.repository

import data.local.Database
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
}