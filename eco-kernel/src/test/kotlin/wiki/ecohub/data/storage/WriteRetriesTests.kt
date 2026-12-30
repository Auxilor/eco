package wiki.ecohub.data.storage

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * The old ceiling gave up on a write after roughly 124ms in total, which is shorter than a single
 * contended commit -- so the backoff is pinned rather than left as an expression in a loop.
 */
class WriteRetriesTests {
    @Test
    @DisplayName("the backoff grows exponentially")
    fun `backoff grows exponentially`() {
        assertEquals(4L, retryBackoffMillis(2))
        assertEquals(8L, retryBackoffMillis(3))
        assertEquals(64L, retryBackoffMillis(6))
    }

    @Test
    fun `the backoff is capped`() {
        assertEquals(RETRY_BACKOFF_CEILING_MILLIS, retryBackoffMillis(20))
        assertEquals(RETRY_BACKOFF_CEILING_MILLIS, retryBackoffMillis(Int.MAX_VALUE))
    }

    @Test
    @DisplayName("the total wait is at least a second")
    fun `total wait at least second`() {
        val total = (2..MAX_WRITE_RETRIES).sumOf { retryBackoffMillis(it) }

        assertTrue(total >= 1_000L, "a dropped write should cost at least a second of retrying, was $total")
    }
}
