package app

import AndroidSharedPreferences
import android.app.Application
import features.billing.rustore.RuStoreManager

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
    }

    companion object {
        lateinit var INSTANCE: AndroidApp
            private set
    }
}