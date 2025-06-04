import kotlinx.datetime.TimeZone
import kotlinx.datetime.toKotlinTimeZone
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone

class IOSLocalTime : LocalTime {
    override val millis: Long = (NSDate().timeIntervalSince1970 * 1000).toLong()
    override val timeZone: TimeZone = NSTimeZone.localTimeZone.toKotlinTimeZone()
}

actual fun getLocalTime(): LocalTime = IOSLocalTime()