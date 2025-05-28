package data.repository

import data.local.Database
import data.local.entity.toModel
import data.model.Day
import data.model.OnboardingData
import data.model.toEntity
import data.prefs.SharedPrefs

class AppRepository(
    private val sharedPrefs: SharedPrefs,
    private val database: Database,
) {
    fun saveOnboardingResult(onboardingData: OnboardingData) {
        database.upsert(onboardingData.toEntity())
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

    fun firstGenerationsDays() {
        Day.firstGenerations().forEach { day ->
            upsert(day)
        }
    }

    fun generationNewDays(count: Int = 5) {
        val days = database.getDaysList().map { it.toModel() }.sortedBy { it.number }
        var lastNumber = days.lastOrNull()?.number ?: 0

        repeat(count) { _ ->
            val newDay = Day(
                id = Day.DEFAULT_TRAINING.plus(++lastNumber),
                number = lastNumber,
                passTrainings = emptyList(),
                progress = 0,
                state = Day.State.CLOSE
            )
            upsert(newDay)
        }
    }

    fun upsert(day: Day) {
        database.upsert(day.toEntity())
    }

    fun getDaysList(): List<Day> {
        return database.getDaysList().map { it.toModel() }.sortedBy { it.number }
    }

    fun getDay(id: String): Day {
        return database.getDay(id).toModel()
    }
}