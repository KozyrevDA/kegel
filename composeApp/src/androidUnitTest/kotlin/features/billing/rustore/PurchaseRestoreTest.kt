package features.billing.rustore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PurchaseRestoreTest {
    private val unavailable = Result.failure<List<String>>(Exception("offline"))
    private val empty = Result.success(emptyList<String>())
    private val active = Result.success(listOf("active"))
    private val expired = Result.success(listOf("expired"))

    private fun access(pay: Result<List<String>>, legacy: Result<List<String>>) =
        mergePurchaseResults(pay, legacy) { it == "active" }.getOrNull()?.contains("active")

    @Test fun legacySurvivesPayFailure() = assertEquals(true, access(unavailable, active))
    @Test fun paySurvivesLegacyFailure() = assertEquals(true, access(active, unavailable))
    @Test fun partialResponseCannotRevoke() {
        assertNull(access(unavailable, expired))
        assertNull(access(empty, unavailable))
        assertNull(access(unavailable, unavailable))
    }
    @Test fun completeResponseCanRevoke() = assertEquals(false, access(expired, empty))
    @Test fun bothSourcesArePreserved() {
        assertEquals(listOf("expired", "active"),
            mergePurchaseResults(expired, active) { it == "active" }.getOrThrow())
    }
}
