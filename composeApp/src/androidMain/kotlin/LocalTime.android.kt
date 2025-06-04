import kotlinx.datetime.TimeZone

class AndroidLocalTime : LocalTime {
    override val millis: Long = System.currentTimeMillis()
    override val timeZone: TimeZone = TimeZone.currentSystemDefault()
}

actual fun getLocalTime(): LocalTime = AndroidLocalTime()