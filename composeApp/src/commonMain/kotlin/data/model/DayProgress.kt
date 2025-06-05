package data.model

import app.Constants.DEFAULT_TRAINING
import data.local.entity.DayProgressEntity
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import utils.extensions.getCurrentWeekDates

data class DayProgress(
    val id: String,
    val dayOfMonth: Int,
    val monthNumber: Int,
    val year: Int,
    val completedDaysIds: List<String>,
    val state: State,
    val type: Type = Type.NONE,
) {
    enum class State {
        NONE, SKIPPED, FROZEN, COMPLETED
    }

    enum class Type {
        NONE, PAST, CURRENT, FUTURE
    }

    companion object {
        fun defaultCurrentWeek(): List<DayProgress> {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            return getCurrentWeekDates().map { date ->
                DayProgress(
                    id = DEFAULT_TRAINING
                        .plus(date.dayOfMonth)
                        .plus(".${date.monthNumber}.${date.year}"),
                    dayOfMonth = date.dayOfMonth,
                    monthNumber = date.monthNumber,
                    year = date.year,
                    completedDaysIds = emptyList(),
                    state = when {
                        date < today -> State.NONE
                        date == today -> State.SKIPPED
                        else -> State.SKIPPED
                    },
                    type = Type.NONE
                )
            }
        }
    }
}

fun DayProgress.toEntity() = DayProgressEntity(
    id = id,
    dayOfMonth = dayOfMonth,
    monthNumber = monthNumber,
    year = year,
    completedDaysIds = completedDaysIds,
    state = state.toString()
)