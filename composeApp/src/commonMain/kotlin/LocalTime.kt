import kotlinx.datetime.TimeZone

interface LocalTime {
    val millis: Long
    val timeZone: TimeZone
}

expect fun getLocalTime(): LocalTime