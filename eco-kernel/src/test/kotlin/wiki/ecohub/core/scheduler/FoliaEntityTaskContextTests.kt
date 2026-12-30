package wiki.ecohub.core.scheduler

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import io.papermc.paper.threadedregions.scheduler.EntityScheduler
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.entity.Entity
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.folia.FoliaEcoTask
import wiki.ecohub.core.scheduler.folia.FoliaEntityTaskContext
import java.util.concurrent.ConcurrentHashMap

internal class FoliaEntityTaskContextTests {
    private lateinit var plugin: EcoPlugin
    private lateinit var entity: Entity
    private lateinit var entityScheduler: EntityScheduler
    private val registry = ConcurrentHashMap.newKeySet<FoliaEcoTask>()
    private val runnable = Runnable { }

    @BeforeEach
    fun setUp() {
        plugin = mockk(relaxed = true)
        entityScheduler = mockk(relaxed = true)
        entity = mockk(relaxed = true)
        registry.clear()
        every { entity.scheduler } returns entityScheduler
        every { entityScheduler.run(any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { entityScheduler.runDelayed(any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
        every { entityScheduler.runAtFixedRate(any(), any(), any(), any(), any()) } returns mockk<ScheduledTask>(relaxed = true)
    }

    private fun context() =
        FoliaEntityTaskContext(plugin, registry, entity)

    @Test
    fun `run uses the entity scheduler`() {
        context().run(runnable)

        verify { entityScheduler.run(plugin, any(), any()) }
    }

    @Test
    fun `run later uses a delayed task`() {
        context().runLater(runnable, 20L)

        verify { entityScheduler.runDelayed(plugin, any(), any(), 20L) }
    }

    @Test
    @DisplayName("a delay of zero becomes a next tick task")
    fun `delay zero becomes next tick`() {
        context().runLater(runnable, 0L)

        verify { entityScheduler.run(plugin, any(), any()) }
    }

    @Test
    @DisplayName("run timer clamps the delay and period")
    fun `run timer clamps delay period`() {
        context().runTimer(runnable, 0L, 0L)

        verify { entityScheduler.runAtFixedRate(plugin, any(), any(), 1L, 1L) }
    }

    @Test
    @DisplayName("on retired returns a new context")
    fun `retired returns new context`() {
        val context = context()

        Assertions.assertNotSame(context, context.onRetired { })
    }

    @Test
    @DisplayName("the retirement action is passed to folia")
    fun `retirement action passed folia`() {
        val retirement = slot<Runnable>()
        var fired = false
        every { entityScheduler.run(any(), any(), capture(retirement)) } returns mockk<ScheduledTask>(relaxed = true)

        context().onRetired { fired = true }.run(runnable)
        retirement.captured.run()

        Assertions.assertTrue(fired)
        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    @DisplayName("a retired entity fires the retirement action")
    fun `retired entity fires`() {
        every { entityScheduler.run(any(), any(), any()) } returns null
        var fired = false

        context().onRetired { fired = true }.run(runnable)

        Assertions.assertTrue(fired)
    }

    @Test
    @DisplayName("a retired entity yields a cancelled task")
    fun `retired entity yields`() {
        every { entityScheduler.run(any(), any(), any()) } returns null

        val task = context().run(runnable)

        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    @DisplayName("a retired entity leaves nothing in the registry")
    fun `retired entity leaves nothing`() {
        every { entityScheduler.run(any(), any(), any()) } returns null

        context().run(runnable)

        Assertions.assertTrue(registry.isEmpty())
    }
}
