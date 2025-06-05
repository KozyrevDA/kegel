package com.kegel.men.exercises

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import app.AndroidApp
import app.App
import app.Constants.VERSION_CODE_ANDROID_15
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import ui.theme.White

class MainActivity : FragmentActivity() {
    private val ruStoreManager = AndroidApp.INSTANCE.ruStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeDarkIcons()

        if (savedInstanceState == null) {
            ruStoreManager.onNewIntent(intent)
        }

        setContent {
            ApplyUiColors()
            KeepScreenOn()
            App(onHideNav = ::manageBottomNav)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        ruStoreManager.onNewIntent(intent)
    }

    private fun manageBottomNav(isHide: Boolean) {
        if (isHide) {
            enableEdgeToEdgeLightIcons()
            hideNavAndroid()
        } else {
            enableEdgeToEdgeDarkIcons()
            showNavAndroid()
        }
    }

    private fun hideNavAndroid() {
        if (Build.VERSION.SDK_INT >= VERSION_CODE_ANDROID_15) {
            val controller = window.insetsController
            controller?.hide(WindowInsets.Type.navigationBars())
            controller?.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            @Suppress("DEPRECATION")
            window.setDecorFitsSystemWindows(true)
            val controller = window.insetsController
            controller?.hide(WindowInsets.Type.navigationBars())
            controller?.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            WindowCompat.setDecorFitsSystemWindows(window, true)
            window.decorView.apply {
                @Suppress("DEPRECATION")
                systemUiVisibility =
                    (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
            }
        }
    }

    private fun showNavAndroid() {
        if (Build.VERSION.SDK_INT >= VERSION_CODE_ANDROID_15) {
            val controller = window.insetsController
            controller?.show(WindowInsets.Type.navigationBars())
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val controller = window.insetsController
            controller?.show(WindowInsets.Type.navigationBars())
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                    )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    private fun enableEdgeToEdgeDarkIcons() {
        if (Build.VERSION.SDK_INT >= VERSION_CODE_ANDROID_15) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(White.toArgb(), White.toArgb())
            )
        }
    }

    private fun enableEdgeToEdgeLightIcons() {
        if (Build.VERSION.SDK_INT >= VERSION_CODE_ANDROID_15) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(White.toArgb())
            )
        }
    }

    @Composable
    private fun ApplyUiColors() {
        val sysUiController = rememberSystemUiController()

        if (Build.VERSION.SDK_INT < VERSION_CODE_ANDROID_15) {
            SideEffect {
                sysUiController.setStatusBarColor(color = White, darkIcons = true)
                sysUiController.setNavigationBarColor(color = White, darkIcons = true)
            }
        }
    }
}