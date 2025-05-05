package com.kegel.men.exercises

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.AndroidApp
import app.App

class MainActivity : ComponentActivity() {
    private val ruStoreManager = AndroidApp.INSTANCE.ruStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            ruStoreManager.onNewIntent(intent)
        }

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        ruStoreManager.onNewIntent(intent)
    }

    private fun isInstalledFromRuStore(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val installSourceInfo = packageManager.getInstallSourceInfo(packageName)
            installSourceInfo.installingPackageName == "ru.vk.store"
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstallerPackageName(packageName) == "ru.vk.store"
        }
    }
}