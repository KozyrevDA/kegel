package analytics

// No arbitrary payloads, account IDs, questionnaire answers or workout details.
internal enum class Event(val code: String, val attribution: Boolean = false) {
    INTRO("onboarding_start", true),
    QUARTER("onboarding_25"),
    HALF("onboarding_50"),
    THREE_QUARTERS("onboarding_75"),
    READY("onboarding_complete", true),
    PLAN("plan_ready"),
    OFFER("paywall_open", true),
    NO_PRICES("prices_unavailable"),
    MONTH("select_month"),
    YEAR("select_year"),
    FOREVER("select_lifetime"),
    CHECKOUT("checkout_start", true),
    CANCEL("checkout_cancel"),
    FAILURE("checkout_error"),
    RESTORED("access_restored"),
    SUCCESS("checkout_success", true),
    FIRST_USE("first_use", true),
    FIRST_COMPLETE("first_completion", true)
}

internal object Funnel {
    var send: (Event) -> Unit = {}
    var consent: (() -> Boolean)? = null
    var changeConsent: (Boolean) -> Unit = {}
    fun track(event: Event) { runCatching { send(event) } }

    fun step(page: Int) {
        when (page) {
            0 -> track(Event.INTRO)
            5 -> track(Event.QUARTER)
            10 -> track(Event.HALF)
            15 -> track(Event.THREE_QUARTERS)
        }
    }
}

internal fun Event.oncePerInstall() = when (this) {
    Event.INTRO, Event.QUARTER, Event.HALF, Event.THREE_QUARTERS, Event.READY,
    Event.PLAN, Event.FIRST_USE, Event.FIRST_COMPLETE -> true
    else -> false
}
