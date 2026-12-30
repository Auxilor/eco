package wiki.ecohub.core.scheduler.folia

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.Bukkit
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

internal class FoliaAsyncTaskContextTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var async: AsyncScheduler
    private val registry = ConcurrentHashMap.newKeySet<FoliaEcoTask>()
    private val runnable = Runnable { }

    @BeforeEach
    fun setUp() {
        plugin = mockk(relaxed = true)
        async = mockk(relaxed = true)
        registry.clear()
        mockkStatic(Bukkit::class)
        every { Bukkit.getAsyncScheduler() } returns async
        every { async.runNow(any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { async.runDelayed(any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { async.runAtFixedRate(any(), any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Bukkit::class)
    }

    private fun context() = FoliaAsyncTaskContext(plugin, registry)

    @Test
    fun `run uses run now`() {
        context().run(runnable)

        verify { async.runNow(plugin, any()) }
    }

    @Test
    fun `ticks become milliseconds`() {
        context().runLater(runnable, 20L)

        verify { async.runDelayed(plugin, any(), 1000L, TimeUnit.MILLISECONDS) }
    }

    @Test
    fun `a delay of zero runs now`() {
        context().runLater(runnable, 0L)

        verify { async.runNow(plugin, any()) }
    }

    @Test
    @DisplayName("timer ticks become milliseconds")
    fun `timer ticks become`() {
        context().runTimer(runnable, delay = 5L, repeat = 20L)

        verify { async.runAtFixedRate(plugin, any(), 250L, 1000L, TimeUnit.MILLISECONDS) }
    }

    @Test
    @DisplayName("a timer period below one tick becomes one tick")
    fun `timer period below one tick`() {
        context().runTimer(runnable, delay = 5L, repeat = 0L)

        verify { async.runAtFixedRate(plugin, any(), 250L, 50L, TimeUnit.MILLISECONDS) }
    }

    @Test
    @DisplayName("time units are passed straight through")
    fun `time units passed straight`() {
        context().runLater(runnable, 3L, TimeUnit.SECONDS)

        verify { async.runDelayed(plugin, any(), 3L, TimeUnit.SECONDS) }
    }

    @Test
    @DisplayName("timer time units are passed straight through")
    fun `timer time units passed`() {
        context().runTimer(runnable, delay = 1L, period = 5L, unit = TimeUnit.MINUTES)

        verify { async.runAtFixedRate(plugin, any(), 1L, 5L, TimeUnit.MINUTES) }
    }
}
