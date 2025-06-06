package data.repository

import app.Constants.DEFAULT_TRAINING
import data.local.Database
import data.local.entity.toModel
import data.model.Day
import data.model.DayProgress
import data.model.OnboardingData
import data.model.TrainingState
import data.model.toEntity
import data.prefs.SharedPrefs
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import utils.extensions.applyTypesForDayProgress
import utils.extensions.getCurrentWeekDates
import kotlin.math.roundToInt

class AppRepository(
    private val sharedPrefs: SharedPrefs,
    private val database: Database,
) {
    init {
        generateMissingDays()
    }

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

    fun getDaysProgressList(): List<DayProgress> {
        return database.getDaysProgressList().map { it.toModel() }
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

    fun calcDayInRow(): Int {
        var dayInRow = 0
        val firstLaunchDateMillis: Long = sharedPrefs.getFirstLaunchDate() ?: return dayInRow
        val firstLaunchDate = Instant.fromEpochMilliseconds(firstLaunchDateMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        var currentDate = today.minus(1, DateTimeUnit.DAY)

        while (currentDate >= firstLaunchDate) {
            val dayProgress = database.getDayProgressByDate(
                dayOfMonth = currentDate.dayOfMonth,
                monthNumber = currentDate.monthNumber,
                year = currentDate.year
            )?.toModel() ?: return dayInRow

            if (dayProgress.state == DayProgress.State.COMPLETED) {
                dayInRow++
                currentDate = currentDate.minus(1, DateTimeUnit.DAY)
            } else if (dayProgress.state == DayProgress.State.FROZEN) {
                currentDate = currentDate.minus(1, DateTimeUnit.DAY)
            } else {
                break
            }
        }

        return dayInRow
    }

    fun calcStrength(): Int {
        val dayInRow = calcDayInRow()
        val daysSinceInstall = daysSinceInstall()
        val trainingState = TrainingState.defaultDebug() //TODO test
        val daysProgressList = getLast7DaysProgress()
        val passTrainingCount = daysProgressList.sumOf { dayProgress ->
            dayProgress.completedDaysIds.sumOf { id ->
                database.getDay(id).passTrainings.size
            }
        }
        val timeTotalCurrentMinutes =
            (((trainingState.trainingTimeMaxMillis + trainingState.restTimeMaxMillis)
                    * trainingState.repeatsMax) * passTrainingCount) / 60_000F

        return if (dayInRow > 0 && daysSinceInstall > 0) {
            ((dayInRow.toFloat() / daysSinceInstall) * timeTotalCurrentMinutes).roundToInt()
        } else 0
    }

    fun calcDurationMillis(): Long {
        val trainingState = TrainingState.defaultDebug() //TODO test
        val daysProgressList = getDaysProgressList()
        val passTrainingCount = daysProgressList.sumOf { dayProgress ->
            dayProgress.completedDaysIds.sumOf { id ->
                database.getDay(id).passTrainings.size
            }
        }
        val timeTotalCurrentMillis: Long =
            ((trainingState.trainingTimeMaxMillis + trainingState.restTimeMaxMillis)
                    * trainingState.repeatsMax) * passTrainingCount
        return timeTotalCurrentMillis
    }

    private fun generateMissingDays() {
        if (sharedPrefs.isFirstLaunchApp()) return
        val firstLaunchDateMillis: Long = sharedPrefs.getFirstLaunchDate() ?: return
        val firstLaunchDate = Instant.fromEpochMilliseconds(firstLaunchDateMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        var currentDate = firstLaunchDate

        while (currentDate <= today) {
            val exists = database.getDayProgressByDate(
                dayOfMonth = currentDate.dayOfMonth,
                monthNumber = currentDate.monthNumber,
                year = currentDate.year
            )?.toModel()

            if (exists == null) {
                val dayProgress = DayProgress(
                    id = DEFAULT_TRAINING
                        .plus(currentDate.dayOfMonth)
                        .plus(".${currentDate.monthNumber}.${currentDate.year}"),
                    dayOfMonth = currentDate.dayOfMonth,
                    monthNumber = currentDate.monthNumber,
                    completedDaysIds = emptyList(),
                    year = currentDate.year,
                    state = DayProgress.State.SKIPPED
                )
                database.upsert(dayProgress.toEntity())
            }

            currentDate = currentDate.plus(1, DateTimeUnit.DAY)
        }
    }

    /**
     * Дни с момента запуска приложения
     */
    private fun daysSinceInstall(): Int {
        val firstLaunchDateMillis: Long = sharedPrefs.getFirstLaunchDate() ?: return 0
        val firstLaunchDate = Instant.fromEpochMilliseconds(firstLaunchDateMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        return firstLaunchDate.daysUntil(today)
    }

    private fun getLast7DaysProgress(): List<DayProgress> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val startDate = today.minus(6, DateTimeUnit.DAY)
        val result = mutableListOf<DayProgress>()
        var currentDate = startDate
        while (currentDate <= today) {
            val dayProgress = database.getDayProgressByDate(
                dayOfMonth = currentDate.dayOfMonth,
                monthNumber = currentDate.monthNumber,
                year = currentDate.year
            )?.toModel()

            if (dayProgress != null) {
                result.add(dayProgress)
            }

            currentDate = currentDate.plus(1, DateTimeUnit.DAY)
        }
        return result
    }
}