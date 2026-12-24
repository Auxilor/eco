package com.willfp.eco.internal.scheduling

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.scheduling.EcoTask
import io.papermc.paper.threadedregions.scheduler.EntityScheduler
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer
import org.bukkit.entity.Entity
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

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

    private fun context() = FoliaEntityTaskContext(plugin, registry, entity)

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
    fun `a delay of zero becomes a next tick task`() {
        context().runLater(runnable, 0L)

        verify { entityScheduler.run(plugin, any(), any()) }
    }

    @Test
    fun `run timer clamps the delay and period`() {
        context().runTimer(runnable, 0L, 0L)

        verify { entityScheduler.runAtFixedRate(plugin, any(), any(), 1L, 1L) }
    }

    @Test
    fun `on retired returns a new context`() {
        val context = context()

        Assertions.assertNotSame(context, context.onRetired { })
    }

    @Test
    fun `later retirement fires action`() {
        val retired = slot<Runnable>()
        every { entityScheduler.run(any(), any(), capture(retired)) } returns mockk<ScheduledTask>(relaxed = true)
        var fired = false

        context().onRetired { fired = true }.run(runnable)
        retired.captured.run()

        Assertions.assertTrue(fired)
    }

    @Test
    fun `later retirement drops a task`() {
        val retired = slot<Runnable>()
        every { entityScheduler.run(any(), any(), capture(retired)) } returns mockk<ScheduledTask>(relaxed = true)

        val task = context().run(runnable)
        retired.captured.run()

        Assertions.assertTrue(registry.isEmpty())
        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    fun `later retirement drops a delay`() {
        val retired = slot<Runnable>()
        every {
            entityScheduler.runDelayed(any(), any(), capture(retired), any())
        } returns mockk<ScheduledTask>(relaxed = true)

        context().runLater(runnable, 20L)
        retired.captured.run()

        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    fun `later retirement drops a timer`() {
        val retired = slot<Runnable>()
        every {
            entityScheduler.runAtFixedRate(any(), any(), capture(retired), any(), any())
        } returns mockk<ScheduledTask>(relaxed = true)

        context().runTimer(runnable, 1L, 1L)
        retired.captured.run()

        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    fun `retirement drops a self timer`() {
        val retired = slot<Runnable>()
        every {
            entityScheduler.runAtFixedRate(any(), any(), capture(retired), any(), any())
        } returns mockk<ScheduledTask>(relaxed = true)

        context().runTimer(Consumer<EcoTask> { }, 1L, 1L)
        retired.captured.run()

        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    fun `a throwing action still drops`() {
        val retired = slot<Runnable>()
        every { entityScheduler.run(any(), any(), capture(retired)) } returns mockk<ScheduledTask>(relaxed = true)

        context().onRetired { error("retired") }.run(runnable)

        Assertions.assertThrows(IllegalStateException::class.java) { retired.captured.run() }
        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    fun `a retired entity fires the retirement action`() {
        every { entityScheduler.run(any(), any(), any()) } returns null
        var fired = false

        context().onRetired { fired = true }.run(runnable)

        Assertions.assertTrue(fired)
    }

    @Test
    fun `a retired entity yields a cancelled task`() {
        every { entityScheduler.run(any(), any(), any()) } returns null

        val task = context().run(runnable)

        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    fun `a retired entity leaves nothing in the registry`() {
        every { entityScheduler.run(any(), any(), any()) } returns null

        context().run(runnable)

        Assertions.assertTrue(registry.isEmpty())
    }
}
