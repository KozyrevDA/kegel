package app

import android.app.Application

class AndroidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
    }

    companion object {
        lateinit var INSTANCE: AndroidApp
            private set
    }
}