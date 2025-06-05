package utils.week

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class MidnightManager {
    private var midnightJob: Job? = null

    fun startMidnightObserver(scope: CoroutineScope, onMidnight: () -> Unit) {
        if (midnightJob?.isActive == true) return

        midnightJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val now = Clock.System.now()
                val timeZone = TimeZone.currentSystemDefault()
                val today = now.toLocalDateTime(timeZone).date
                val midnight = LocalDateTime(today.plus(1, DateTimeUnit.DAY), LocalTime(0, 0))
                    .toInstant(timeZone)
                val delayMillis = midnight.toEpochMilliseconds() - now.toEpochMilliseconds()

                if (delayMillis > 0) {
                    delay(delayMillis)
                    onMidnight()
                }
            }
        }
    }

    fun stopMidnightObserver() {
        midnightJob?.cancel()
        midnightJob = null
    }
}