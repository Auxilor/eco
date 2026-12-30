package wiki.ecohub.core.scheduler.bukkit

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.scheduler.BukkitScheduler
import org.bukkit.scheduler.BukkitTask
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin

internal class EcoSchedulerBukkitTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var scheduler: BukkitScheduler
    private val runnable = Runnable { }

    @BeforeEach
    fun setUp() {
        plugin = mockk(relaxed = true)
        scheduler = mockk(relaxed = true)
        mockkStatic(Bukkit::class)
        every { Bukkit.getScheduler() } returns scheduler
        every { scheduler.runTask(any(), any<Runnable>()) } returns mockk<BukkitTask>(relaxed = true)
        every { scheduler.runTaskLater(any(), any<Runnable>(), any()) } returns mockk<BukkitTask>(relaxed = true)
        every { scheduler.runTaskTimer(any(), any<Runnable>(), any(), any()) } returns mockk<BukkitTask>(relaxed = true)
        every { scheduler.runTaskAsynchronously(any(), any<Runnable>()) } returns mockk<BukkitTask>(relaxed = true)
        every { scheduler.runTaskTimerAsynchronously(any(), any<Runnable>(), any(), any()) } returns mockk<BukkitTask>(relaxed = true)
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    @DisplayName("location context runs on the main thread")
    fun `location context runs main`() {
        val location = mockk<Location>(relaxed = true)

        EcoSchedulerBukkit(plugin).atLocation(location).run(runnable)

        verify { scheduler.runTask(plugin, runnable) }
    }

    @Test
    @DisplayName("chunk context runs on the main thread")
    fun `chunk context runs main thread`() {
        val world = mockk<World>(relaxed = true)

        EcoSchedulerBukkit(plugin).atChunk(world, 0, 0).run(runnable)

        verify { scheduler.runTask(plugin, runnable) }
    }

    @Test
    @DisplayName("entity context runs on the main thread")
    fun `entity context runs main`() {
        val entity = mockk<Entity>(relaxed = true)

        EcoSchedulerBukkit(plugin).onEntity(entity).run(runnable)

        verify { scheduler.runTask(plugin, runnable) }
    }

    @Test
    @DisplayName("cancel all cancels this plugin's bukkit tasks")
    fun `cancel all cancels this`() {
        EcoSchedulerBukkit(plugin).cancelAll()

        verify { scheduler.cancelTasks(plugin) }
    }
}
