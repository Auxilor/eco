package wiki.ecohub.modules.leaderboards.leaderboard

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import wiki.ecohub.modules.leaderboards.playerbase.TallyProvider
import wiki.ecohub.modules.leaderboards.value.KeyLeaderboardValueProvider
import wiki.ecohub.modules.leaderboards.value.LeaderboardValueProvider

/**
 * Covers the parts of [LeaderboardService] that do not need a running server: the config
 * reads, the enabled switch, and the start/stop task handling.
 */
class LeaderboardServiceConfigTests {
    private val config = mockk<ConfigYml>()
    private val async = mockk<AsyncTaskContext>()
    private val scheduler = mockk<Scheduler>()
    private val plugin = mockk<EcoPlugin>()

    init {
        every { plugin.configYml } returns config
        every { plugin.getID() } returns "test"
        every { plugin.scheduler } returns scheduler
        every { scheduler.async() } returns async

        every { config.getBool("leaderboards.enabled") } returns true
        every { config.getInt("leaderboards.refresh-interval") } returns 60
        every { config.getInt("leaderboards.initial-delay") } returns 1
        every { config.getInt("leaderboards.exact-rank-cutoff") } returns 0
        every { config.getInt("leaderboards.max-entries") } returns -1
        every { config.getBool("leaderboards.shared-tie-ranks") } returns false
        every { config.getInt("leaderboards.percent-decimal-places") } returns 1
        every { config.getInt("leaderboards.sort-interval") } returns 5
        every { config.getInt("leaderboards.max-reconcile-overlay") } returns 10_000
    }

    private fun service() = LeaderboardService(plugin)

    @Test
    @DisplayName("defaults are read from the config")
    fun `defaults read from config`() {
        val service = service()

        assertTrue(service.enabled)
        assertEquals(60L, service.refreshInterval)
        assertEquals(1L, service.initialDelay)
        assertEquals(0, service.exactRankCutoff)
        assertEquals(-1, service.maxEntries)
        assertEquals(1, service.percentDecimalPlaces)
    }

    @Test
    @DisplayName("config changes are picked up without restarting the service")
    fun `config changes picked up`() {
        val service = service()

        every { config.getInt("leaderboards.max-entries") } returns 100

        assertEquals(100, service.maxEntries)
    }

    @Test
    @DisplayName("a negative initial delay becomes no delay")
    fun `negative initial delay becomes`() {
        every { config.getInt("leaderboards.initial-delay") } returns -5

        assertEquals(0L, service().initialDelay)
    }

    @Test
    @DisplayName("starting when disabled schedules nothing")
    fun `starting disabled schedules`() {
        every { config.getBool("leaderboards.enabled") } returns false

        service().start()

        verify(exactly = 0) { scheduler.async() }
    }

    /**
     * Implementation notes:
     * - `val future = service().refreshAll()`: Eco.get() is null outside a server, so anything that actually reached the data
     *   handler would complete this future exceptionally rather than returning null.
     */
    @Test
    @DisplayName("refreshing when disabled never scans the playerbase")
    fun `refreshing disabled never`() {
        every { config.getBool("leaderboards.enabled") } returns false

        val future = service().refreshAll()

        assertTrue(future.isDone)
        assertFalse(future.isCompletedExceptionally)
        assertEquals(Unit, future.getNow(null))
    }

    @Test
    @DisplayName("refreshing when disabled never scans the playerbase, tallies included")
    fun `refreshing never scans`() {
        every { config.getBool("leaderboards.enabled") } returns false

        val service = service()
        val scanned = AtomicInteger()

        service.registerTally(plugin, "jobs") { scanned.incrementAndGet(); emptyMap() }

        val future = service.refreshAll()

        assertTrue(future.isDone)
        assertFalse(future.isCompletedExceptionally)
        assertEquals(0, scanned.get())
    }

