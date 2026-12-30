package wiki.ecohub.data.storage

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max

private const val THREADS = 2

private const val TASKS = 16

class PersistentDataHandlerTest {
    /**
     * Implementation notes:
     * - `Thread.sleep(20)`: Hold the thread so overlapping tasks are actually concurrent
     * - `Assertions.assertTrue(peak.get() <= THREADS)`: An unbounded pool starts a thread per queued task, so a bulk write ends up with
     *   thousands of threads fighting over a handful of connections.
     */
    @Test
    @DisplayName("executor never runs more tasks than it has threads")
    fun `executor never runs more tasks`() {
        val running = AtomicInteger()
        val peak = AtomicInteger()
        val done = CountDownLatch(TASKS)

        val handler = object : PersistentDataHandler("test", THREADS) {
            override fun getSavedUUIDs(): Set<UUID> = emptySet()

            override fun doSave() {
                peak.accumulateAndGet(running.incrementAndGet(), ::max)

                try {
                    Thread.sleep(20)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                } finally {
                    running.decrementAndGet()
                    done.countDown()
                }
            }
        }

        repeat(TASKS) {
            handler.save()
        }

        Assertions.assertTrue(done.await(30, TimeUnit.SECONDS), "tasks did not complete")

        Assertions.assertTrue(peak.get() <= THREADS) {
            "ran ${peak.get()} tasks at once with only $THREADS threads"
        }
    }
}
