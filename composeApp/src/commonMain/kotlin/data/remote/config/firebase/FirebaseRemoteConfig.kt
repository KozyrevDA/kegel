package data.remote.config.firebase

import FirebaseKMP
import data.remote.config.RemoteConfig

private const val SUBSCRIPTION_AFTER_DAY = "subscription_after_day"

class FirebaseRemoteConfig(private val firebaseKMP: FirebaseKMP) : RemoteConfig {
    override fun getSubscriptionAfterDay() = firebaseKMP.getRemoteConfigLong(SUBSCRIPTION_AFTER_DAY)
}