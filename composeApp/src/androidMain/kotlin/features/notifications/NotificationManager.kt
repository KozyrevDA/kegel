package features.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kegel.men.exercises.R

class NotificationManager(private val appContext: Context) {
    /**
     * Создает уведомление.
     *
     * @param channelId Идентификатор канала.
     * @param title Заголовок уведомления.
     * @param message Текст уведомления.
     * @param smallIcon Идентификатор иконки уведомления.
     * @param priority Приоритет уведомления.
     * @param contentPendingIntent Интент для открытия AlarmActivity при нажатии на уведомление.
     * @param fullScreenIntent Интент для открытия AlarmActivity при запуске уведомления.
     * @param action Интент для кнопки в уведомлении.
     */
    fun createNotification(
        channelId: String,
        title: String,
        message: String,
        smallIcon: Int = R.drawable.ic_launcher_foreground, //TODO need icon
        largeIcon: Int = R.drawable.ic_launcher_foreground, //TODO need icon
        priority: Int = NotificationCompat.PRIORITY_HIGH,
        contentPendingIntent: PendingIntent,
        fullScreenIntent: PendingIntent? = null,
        actions: List<Action> = emptyList(),
    ): Notification {
        return NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(smallIcon)
            .setContentTitle(title)
            .setLargeIcon(BitmapFactory.decodeResource(appContext.resources, largeIcon))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(priority)
            .setContentIntent(contentPendingIntent)
            .run {
                if (fullScreenIntent != null) {
                    setFullScreenIntent(fullScreenIntent, true)
                }
                if (actions.isNotEmpty()) {
                    actions.forEach { action ->
                        addAction(action.icon, action.title, action.intent)
                    }
                }
                this
            }
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    }

    fun sendNotification(notificationId: Int, notification: Notification) {
        if (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
        }
    }

    /**
     * Создает канал уведомлений (требуется для Android 8.0 и выше).
     *
     * @param channelId Идентификатор канала.
     * @param channelName Имя канала.
     * @param importance Важность канала (NotificationManager.IMPORTANCE_*).
     */
    fun createNotificationChannel(
        channelId: String,
        channelName: String,
        importance: Int = NotificationManager.IMPORTANCE_DEFAULT,
        descriptionChannel: String = channelName,
        lockscreenVisibilityChannel: Int = Notification.VISIBILITY_PRIVATE,
        isAlarm: Boolean = false,
    ) {
        val channel = NotificationChannel(
            channelId,
            channelName,
            importance
        ).apply {
            enableVibration(true)
            description = descriptionChannel
            lockscreenVisibility = lockscreenVisibilityChannel

            when (isAlarm) {
                true -> setSound(null, null)
                false -> {
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()

                    setSound(
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                        audioAttributes
                    )
                }
            }
        }
        val notificationManager: NotificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    data class Action(
        val icon: Int,
        val title: String,
        val intent: PendingIntent? = null,
    )

    companion object {
        const val CHANNEL_NOTIFICATIONS_ID = "channel_id_notifications"
    }
}