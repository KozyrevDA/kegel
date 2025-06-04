package data.repository

import app.Constants.DEFAULT_TRAINING
import data.local.Database
import data.local.entity.toModel
import data.model.Day
import data.model.DayProgress
import data.model.OnboardingData
import data.model.toEntity
import data.prefs.SharedPrefs
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import utils.extensions.applyTypesForDayProgress
import utils.extensions.getCurrentWeekDates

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

    fun firstGenerateDays() {
        Day.firstGenerate().forEach { day ->
            upsert(day)
        }
    }

    fun generateNewDays(count: Int = 5) {
        val days = database.getDaysList().map { it.toModel() }.sortedBy { it.number }
        var lastNumber = days.lastOrNull()?.number ?: 0

        repeat(count) { _ ->
            val newDay = Day(
                id = DEFAULT_TRAINING.plus(++lastNumber),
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

    fun upsert(dayProgress: DayProgress) {
        database.upsert(dayProgress.toEntity())
    }

    fun getDaysList(): List<Day> {
        return database.getDaysList().map { it.toModel() }.sortedBy { it.number }
    }

    fun getDay(id: String): Day {
        return database.getDay(id).toModel()
    }

    fun getDaysProgressListByMonth(): List<DayProgress> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        return database.getDaysProgressListByMonth(
            monthNumber = today.monthNumber,
            year = today.year
        ).map { it.toModel().applyTypesForDayProgress() }
    }

    fun getDayProgressByDate(
        dayOfMonth: Int,
        monthNumber: Int,
        year: Int,
    ): DayProgress {
        val dayProgressByDate = database.getDayProgressByDate(
            dayOfMonth = dayOfMonth,
            monthNumber = monthNumber,
            year = year
        )?.toModel()

        return if (dayProgressByDate == null) {
            val isFirstGenerate = database.isEmptyDayProgressTable()

            DayProgress.defaultCurrentWeek().forEach { dayProgress ->
                if (isFirstGenerate) {
                    database.upsert(dayProgress.toEntity())
                } else {
                    database.upsert(dayProgress.copy(state = DayProgress.State.SKIPPED).toEntity())
                }
            }
            getDayProgressByDate(dayOfMonth, monthNumber, year)
        } else {
            dayProgressByDate.applyTypesForDayProgress()
        }
    }

    fun getDaysProgressCurrentWeek(): List<DayProgress> = getCurrentWeekDates().map { date ->
        getDayProgressByDate(
            dayOfMonth = date.dayOfMonth,
            monthNumber = date.monthNumber,
            year = date.year
        )
    }

    fun getDayProgressCurrent(): DayProgress {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        return getDayProgressByDate(
            dayOfMonth = today.dayOfMonth,
            monthNumber = today.monthNumber,
            year = today.year
        )
    }
}