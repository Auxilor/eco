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
import java.util.logging.Logger
import wiki.ecohub.modules.leaderboards.playerbase.PlayerbaseValues
import wiki.ecohub.modules.leaderboards.value.KeyLeaderboardValueProvider

/**
 * A write landing between a reconcile's database read and its install is newer than what the read
 * returned. Replacing wholesale would silently revert it, which surfaces as one player's value
 * being wrong roughly once a week -- so the sweep is driven end to end here rather than trusting
 * the unit-level cover on [PlayerbaseValues].
 */
class ReconcileRaceTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            mockkObject(Eco)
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

    /**
     * Implementation notes:
     * - `every { plugin.logger } returns Logger.getLogger("ReconcileRaceTests")`: The failure paths log, and an unstubbed logger on a strict mock throws -- which would
     *   make a test of error handling fail for the wrong reason.
     */
    init {
        every { plugin.configYml } returns config
        every { plugin.getID() } returns "test"
        every { plugin.scheduler } returns scheduler
        every { scheduler.async() } returns async

        every { plugin.logger } returns Logger.getLogger("ReconcileRaceTests")

        every { config.getBool("leaderboards.enabled") } returns true
        every { config.getInt("leaderboards.max-entries") } returns -1
        every { config.getBool("leaderboards.shared-tie-ranks") } returns false
        every { config.getInt("leaderboards.exact-rank-cutoff") } returns 0
        every { config.getInt("leaderboards.percent-decimal-places") } returns 1
        every { config.getInt("leaderboards.max-reconcile-overlay") } returns 10_000
    }

    private val alice: UUID = UUID.randomUUID()
    private val bob: UUID = UUID.randomUUID()

    private var counter = 0

    /**
     * Implementation notes:
     * - `every { eco.readAllProfileValuesForKeys(any(), any()) } answers`: The write lands while the read is in flight: the read has already been started, and
     *   returns the value from *before* the player levelled up.
     * - `assertEquals(1, board.getPosition(alice), "42 outranks 9")`: And the published snapshot reflects it, rather than only the cache.
     */
    @Test
    @DisplayName("a write landing during the sweep survives it")
    fun `write landing during sweep`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice, bob)

        every { eco.readAllProfileValuesForKeys(any(), any()) } answers {
            service.onValueWritten(alice, key, 42)
            mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 5, bob to 9))
        }

        service.refreshAll().join()

        assertEquals(42.0, board.cachedValue(alice), "the newer write must win over the stale read")
        assertEquals(9.0, board.cachedValue(bob), "untouched players come from the read")

        assertEquals(1, board.getPosition(alice), "42 outranks 9")
        assertEquals(2, board.getPosition(bob))
    }

    @Test
    @DisplayName("a player first saved after the playerbase was listed survives the sweep")
    fun `write landing while listing players`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } answers {
            service.onValueWritten(alice, key, 42)
            setOf(bob)
        }
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(bob to 9))

        service.refreshAll().join()

        assertEquals(42.0, board.cachedValue(alice), "the read never asked for this player")
        assertEquals(1, board.getPosition(alice))
        assertEquals(2, board.getPosition(bob))
    }

    @Test
    @DisplayName("a failed listing of players does not leak into the next sweep")
    fun `failed listing leaves leaderboard`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } throws IllegalStateException("connection lost")
        service.refreshAll().join()
        service.onValueWritten(alice, key, 42)

        every { eco.getSavedProfileUUIDs() } returns setOf(alice)
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 50))
        service.refreshAll().join()

        assertEquals(50.0, board.cachedValue(alice))
    }

    @Test
    @DisplayName("a sweep with no concurrent writes installs the database values")
    fun `sweep no concurrent writes`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice)
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 5))

        service.refreshAll().join()

        assertEquals(5.0, board.cachedValue(alice))
        assertEquals(1, board.getSnapshot().trackedPlayers)
    }

    /**
     * Implementation notes:
     * - `assertEquals(1, board.getPosition(alice))`: The startup load has to take effect immediately, or leaderboards would rank nobody
     *   until the first sort tick fired after it.
     */
    @Test
    @DisplayName("a sweep publishes without waiting for the next sort tick")
    fun `sweep publishes without`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice)
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 5))

        service.refreshAll().join()

        assertEquals(1, board.getPosition(alice))
    }

    @Test
    @DisplayName("players at the key default are dropped by the sweep")
    fun `players at key default dropped`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            1
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice, bob)
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 1, bob to 7))

        service.refreshAll().join()

        assertNull(board.cachedValue(alice), "a player on the start level has made no progress")
        assertEquals(1, board.getSnapshot().trackedPlayers, "and is out of the percentile denominator")
    }

    /**
     * Implementation notes:
     * - `every { eco.readAllProfileValuesForKeys(any(), any()) } throws Illegal...`: The database goes away. An empty result is indistinguishable from "nobody has a value",
     *   so a failure must not be allowed to look like one: every leaderboard on the server would
     *   empty at once.
     */
    @Test
    @DisplayName("a failed read leaves the leaderboard on the values it already had")
    fun `failed read leaves leaderboard`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice)
        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 5))

        service.refreshAll().join()
        assertEquals(5.0, board.cachedValue(alice))

        every { eco.readAllProfileValuesForKeys(any(), any()) } throws IllegalStateException("connection lost")

        service.refreshAll().join()

        assertEquals(5.0, board.cachedValue(alice), "a failed read must not wipe the cache")
        assertEquals(1, board.getPosition(alice), "nor the published snapshot")
    }

    /**
     * Implementation notes:
     * - `every { eco.readAllProfileValuesForKeys(any(), any()) } returns`: The database comes back. The abandoned reconcile must not still be holding an overlay
     *   open, or this write would be treated as concurrent with a sweep that never finished.
     */
    @Test
    @DisplayName("a reconcile abandoned by a failed read does not leak into the next one")
    fun `reconcile abandoned by failed`() {
        val eco = mockk<Eco>(relaxed = true)
        every { Eco.get() } returns eco

        val key = PersistentDataKey(
            namespacedKeyOf(namespace = "racetest", key = "level_${counter++}"),
            PersistentDataKeyType.INT,
            0
        )

        val service = LeaderboardService(plugin)
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        every { eco.getSavedProfileUUIDs() } returns setOf(alice)
        every { eco.readAllProfileValuesForKeys(any(), any()) } throws IllegalStateException("connection lost")

        service.refreshAll().join()

        every { eco.readAllProfileValuesForKeys(any(), any()) } returns
                mapOf<PersistentDataKey<*>, Map<UUID, Any>>(key to mapOf(alice to 7))

        service.refreshAll().join()

        assertEquals(7.0, board.cachedValue(alice))
    }
}
