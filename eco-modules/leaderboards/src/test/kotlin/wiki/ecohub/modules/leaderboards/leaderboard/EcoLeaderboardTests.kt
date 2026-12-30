package wiki.ecohub.modules.leaderboards.leaderboard

import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.Scheduler
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import wiki.ecohub.modules.leaderboards.value.LeaderboardValueProvider

/**
 * Covers the parts of [EcoLeaderboard] that do not need a running server.
 */
class EcoLeaderboardTests {
    private val config = mockk<ConfigYml>()
    private val async = mockk<AsyncTaskContext>()
    private val scheduler = mockk<Scheduler>()
    private val plugin = mockk<EcoPlugin>()

    /**
     * Implementation notes:
     * - `every { config.getInt("leaderboards.exact-rank-cutoff") } returns 1`: Anything past first place is reported as a percentile, so getRank has to divide.
     */
    init {
        every { plugin.configYml } returns config
        every { plugin.getID() } returns "test"
        every { plugin.scheduler } returns scheduler
        every { scheduler.async() } returns async

        every { config.getBool("leaderboards.enabled") } returns true
        every { config.getInt("leaderboards.refresh-interval") } returns 60
        every { config.getInt("leaderboards.initial-delay") } returns 1
        every { config.getInt("leaderboards.exact-rank-cutoff") } returns 1
        every { config.getInt("leaderboards.max-entries") } returns -1
        every { config.getInt("leaderboards.percent-decimal-places") } returns 1
        every { config.getBool("leaderboards.shared-tie-ranks") } returns false
    }

    private val target = UUID.randomUUID()

    // The target always sorts last, so its rank is exactly the size of the uuid set it was
    // built from, and its percentile is always exactly 100%.
    private val provider = LeaderboardValueProvider { uuids ->
        uuids.associateWith { if (it == target) 0.0 else 1.0 }
    }

    private fun leaderboard(): EcoLeaderboard =
        EcoLeaderboard("test:leaderboard", plugin, provider, LeaderboardService(plugin))

    private fun playerbase(size: Int): Set<UUID> =
        (setOf(target) + List(size - 1) { UUID.randomUUID() }).toSet()

    @Test
    @DisplayName("the last position of any playerbase is the hundredth percentile")
    fun `last position any playerbase`() {
        val leaderboard = leaderboard()

        leaderboard.rebuild(playerbase(100), -1)

        assertEquals(100, leaderboard.getPosition(target))
        assertEquals(100.0, leaderboard.getRank(target).percent)
    }

    private val first = UUID.randomUUID()
    private val tiedOne = UUID.randomUUID()
    private val tiedTwo = UUID.randomUUID()
    private val last = UUID.randomUUID()

    private val tiedValues = mapOf(first to 9.0, tiedOne to 5.0, tiedTwo to 5.0, last to 1.0)

    @Test
    fun `ties get own ranks when off`() {
        val leaderboard = leaderboard()

        leaderboard.rebuildFrom(tiedValues, -1)

        assertEquals(listOf(1, 2, 3, 4), leaderboard.getSnapshot().entries.map { it.position })
        assertEquals(4, leaderboard.getPosition(last))
    }

    @Test
    fun `ties share a rank when on`() {
        every { config.getBool("leaderboards.shared-tie-ranks") } returns true
        val leaderboard = leaderboard()

        leaderboard.rebuildFrom(tiedValues, -1)

        assertEquals(1, leaderboard.getPosition(first))
        assertEquals(2, leaderboard.getPosition(tiedOne))
        assertEquals(2, leaderboard.getPosition(tiedTwo))
        assertEquals(4, leaderboard.getPosition(last))
        assertEquals(listOf(1, 2, 2, 4), leaderboard.getSnapshot().entries.map { it.position })
        assertEquals(last, leaderboard.getTop(4)?.uuid)
    }

    /**
     * Implementation notes:
     * - `val swapper = Thread`: Alternates the published snapshot between a hundred-player generation, where the
     *   target ranks 100th of 100, and a two-player generation, where it ranks 2nd of 2. Both
     *   generations put the target in exactly the hundredth percentile, so any percentile
     *   above that can only have come from reading the rank of one generation against the
     *   tracked-player count of another.
     * - `if ((it + 1) % 1_000 == 0)`: getRank reads the cutoff and the decimal places off the mocked config, and
     *   MockK retains every one of those calls for verification. Nothing here verifies
     *   them, so they are dropped as the loop runs rather than being allowed to fill
     *   the heap.
     */
    @Test
    @DisplayName("getRank never mixes a rank and a player count from different snapshots")
    fun `getRank never mixes rank`() {
        val leaderboard = leaderboard()

        val large = playerbase(20)
        val small = playerbase(2)

        leaderboard.rebuild(large, -1)

        val running = AtomicBoolean(true)

        val swapper = Thread {
            while (running.get()) {
                leaderboard.rebuild(small, -1)
                leaderboard.rebuild(large, -1)
            }
        }

        swapper.start()

        try {
            repeat(50_000) { element ->
                val percent = leaderboard.getRank(target).percent

                assertTrue(
                    percent == null || percent <= 100.0,
                    "getRank tore across two snapshots and reported over 100%"
                )

                if ((element + 1) % 1_000 == 0) {
                    clearMocks(config, answers = false, recordedCalls = true)
                }
            }
        } finally {
            running.set(false)
            swapper.join()
        }
    }
}
