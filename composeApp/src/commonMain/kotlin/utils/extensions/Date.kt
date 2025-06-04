package utils.extensions

import data.model.DayProgress
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Возвращает текущую неделю
 */
fun getCurrentWeekDates(): List<LocalDate> {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val currentDayOfWeek = today.dayOfWeek.isoDayNumber
    val monday = today.minus(currentDayOfWeek - 1, DateTimeUnit.DAY)

    return (0..6).map { offset ->
        monday.plus(offset, DateTimeUnit.DAY)
    }
}

fun List<DayProgress>.applyTypesForDayProgress(): List<DayProgress> {
    return map { dayProgress -> dayProgress.applyTypesForDayProgress() }
}

/**
 *Задает тип дню. Прошедший, текущий, будущий
 */
fun DayProgress.applyTypesForDayProgress(): DayProgress {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return if (type == DayProgress.Type.NONE) {
        val date = LocalDate(
            year = year,
            monthNumber = monthNumber,
            dayOfMonth = dayOfMonth
        )
        val newType = when {
            date < today -> DayProgress.Type.PAST
            date == today -> DayProgress.Type.CURRENT
            else -> DayProgress.Type.FUTURE
        }
        copy(type = newType)
    } else {
        this
    }
}