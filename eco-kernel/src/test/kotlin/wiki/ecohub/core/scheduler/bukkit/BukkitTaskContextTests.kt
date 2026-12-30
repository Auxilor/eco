package wiki.ecohub.core.scheduler.bukkit

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.scheduler.BukkitScheduler
import org.bukkit.scheduler.BukkitTask
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import java.util.concurrent.TimeUnit
import java.util.function.Consumer

internal class BukkitTaskContextTests {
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
        every { scheduler.runTaskLaterAsynchronously(any(), any<Runnable>(), any()) } returns mockk<BukkitTask>(relaxed = true)
        every { scheduler.runTaskTimerAsynchronously(any(), any<Runnable>(), any(), any()) } returns mockk<BukkitTask>(relaxed = true)
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `run uses runTask`() {
        BukkitTaskContext(plugin).run(runnable)

        verify { scheduler.runTask(plugin, runnable) }
    }

    @Test
    @DisplayName("run later uses runTaskLater with the same delay")
    fun `run later uses runTaskLater`() {
        BukkitTaskContext(plugin).runLater(runnable, 20L)

        verify { scheduler.runTaskLater(plugin, runnable, 20L) }
    }

    @Test
    @DisplayName("run later accepts the delay first")
    fun `run later accepts delay first`() {
        BukkitTaskContext(plugin).runLater(20L, runnable)

        verify { scheduler.runTaskLater(plugin, runnable, 20L) }
    }

    @Test
    @DisplayName("run timer uses runTaskTimer with the same delay and period")
    fun `run timer uses runTaskTimer`() {
        BukkitTaskContext(plugin).runTimer(runnable, delay = 5L, repeat = 20L)

        verify { scheduler.runTaskTimer(plugin, runnable, 5L, 20L) }
    }

    @Test
    @DisplayName("run timer accepts the delay and period first")
    fun `run timer accepts delay period`() {
        BukkitTaskContext(plugin).runTimer(delay = 5L, repeat = 20L, runnable)

        verify { scheduler.runTaskTimer(plugin, runnable, 5L, 20L) }
    }

    @Test
    @DisplayName("delay of zero is passed through unchanged")
    fun `delay zero passed through`() {
        BukkitTaskContext(plugin).runLater(runnable, 0L)

        verify { scheduler.runTaskLater(plugin, runnable, 0L) }
    }

    @Test
    @DisplayName("run timer hands the task its own handle")
    fun `run timer hands task own`() {
        val slot = mutableListOf<Runnable>()
        every { scheduler.runTaskTimer(any(), capture(slot), any(), any()) } returns
                mockk<BukkitTask>(relaxed = true)

        var seen: EcoTask? = null
        val task = BukkitTaskContext(plugin).runTimer(runnable = Consumer<EcoTask> { seen = it }, delay = 0L, repeat = 20L)
        slot.first().run()

        Assertions.assertSame(task, seen)
    }

    @Test
    @DisplayName("async run uses runTaskAsynchronously")
    fun `async run uses`() {
        BukkitAsyncTaskContext(plugin).run(runnable)

        verify { scheduler.runTaskAsynchronously(plugin, runnable) }
    }

    @Test
    @DisplayName("async run later uses runTaskLaterAsynchronously")
    fun `async run later uses`() {
        BukkitAsyncTaskContext(plugin).runLater(runnable, 20L)

        verify { scheduler.runTaskLaterAsynchronously(plugin, runnable, 20L) }
    }

    @Test
    @DisplayName("async run timer uses runTaskTimerAsynchronously")
    fun `async run timer uses`() {
        BukkitAsyncTaskContext(plugin).runTimer(runnable, delay = 5L, repeat = 20L)

        verify { scheduler.runTaskTimerAsynchronously(plugin, runnable, 5L, 20L) }
    }

    @Test
    @DisplayName("async time units convert to ticks")
    fun `async time units convert ticks`() {
        BukkitAsyncTaskContext(plugin).runLater(runnable, 1L, TimeUnit.SECONDS)

        verify { scheduler.runTaskLaterAsynchronously(plugin, runnable, 20L) }
    }

    @Test
    @DisplayName("entity context delegates to the sync context and ignores retirement")
    fun `entity context delegates sync`() {
        val context = BukkitEntityTaskContext(BukkitTaskContext(plugin))

        context.onRetired { }.run(runnable)

        verify { scheduler.runTask(plugin, runnable) }
    }
}
