package data.model

data class TrainingState(
    val state: State,
    val prevState: State?,
    val trainingCurrent: Int,
    val trainingMax: Int,
    val repeatsCurrent: Int,
    val repeatsMax: Int,
    val trainingTimeMaxMillis: Long,
    val restTimeMaxMillis: Long,
    val timeCurrentMillis: Long,
    val timeTotalCurrentMillis: Long = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax) * trainingMax,
) {
    enum class State {
        START, WORK, PAUSE, REST, COMPLETE, CANCEL
    }

    companion object {
        fun default() = TrainingState(
            state = State.START,
            prevState = null,
            trainingCurrent = 1,
            trainingMax = 3,
            repeatsCurrent = 0,
            repeatsMax = 3,
            trainingTimeMaxMillis = 30_000L,
            restTimeMaxMillis = 15_000L,
            timeCurrentMillis = 0L
        )

        fun defaultDebug() = TrainingState(
            state = State.START,
            prevState = null,
            trainingCurrent = 1,
            trainingMax = 3,
            repeatsCurrent = 0,
            repeatsMax = 2,
            trainingTimeMaxMillis = 10_000L,
            restTimeMaxMillis = 5_000L,
            timeCurrentMillis = 0L
        )
    }
}