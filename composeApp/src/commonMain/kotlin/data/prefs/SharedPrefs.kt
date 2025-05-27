package data.prefs

import SharedPreferences
import getSharedPreferences

private const val FIRST_LAUNCH_APP = "first_launch_app"

class SharedPrefs(private val prefs: SharedPreferences = getSharedPreferences()) {
    fun putFirstLaunchApp(value: Boolean) {
        prefs.putBool(FIRST_LAUNCH_APP, value)
    }

    fun isFirstLaunchApp(): Boolean {
        return prefs.getBool(FIRST_LAUNCH_APP, true)
    }
}