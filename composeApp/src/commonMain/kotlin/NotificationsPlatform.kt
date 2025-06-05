interface NotificationsPlatform {
    fun scheduleReminder()
    fun cancelTodayNotificationIOS()
}

expect fun getNotificationsPlatform(): NotificationsPlatform