    /**
     * Implementation notes:
     * - `for (i in 1..2)`: Two of each, so a per-item enumeration would show up as four rather than one.
     */
    @Test
    @DisplayName("one sweep enumerates the playerbase exactly once for leaderboards and tallies")
    fun `one sweep enumerates`() {
        val eco = mockk<Eco>()
        val enumerations = AtomicInteger()
        val uuids = setOf(UUID.randomUUID(), UUID.randomUUID())

        mockkObject(Eco)

        try {
            every { Eco.get() } returns eco
            every { eco.getSavedProfileUUIDs() } answers {
                enumerations.incrementAndGet()
                uuids
            }

            val service = service()

            val boardCalls = AtomicInteger()
            val tallyCalls = AtomicInteger()

            for (i in 1..2) {
                service.register(plugin, "board$i", LeaderboardValueProvider {
                    boardCalls.incrementAndGet()
                    emptyMap()
                })

                service.registerTally(plugin, "tally$i", TallyProvider { element ->
                    tallyCalls.incrementAndGet()
                    mapOf("bucket" to element.size)
                })
            }

            service.refreshAll().join()

            assertEquals(1, enumerations.get())
            assertEquals(2, boardCalls.get())
            assertEquals(2, tallyCalls.get())

            assertEquals(2, service.getTally("test:tally1")?.getCount("bucket"))
        } finally {
            unmockkObject(Eco)
        }
    }

    @Test
    @DisplayName("unregistering a plugin clears its tallies too")
    fun `unregistering plugin clears`() {
        val eco = mockk<Eco>()
        val uuids = setOf(UUID.randomUUID())

        mockkObject(Eco)

        try {
            every { Eco.get() } returns eco
            every { eco.getSavedProfileUUIDs() } returns uuids

            val service = service()
            val tally = service.registerTally(plugin, "jobs") { mapOf("miner" to it.size) }

            service.refreshAll().join()

            assertEquals(1, tally.getCount("miner"))

            service.unregisterAll(plugin)

            assertNull(service.getTally("test:jobs"))
            assertTrue(service.tallies().isEmpty())
            assertEquals(0, tally.getCount("miner"))
        } finally {
            unmockkObject(Eco)
        }
    }

    /**
     * Implementation notes:
     * - `val firstSort = mockk<EcoTask>(relaxed = true)`: Two timers per start now -- the sort tick and the reconcile sweep -- so a restart has
     *   two handles to cancel, not one.
     * - `verify(exactly = 1) { firstStartup.cancel() }`: The queued startup load is cancelled too, or a reload would leave a sweep nothing can
     *   stop still waiting to fire.
     */
    @Test
    @DisplayName("restarting cancels the previous tasks")
    fun `restarting cancels previous`() {
        val firstSort = mockk<EcoTask>(relaxed = true)
        val firstReconcile = mockk<EcoTask>(relaxed = true)
        val secondSort = mockk<EcoTask>(relaxed = true)
        val secondReconcile = mockk<EcoTask>(relaxed = true)

        every {
            async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>())
        } returnsMany listOf(firstSort, firstReconcile, secondSort, secondReconcile)

        val firstStartup = mockk<EcoTask>(relaxed = true)
        val secondStartup = mockk<EcoTask>(relaxed = true)

        every {
            async.runLater(any<Runnable>(), any(), any<TimeUnit>())
        } returnsMany listOf(firstStartup, secondStartup)

        val service = service()

        service.start()
        service.start()

        verify(exactly = 1) { firstStartup.cancel() }

        verify(exactly = 1) { firstSort.cancel() }
        verify(exactly = 1) { firstReconcile.cancel() }
        verify(exactly = 0) { secondSort.cancel() }
        verify(exactly = 0) { secondReconcile.cancel() }

        service.stop()

