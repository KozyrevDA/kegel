package data.model

import app.Constants.DEFAULT_TRAINING
import data.local.entity.DayEntity

data class Day(
    val id: String,
    val number: Int,
    val passTrainings: List<Int>,
    val progress: Int,
    val state: State,
) {
    enum class State {
        CLOSE, OPEN, COMPLETED
    }

    companion object {
        private var number = 1

        fun default() = Day(
            id = DEFAULT_TRAINING.plus(number),
            number = number++,
            passTrainings = emptyList(),
            progress = 0,
            state = State.OPEN
        )

        fun defaultClose() = Day(
            id = DEFAULT_TRAINING.plus(number),
            number = number++,
            passTrainings = emptyList(),
            progress = 0,
            state = State.CLOSE
        )

        fun firstGenerate() = List(4) { index ->
            Day(
                id = DEFAULT_TRAINING.plus(index + 1),
                number = index + 1,
                passTrainings = emptyList(),
                progress = 0,
                state = if (index == 0) State.OPEN else State.CLOSE
            )
        }
    }
}

fun Day.toEntity() = DayEntity(
    id = id,
    number = number,
    passTrainings = passTrainings,
    progress = progress,
    state = state.toString()
)