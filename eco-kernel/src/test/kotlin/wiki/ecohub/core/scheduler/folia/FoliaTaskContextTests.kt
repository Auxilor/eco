package wiki.ecohub.core.scheduler.folia

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler
import io.papermc.paper.threadedregions.scheduler.RegionScheduler
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.Bukkit
import org.bukkit.World
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.ConcurrentHashMap

internal class FoliaTaskContextTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var global: GlobalRegionScheduler
    private lateinit var region: RegionScheduler
    private lateinit var world: World
    private val registry = ConcurrentHashMap.newKeySet<FoliaEcoTask>()
    private val runnable = Runnable { }

    @BeforeEach
    fun setUp() {
        plugin = mockk(relaxed = true)
        global = mockk(relaxed = true)
        region = mockk(relaxed = true)
        world = mockk(relaxed = true)
        registry.clear()
        mockkStatic(Bukkit::class)
        every { Bukkit.getGlobalRegionScheduler() } returns global
        every { Bukkit.getRegionScheduler() } returns region
        every { global.run(any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { global.runDelayed(any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { global.runAtFixedRate(any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { region.run(any(), any<World>(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { region.runDelayed(any(), any<World>(), any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { region.runAtFixedRate(any(), any<World>(), any(), any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    private fun globalContext() = FoliaGlobalTaskContext(plugin, registry)

    private fun regionContext() =
        FoliaRegionTaskContext(plugin, registry, world, chunkX = 3, chunkZ = 7)

    @Test
    @DisplayName("global run uses the global scheduler")
    fun `global run uses global`() {
        globalContext().run(runnable)

        verify { global.run(plugin, any()) }
    }

    @Test
    @DisplayName("global run later uses a delayed task")
    fun `global run later uses delayed`() {
        globalContext().runLater(runnable, 20L)

        verify { global.runDelayed(plugin, any(), 20L) }
    }

    @Test
    @DisplayName("a delay of zero becomes a next tick task")
    fun `delay zero becomes next tick`() {
        globalContext().runLater(runnable, 0L)

        verify { global.run(plugin, any()) }
        verify(exactly = 0) { global.runDelayed(any(), any(), any()) }
    }

    @Test
    @DisplayName("a negative delay becomes a next tick task")
    fun `negative delay becomes next`() {
        globalContext().runLater(runnable, -5L)

        verify { global.run(plugin, any()) }
    }

    @Test
    @DisplayName("global run timer uses a fixed rate task")
    fun `global run timer uses fixed`() {
        globalContext().runTimer(runnable, delay = 5L, repeat = 20L)

        verify { global.runAtFixedRate(plugin, any(), 5L, 20L) }
    }

    @Test
    @DisplayName("a timer delay of zero is raised to one")
    fun `timer delay zero raised one`() {
        globalContext().runTimer(runnable, delay = 0L, repeat = 20L)

        verify { global.runAtFixedRate(plugin, any(), 1L, 20L) }
    }

    @Test
    @DisplayName("a timer period below one is raised to one")
    fun `timer period below one raised`() {
        globalContext().runTimer(runnable, delay = 5L, repeat = 0L)

        verify { global.runAtFixedRate(plugin, any(), 5L, 1L) }
    }

    @Test
    fun `region run targets the chunk`() {
        regionContext().run(runnable)

        verify { region.run(plugin, world, 3, 7, any()) }
    }

    @Test
    @DisplayName("region run later targets the chunk")
    fun `region run later targets chunk`() {
        regionContext().runLater(runnable, 20L)

        verify { region.runDelayed(plugin, world, 3, 7, any(), 20L) }
    }

    @Test
    @DisplayName("region delay of zero becomes a next tick task")
    fun `region delay zero becomes next`() {
        regionContext().runLater(runnable, 0L)

        verify { region.run(plugin, world, 3, 7, any()) }
    }

    @Test
    @DisplayName("region run timer targets the chunk")
    fun `region run timer targets chunk`() {
        regionContext().runTimer(runnable, delay = 5L, repeat = 20L)

        verify { region.runAtFixedRate(plugin, world, 3, 7, any(), 5L, 20L) }
    }

    @Test
    fun `submitted tasks are registered`() {
        globalContext().runTimer(runnable, delay = 5L, repeat = 20L)

        Assertions.assertEquals(1, registry.size)
    }
}