        verify(exactly = 1) { secondSort.cancel() }
        verify(exactly = 1) { secondReconcile.cancel() }
    }

    /**
     * Implementation notes:
     * - `verify(exactly = 1)`: One-shot at the initial delay: this is what populates the caches on boot, and on a
     *   server with reconciliation off it is the only database read there ever is.
     */
    @Test
    @DisplayName("the startup load runs once on the async context in seconds")
    fun `startup load runs once async`() {
        every {
            async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>())
        } returns mockk(relaxed = true)

        every { async.runLater(any<Runnable>(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)

        service().start()

        verify(exactly = 1) {
            async.runLater(any<Runnable>(), 1L, TimeUnit.SECONDS)
        }
    }

    /**
     * Implementation notes:
     * - `val keys = (1..3).map`: Three keys, so a per-key read would show up as three calls rather than one.
     */
    @Test
    @DisplayName("a sweep reads every key-backed leaderboard in one batched call")
    fun `sweep reads key-backed`() {
        val eco = mockk<Eco>(relaxed = true)
        val uuids = setOf(UUID.randomUUID(), UUID.randomUUID())

        mockkObject(Eco)

        try {
            every { Eco.get() } returns eco
            every { eco.getSavedProfileUUIDs() } returns uuids

            val batchedCalls = AtomicInteger()
            val perKeyCalls = AtomicInteger()
            val batchedKeys = HashSet<PersistentDataKey<*>>()

            every { eco.readAllProfileValuesForKeys(any(), any()) } answers {
                batchedCalls.incrementAndGet()
                batchedKeys.addAll(secondArg<Collection<PersistentDataKey<*>>>())
                emptyMap()
            }

            every { eco.readAllProfileValues(any(), any<PersistentDataKey<Any>>()) } answers {
                perKeyCalls.incrementAndGet()
                emptyMap()
            }

            val service = service()

            val keys = (1..3).map { element ->
                PersistentDataKey(
                    namespacedKeyOf(namespace = "sweeptest", key = "key_$element"),
                    PersistentDataKeyType.INT,
                    0
                )
            }

            for ((index, key) in keys.withIndex()) {
                service.register(plugin, "board_$index", KeyLeaderboardValueProvider(key))
            }

            service.refreshAll().join()

            assertEquals(1, batchedCalls.get())
            assertEquals(0, perKeyCalls.get())
            assertEquals(keys.toSet(), batchedKeys)
        } finally {
            unmockkObject(Eco)
        }
    }

    /**
     * Implementation notes:
     * - `service.register(plugin, "custom", LeaderboardValueProvider`: A custom provider is opaque, so it cannot be batched -- but it must not be dropped
     *   from the sweep just because the key-backed ones now take a different path.
     */
    @Test
    @DisplayName("a custom provider leaderboard is still refreshed alongside batched ones")
    fun `custom provider leaderboard`() {
        val eco = mockk<Eco>(relaxed = true)
        val uuids = setOf(UUID.randomUUID())

        mockkObject(Eco)

        try {
            every { Eco.get() } returns eco
            every { eco.getSavedProfileUUIDs() } returns uuids
            every { eco.readAllProfileValuesForKeys(any(), any()) } returns emptyMap()

            val service = service()
            val customCalls = AtomicInteger()

            service.register(plugin, "custom", LeaderboardValueProvider {
                customCalls.incrementAndGet()
                emptyMap()
            })

            service.register(
                plugin,
                "keyed",
                KeyLeaderboardValueProvider(
                    PersistentDataKey(
                        namespacedKeyOf(namespace = "sweeptest", key = "keyed"),
                        PersistentDataKeyType.INT,
                        0
                    )
                )
            )

            service.refreshAll().join()

            assertEquals(1, customCalls.get())
        } finally {
            unmockkObject(Eco)
        }
    }

    /**
     * Implementation notes:
     * - `service.start()`: An eco reload cancels the queued refresh and starts the service again. The scheduler
     *   here never runs a task by itself, so the cancelled refresh is simply never run.
     */
    @Test
    @DisplayName("a refresh cancelled by a reload does not block the next one")
    fun `cancelled refresh is requeued`() {
        val eco = mockk<Eco>(relaxed = true)
        val delayed = mutableListOf<Runnable>()

        mockkObject(Eco)

        try {
            every { Eco.get() } returns eco
            every { async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)
            every { async.runLater(capture(delayed), any(), any<TimeUnit>()) } returns mockk(relaxed = true)

            val service = service()

            service.start()
            delayed.single().run()

            service.register(plugin, "first", LeaderboardValueProvider { emptyMap() })
            service.register(plugin, "second", LeaderboardValueProvider { emptyMap() })
            assertEquals(2, delayed.size)

            service.start()
            service.register(plugin, "third", LeaderboardValueProvider { emptyMap() })
            assertEquals(4, delayed.size)
        } finally {
            unmockkObject(Eco)
        }
    }

    @Test
    @DisplayName("a sort interval below one second is raised to one")
    fun `sort interval below one second`() {
        every { config.getInt("leaderboards.sort-interval") } returns 0

        assertEquals(1L, service().sortInterval)
    }

    @Test
    @DisplayName("a negative refresh interval becomes zero rather than going backwards")
    fun `negative refresh interval`() {
        every { config.getInt("leaderboards.refresh-interval") } returns -5

        assertEquals(0L, service().refreshInterval)
    }

    /**
     * Implementation notes:
     * - `verify(exactly = 1) { async.runTimer(any<Runnable>(), any(), any(), an...`: The sort tick, and nothing else recurring.
     * - `verify(exactly = 1) { async.runLater(any<Runnable>(), any(), any<TimeU...`: The startup load still happens, or the caches would never be populated at all.
     */
    @Test
    @DisplayName("a zero refresh interval still loads once at startup but schedules no sweep")
    fun `zero refresh interval loads`() {
        every { config.getInt("leaderboards.refresh-interval") } returns 0
        every { async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)
        every { async.runLater(any<Runnable>(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)

        service().start()

        verify(exactly = 1) { async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>()) }

        verify(exactly = 1) { async.runLater(any<Runnable>(), any(), any<TimeUnit>()) }
    }

    /**
     * Implementation notes:
     * - `verify(exactly = 1) { async.runTimer(runnable = any<Runnable>(), delay...`: Sort tick at the initial delay, reconcile one full interval after it, so the startup
     *   load is not immediately repeated.
     */
    @Test
    @DisplayName("a positive reconcile interval schedules the sweep offset past the startup load")
    fun `positive reconcile interval`() {
        every { config.getInt("leaderboards.refresh-interval") } returns 3600
        every { async.runTimer(any<Runnable>(), any(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)
        every { async.runLater(any<Runnable>(), any(), any<TimeUnit>()) } returns mockk(relaxed = true)

        service().start()

        verify(exactly = 1) { async.runTimer(runnable = any<Runnable>(), delay = 1L, period = 5L, unit = TimeUnit.SECONDS) }
        verify(exactly = 1) { async.runTimer(runnable = any<Runnable>(), delay = 3601L, period = 3600L, unit = TimeUnit.SECONDS) }
    }

    /**
     * Implementation notes:
     * - `service.sortDirty()`: Nothing written, so there is nothing to publish.
     */
    @Test
    @DisplayName("only dirty leaderboards are sorted")
    fun `only dirty leaderboards sorted`() {
        mockkObject(Eco)
        every { Eco.get() } returns mockk(relaxed = true)

        val key = try {
            PersistentDataKey(
                namespacedKeyOf(namespace = "sorttest", key = "level"),
                PersistentDataKeyType.INT,
                0
            )
        } finally {
            unmockkObject(Eco)
        }

        val service = service()
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        service.sortDirty()
        assertEquals(0, board.getSnapshot().trackedPlayers)

        service.onValueWritten(UUID.randomUUID(), key, 5)
        service.sortDirty()

        assertEquals(1, board.getSnapshot().trackedPlayers)
    }

    @Test
    @DisplayName("sorting clears the dirty flag so an unchanged leaderboard is not re-sorted")
    fun `sorting clears dirty flag so`() {
        mockkObject(Eco)
        every { Eco.get() } returns mockk(relaxed = true)

        val key = try {
            PersistentDataKey(
                namespacedKeyOf(namespace = "sorttest", key = "level_clean"),
                PersistentDataKeyType.INT,
                0
            )
        } finally {
            unmockkObject(Eco)
        }

        val service = service()
        val board = service.register(plugin, "board", KeyLeaderboardValueProvider(key))

        service.onValueWritten(UUID.randomUUID(), key, 5)
        service.sortDirty()

        assertFalse(board.values!!.isDirty)
    }
}
