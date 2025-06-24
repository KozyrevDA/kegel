import co.touchlab.crashkios.crashlytics.enableCrashlytics
import co.touchlab.crashkios.crashlytics.setCrashlyticsUnhandledExceptionHook
import cocoapods.FirebaseAnalytics.FIRAnalytics
import cocoapods.FirebaseCore.FIRApp
import kotlinx.cinterop.ExperimentalForeignApi

class IOSFirebaseKMP : FirebaseKMP {
    @ExperimentalForeignApi
    override fun initialize() {
        if (FIRApp.allApps() != null)
            return

        FIRApp.configure()
        enableCrashlytics()
        setCrashlyticsUnhandledExceptionHook()
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun reportEvent(eventName: String) {
        runCatching {
            FIRAnalytics.logEventWithName(eventName, null)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun reportEvent(eventName: String, parameters: Map<String, Any>) {
        kotlin.runCatching {
            FIRAnalytics.logEventWithName(
                name = eventName,
                parameters = parameters.mapKeys { it.key as? Any }
            )
        }
    }

    override fun getRemoteConfigLong(key: String): Long? = null
}

actual fun getFirebaseKMP(): FirebaseKMP = IOSFirebaseKMP()