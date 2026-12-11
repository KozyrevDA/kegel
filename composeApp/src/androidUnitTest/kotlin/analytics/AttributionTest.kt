package analytics

import org.junit.Assert.*
import org.junit.Test

class AttributionTest {
    @Test fun sandboxAndReplaysAreExcluded() {
        val seen = mutableSetOf<String>()
        val filter = InvoiceFilter { seen.add(it) }
        assertFalse(filter.accept("one", true))
        assertFalse(filter.accept(null, false))
        assertTrue(filter.accept("one", false))
        assertFalse(filter.accept("one", false))
        assertTrue(filter.accept("two", false))
        assertTrue(seen.all { it.length == 64 })
    }
    @Test fun advertisingAllowlist() {
        assertEquals(setOf("onboarding_start", "onboarding_complete", "paywall_open",
            "checkout_start", "checkout_success", "first_use", "first_completion"),
            Event.entries.filter { it.attribution }.map { it.code }.toSet())
        assertFalse(Event.RESTORED.attribution)
        assertFalse(Event.SUCCESS.oncePerInstall())
        assertTrue(Event.FIRST_COMPLETE.oncePerInstall())
    }
}
