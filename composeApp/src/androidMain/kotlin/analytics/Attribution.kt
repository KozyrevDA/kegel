package analytics

import android.app.Application
import android.util.Log
import com.kegel.men.exercises.BuildConfig
import getFirebaseKMP
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import java.security.MessageDigest

internal class Attribution(private val app: Application) {
    private val prefs = app.getSharedPreferences("ad_measurement", 0)
    private val firebase by lazy { getFirebaseKMP() }
    private val sdkKey by lazy {
        BuildConfig.KEGEL_APPMETRICA_KEY.ifBlank {
            if (BuildConfig.DEBUG && BuildConfig.ATTRIBUTION_TEST) {
                try {
                    app.assets.open("kegel-attribution-test.txt").bufferedReader().use { it.readText().trim() }
                } catch (_: java.io.IOException) { "" }
            } else ""
        }
    }
    private var active = false

    fun install() {
        Funnel.send = ::report
        if (sdkKey.isEmpty()) return
        Funnel.consent = { prefs.getBoolean("allowed", false) }
        Funnel.changeConsent = { allowed ->
            prefs.edit().putBoolean("allowed", allowed).apply()
            configure(allowed)
        }
        configure(prefs.getBoolean("allowed", false))
    }

    private fun configure(allowed: Boolean) {
        if (BuildConfig.DEBUG && !BuildConfig.ATTRIBUTION_TEST) return
        runCatching {
            if (allowed && !active) {
                val config = AppMetricaConfig.newConfigBuilder(sdkKey)
                    .withLocationTracking(false)
                    .withAppOpenTrackingEnabled(false)
                    .withRevenueAutoTrackingEnabled(false)
                    .withCrashReporting(false)
                    .withNativeCrashReporting(false)
                    .withSessionsAutoTrackingEnabled(true)
                    .build()
                AppMetrica.activate(app, config)
                active = true
            }
            if (active) {
                AppMetrica.setDataSendingEnabled(allowed)
                AppMetrica.setAdvIdentifiersTracking(allowed)
            }
        }.onFailure { Log.w("KegelEvents", "Attribution unavailable") }
    }

    @Synchronized private fun report(event: Event) {
        val once = event.oncePerInstall()
        val key = event.code
        if (!once || !prefs.getBoolean("internal_" + key, false)) {
            if (BuildConfig.DEBUG) Log.d("KegelEvents", key)
            else runCatching { firebase.reportEvent(key) }
            if (once) prefs.edit().putBoolean("internal_" + key, true).apply()
        }
        if (BuildConfig.DEBUG && event == Event.SUCCESS) return
        if (!active || !event.attribution || !prefs.getBoolean("allowed", false)) return
        if (once && prefs.getBoolean("ads_" + key, false)) return
        AppMetrica.reportEvent(key)
        if (once) prefs.edit().putBoolean("ads_" + key, true).apply()
    }
}

internal class InvoiceFilter(private val claim: (String) -> Boolean) {
    fun accept(invoice: String?, sandbox: Boolean): Boolean {
        if (sandbox || invoice.isNullOrBlank()) return false
        val digest = MessageDigest.getInstance("SHA-256").digest(invoice.toByteArray())
        return claim(digest.joinToString("") { "%02x".format(it) })
    }
}
