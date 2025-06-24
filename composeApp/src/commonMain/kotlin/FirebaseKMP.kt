interface FirebaseKMP {
    fun initialize()
    fun reportEvent(eventName: String)
    fun reportEvent(eventName: String, parameters: Map<String, Any>)
    fun getRemoteConfigLong(key: String): Long?
}

expect fun getFirebaseKMP(): FirebaseKMP