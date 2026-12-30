package wiki.ecohub.modules.leaderboards.leaderboard

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID
import wiki.ecohub.modules.leaderboards.value.KeyLeaderboardValueProvider

/**
 * The write hook is what lets the full database sweep be demoted from the refresh mechanism to a
 * rare reconcile, so its contract is pinned independently of the scheduling around it.
 */
class WriteHookTests {
    companion object {
        /** Constructing a [PersistentDataKey] registers it through the eco singleton. */
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            mockkObject(Eco)
            every { Eco.get() } returns mockk(relaxed = true)
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val config = mockk<ConfigYml>()
    private val scheduler = mockk<Scheduler>()
    private val async = mockk<AsyncTaskContext>()
    private val plugin = mockk<EcoPlugin>()

    init {
        every { plugin.configYml } returns config
        every { plugin.getID() } returns "test"
        every { plugin.scheduler } returns scheduler
        every { scheduler.async() } returns async

        every { config.getBool("leaderboards.enabled") } returns true
        every { config.getInt("leaderboards.max-entries") } returns -1
        every { config.getBool("leaderboards.shared-tie-ranks") } returns false
        every { config.getInt("leaderboards.exact-rank-cutoff") } returns 0
        every { config.getInt("leaderboards.percent-decimal-places") } returns 1
    }

    private val alice: UUID = UUID.randomUUID()

    private var counter = 0

    private fun key(default: Int = 1) = PersistentDataKey(
        namespacedKeyOf(namespace = "writehook", key = "level_${counter++}"),
        PersistentDataKeyType.INT,
        default
    )

    private fun serviceRanking(key: PersistentDataKey<*>): LeaderboardService {
        val service = LeaderboardService(plugin)
        service.register(plugin, "board", KeyLeaderboardValueProvider(key))
        return service
    }

    private fun cached(service: LeaderboardService, uuid: UUID) =
        service.get("test:board")?.cachedValue(uuid)

    @Test
    @DisplayName("a write to a ranked key updates the cached value")
    fun `write ranked key updates`() {
        val key = key()
        val service = serviceRanking(key)

        service.onValueWritten(alice, key, 7)

        assertEquals(7.0, cached(service, alice))
    }

    @Test
    @DisplayName("a write at the key default leaves the player unranked")
    fun `write at key default leaves`() {
        val key = key(default = 1)
        val service = serviceRanking(key)

        service.onValueWritten(alice, key, 1)

        assertNull(cached(service, alice))
    }

    @Test
    @DisplayName("a write that drops a player back to the default removes them from the cache")
    fun `write drops player back`() {
        val key = key(default = 1)
        val service = serviceRanking(key)

        service.onValueWritten(alice, key, 7)
        service.onValueWritten(alice, key, 1)

        assertNull(cached(service, alice))
    }

    @Test
    @DisplayName("a write to a key nothing ranks is ignored")
    fun `write key nothing ranks`() {
        val key = key()
        val service = serviceRanking(key)

        service.onValueWritten(alice, key(), 7)

        assertNull(cached(service, alice))
    }

    @Test
    @DisplayName("a write when leaderboards are disabled is ignored")
    fun `write leaderboards disabled`() {
        val key = key()
        val service = serviceRanking(key)

        every { config.getBool("leaderboards.enabled") } returns false

        service.onValueWritten(alice, key, 7)

        assertNull(cached(service, alice))
    }

    @Test
    @DisplayName("a write marks the leaderboard dirty so the next sort publishes it")
    fun `write marks leaderboard dirty`() {
        val key = key()
        val service = serviceRanking(key)

        service.onValueWritten(alice, key, 7)

        assertEquals(true, service.get("test:board")?.values?.isDirty)
    }

    @Test
    @DisplayName("a custom provider leaderboard has no cache to write into")
    fun `custom provider leaderboard`() {
        val service = LeaderboardService(plugin)
        service.register(plugin, "custom") { emptyMap() }

        assertNull(service.get("test:custom")?.values)
    }

    @Test
    @DisplayName("unregistering stops a leaderboard from being fed by the hook")
    fun `unregistering stops`() {
        val key = key()
        val service = serviceRanking(key)
        val board = service.get("test:board")

        service.unregisterAll(plugin)
        service.onValueWritten(alice, key, 7)

        assertNull(board?.cachedValue(alice))
    }

    /**
     * Implementation notes:
     * - `board.values!!.put(alice, 9.0)`: Simulates a write landing after the sort read the values but before it finished: the
     *   dirty flag must survive, or the new value is stranded until something else changes.
     */
    @Test
    @DisplayName("a write landing during a sort is published by the next sort, not lost")
    fun `write landing during sort`() {
        val key = key(default = 0)
        val service = serviceRanking(key)
        val board = service.get("test:board")!!

        service.onValueWritten(alice, key, 5)
        service.sortDirty()

        board.values!!.put(alice, 9.0)

        service.sortDirty()

        assertEquals(9.0, board.getSnapshot().getEntry(1)?.value)
    }
}
