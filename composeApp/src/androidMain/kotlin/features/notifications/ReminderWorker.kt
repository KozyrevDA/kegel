package features.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.kegel.men.exercises.MainActivity
import com.kegel.men.exercises.R
import data.local.Database
import data.model.DayProgress
import data.prefs.SharedPrefs
import data.repository.AppRepository
import getDatabaseDriverFactory

private const val NOTIFICATION_ID = 10009

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters,
) : Worker(context, workerParams) {
    private val notificationManager = NotificationManager(applicationContext)

    override fun doWork(): Result {
        val appRepository = AppRepository(
            sharedPrefs = SharedPrefs(),
            database = Database(getDatabaseDriverFactory())
        )

        if (shouldSendReminder(appRepository)) {
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = notificationManager.createNotification(
                channelId = NotificationManager.CHANNEL_NOTIFICATIONS_ID,
                title = applicationContext.getString(R.string.title_notification),
                message = applicationContext.getString(R.string.message_notification),
                priority = NotificationCompat.PRIORITY_MAX,
                contentPendingIntent = pendingIntent,
                actions = emptyList()
            )

            notificationManager.sendNotification(
                notificationId = NOTIFICATION_ID,
                notification = notification
            )
        }
        return Result.success()
    }

    private fun shouldSendReminder(appRepository: AppRepository): Boolean {
        return appRepository.getDayProgressCurrent().run {
            completedDaysIds.isEmpty() && state != DayProgress.State.FROZEN
        }
    }
}