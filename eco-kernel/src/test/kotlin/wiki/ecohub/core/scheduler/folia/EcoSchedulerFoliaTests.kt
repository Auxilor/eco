package wiki.ecohub.core.scheduler.folia

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler
import io.papermc.paper.threadedregions.scheduler.RegionScheduler
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin

@Suppress("DEPRECATION")
internal class EcoSchedulerFoliaTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var global: GlobalRegionScheduler
    private lateinit var region: RegionScheduler
    private lateinit var async: AsyncScheduler
    private lateinit var world: World

    @BeforeEach
    fun setUp() {
        plugin = mockk(relaxed = true)
        global = mockk(relaxed = true)
        region = mockk(relaxed = true)
        async = mockk(relaxed = true)
        world = mockk(relaxed = true)
        mockkStatic(Bukkit::class)
        every { Bukkit.getGlobalRegionScheduler() } returns global
        every { Bukkit.getRegionScheduler() } returns region
        every { Bukkit.getAsyncScheduler() } returns async
        every { global.run(any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { global.runAtFixedRate(any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { region.run(any(), any<World>(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    @DisplayName("a location resolves to its chunk")
    fun `location resolves chunk`() {
        val location = mockk<Location>(relaxed = true)
        every { location.world } returns world
        every { location.x } returns 35.0
        every { location.z } returns -20.0

        EcoSchedulerFolia(plugin).atLocation(location).run { }

        verify { region.run(plugin, world, 2, -2, any()) }
    }

    @Test
    @DisplayName("chunk coordinates are used directly")
    fun `chunk coordinates used`() {
        EcoSchedulerFolia(plugin).atChunk(world, chunkX = 4, chunkZ = 9).run { }

        verify { region.run(plugin, world, 4, 9, any()) }
    }

    @Test
    fun `the global context is reused`() {
        val scheduler = EcoSchedulerFolia(plugin)

        Assertions.assertSame(scheduler.global(), scheduler.global())
    }

    @Test
    fun `the async context is reused`() {
        val scheduler = EcoSchedulerFolia(plugin)

        Assertions.assertSame(scheduler.async(), scheduler.async())
    }

    @Test
    @DisplayName("cancel all cancels registered tasks")
    fun `cancel all cancels registered`() {
        val handle = mockk<ScheduledTask>(relaxed = true)
        every { global.runAtFixedRate(any(), any(), any(), any()) } returns handle
        val scheduler = EcoSchedulerFolia(plugin)
        scheduler.global().runTimer(Runnable { }, 1L, 1L)

        scheduler.cancelAll()

        verify { handle.cancel() }
    }

    @Test
    @DisplayName("cancel all also asks folia to cancel plugin tasks")
    fun `cancel all also asks folia`() {
        val scheduler = EcoSchedulerFolia(plugin)

        scheduler.cancelAll()

        verify { global.cancelTasks(plugin) }
        verify { async.cancelTasks(plugin) }
    }
}
