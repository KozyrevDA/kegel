package data.prefs

import SharedPreferences
import getSharedPreferences

private const val FIRST_LAUNCH_APP = "first_launch_app"
private const val FIRST_LAUNCH_DATE = "first_launch_date"

class SharedPrefs(private val prefs: SharedPreferences = getSharedPreferences()) {
    fun putFirstLaunchApp(value: Boolean) {
        prefs.putBool(FIRST_LAUNCH_APP, value)
    }

    fun isFirstLaunchApp(): Boolean {
        return prefs.getBool(FIRST_LAUNCH_APP, true)
    }

    fun putFirstLaunchDate(value: Long) {
        prefs.putString(FIRST_LAUNCH_DATE, value.toString())
    }

    fun getFirstLaunchDate(): Long? {
        return prefs.getString(FIRST_LAUNCH_DATE)?.toLongOrNull()
    }
}