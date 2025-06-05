import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import app.AndroidApp
import features.notifications.ReminderWorker
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class AndroidNotificationsPlatform(private val appContext: Context) : NotificationsPlatform {
    override fun scheduleReminder() {
        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(calculateDelayUntil19().toMinutes(), TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            workRequest
        )
    }

    override fun cancelTodayNotificationIOS() = Unit

    private fun calculateDelayUntil19(): Duration {
        val now = LocalDateTime.now()
        val todayAt19 = now.toLocalDate().atTime(19, 1)
        val triggerTime = if (now.isBefore(todayAt19)) {
            todayAt19
        } else {
            now.toLocalDate().plusDays(1).atTime(19, 1)
        }
        return Duration.between(now, triggerTime)
    }
}

actual fun getNotificationsPlatform(): NotificationsPlatform =
    AndroidNotificationsPlatform(AndroidApp.INSTANCE.applicationContext)