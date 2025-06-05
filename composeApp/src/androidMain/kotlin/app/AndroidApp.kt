package app

import AndroidSharedPreferences
import android.app.Application
import android.app.Notification
import com.kegel.men.exercises.R
import features.billing.rustore.RuStoreManager
import features.notifications.NotificationManager

class AndroidApp : Application() {
    private val sharedPreferences = AndroidSharedPreferences(this)
    lateinit var ruStoreManager: RuStoreManager
        private set

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        ruStoreManager = RuStoreManager(
            appContext = this,
            sharedPreferences = sharedPreferences
        )
        createChannelsAndroid()
    }

    private fun createChannelsAndroid() {
        if (sharedPreferences.getNotificationChannelsExist())
            return

        NotificationManager(this).createNotificationChannel(
            channelId = NotificationManager.CHANNEL_NOTIFICATIONS_ID,
            channelName = getString(R.string.channel_notification_name),
            descriptionChannel = getString(R.string.channel_notification_desc),
            importance = android.app.NotificationManager.IMPORTANCE_HIGH,
            lockscreenVisibilityChannel = Notification.VISIBILITY_PUBLIC
        )

        sharedPreferences.putNotificationChannelsExist(true)
    }

    companion object {
        lateinit var INSTANCE: AndroidApp
            private set
    }
}