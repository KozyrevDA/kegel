package data.model

import app.Constants.DEFAULT_TRAINING
import data.local.entity.DayProgressEntity
import utils.extensions.getCurrentWeekDates

data class DayProgress(
    val id: String,
    val dayOfMonth: Int,
    val monthNumber: Int,
    val year: Int,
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
        fun defaultCurrentWeek() = getCurrentWeekDates().map { date ->
            DayProgress(
                id = DEFAULT_TRAINING
                    .plus(date.dayOfMonth)
                    .plus(".${date.monthNumber}.${date.year}"),
                dayOfMonth = date.dayOfMonth,
                monthNumber = date.monthNumber,
                year = date.year,
                state = State.NONE,
                type = Type.NONE
            )
        }
    }
}

fun DayProgress.toEntity() = DayProgressEntity(
    id = id,
    dayOfMonth = dayOfMonth,
    monthNumber = monthNumber,
    year = year,
    state = state.toString()
)