import data.local.Database
import data.model.DayProgress
import data.prefs.SharedPrefs
import data.repository.AppRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSBundle
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

private const val NOTIFICATION_ID = "daily_reminder"
private const val MAX_DAYS_NOTIFICATIONS = 64

class IOSNotificationsPlatform : NotificationsPlatform {
    override fun scheduleReminder() {
        val appRepository = AppRepository(
            sharedPrefs = SharedPrefs(),
            database = Database(getDatabaseDriverFactory())
        )

        if (skipScheduleReminder(appRepository)) return

        val center = UNUserNotificationCenter.currentNotificationCenter()
        repeat(MAX_DAYS_NOTIFICATIONS) { offsetDay ->
            center.removePendingNotificationRequestsWithIdentifiers(
                listOf(NOTIFICATION_ID.plus(offsetDay))
            )
        }

        val content = UNMutableNotificationContent().apply {
            setTitle(NSBundle.mainBundle.localizedStringForKey("notification_title", null, null))
            setBody(NSBundle.mainBundle.localizedStringForKey("notification_body", null, null))
            setSound(UNNotificationSound.defaultSound())
        }
        val dateComponents = NSDateComponents().apply {
            hour = 19
            minute = 0
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
            dateComponents,
            repeats = true
        )
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = NOTIFICATION_ID,
            content = content,
            trigger = trigger
        )

        center.addNotificationRequest(request = request, withCompletionHandler = null)
    }

    override fun cancelTodayNotificationIOS() {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
        val cutoff = LocalTime(hour = 19, minute = 0)

        if (now >= cutoff) return

        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(NOTIFICATION_ID))

        val calendar = platform.Foundation.NSCalendar.currentCalendar
        val today = platform.Foundation.NSDate()

        repeat(MAX_DAYS_NOTIFICATIONS) { offsetDay ->
            val targetDate = calendar.dateByAddingUnit(
                unit = platform.Foundation.NSCalendarUnitDay,
                value = offsetDay + 1L,
                toDate = today,
                options = 0u
            ) ?: return@repeat

            val components = calendar.components(
                platform.Foundation.NSCalendarUnitYear or
                        platform.Foundation.NSCalendarUnitMonth or
                        platform.Foundation.NSCalendarUnitDay,
                fromDate = targetDate
            ).apply {
                hour = 19
                minute = 0
            }
            val content = UNMutableNotificationContent().apply {
                setTitle(
                    NSBundle.mainBundle.localizedStringForKey("notification_title", null, null)
                )
                setBody(NSBundle.mainBundle.localizedStringForKey("notification_body", null, null))
                setSound(UNNotificationSound.defaultSound())
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                components,
                repeats = false
            )
            val request = UNNotificationRequest.requestWithIdentifier(
                identifier = NOTIFICATION_ID.plus(offsetDay),
                content = content,
                trigger = trigger
            )

            center.addNotificationRequest(request = request, withCompletionHandler = null)
        }
    }

    private fun skipScheduleReminder(appRepository: AppRepository): Boolean {
        return appRepository.getDayProgressCurrent().run {
            completedDaysIds.isNotEmpty() || state == DayProgress.State.FROZEN
        }
    }
}

actual fun getNotificationsPlatform(): NotificationsPlatform = IOSNotificationsPlatform()