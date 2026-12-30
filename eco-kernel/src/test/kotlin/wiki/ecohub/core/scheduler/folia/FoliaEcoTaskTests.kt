package wiki.ecohub.core.scheduler.folia

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.concurrent.ConcurrentHashMap

internal class FoliaEcoTaskTests {
    private fun registry(): MutableSet<FoliaEcoTask> = ConcurrentHashMap.newKeySet()

    @Test
    @DisplayName("cancel delegates to the bound task")
    fun `cancel delegates bound task`() {
        val handle = mockk<ScheduledTask>(relaxed = true)
        val task = FoliaEcoTask(false, registry())
        task.bind(handle)

        task.cancel()

        verify { handle.cancel() }
    }

    @Test
    @DisplayName("cancel before bind is applied on bind")
    fun `cancel before bind applied`() {
        val handle = mockk<ScheduledTask>(relaxed = true)
        val task = FoliaEcoTask(false, registry())

        task.cancel()
        task.bind(handle)

        verify { handle.cancel() }
    }

    @Test
    @DisplayName("cancel before bind reports cancelled")
    fun `cancel before bind reports`() {
        val task = FoliaEcoTask(false, registry())

        task.cancel()

        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    @DisplayName("binding null marks the task cancelled")
    fun `binding null marks task`() {
        val task = FoliaEcoTask(false, registry())

        task.bind(null)

        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    @DisplayName("a one shot leaves the registry once it has run")
    fun `one shot leaves registry once`() {
        val registry = registry()
        val task = FoliaEcoTask(false, registry)
        registry.add(task)

        task.wrap { }.accept(mockk(relaxed = true))

        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    @DisplayName("a one shot leaves the registry even if it throws")
    fun `one shot leaves registry even`() {
        val registry = registry()
        val task = FoliaEcoTask(false, registry)
        registry.add(task)

        Assertions.assertThrows(IllegalStateException::class.java) {
            task.wrap { throw IllegalStateException("boom") }.accept(mockk(relaxed = true))
        }
        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    @DisplayName("a repeating task stays in the registry after running")
    fun `repeating task stays registry`() {
        val registry = registry()
        val task = FoliaEcoTask(true, registry)
        registry.add(task)

        task.wrap { }.accept(mockk(relaxed = true))

        Assertions.assertTrue(registry.contains(task))
    }

    @Test
    @DisplayName("cancel removes the task from the registry")
    fun `cancel removes task from`() {
        val registry = registry()
        val task = FoliaEcoTask(true, registry)
        registry.add(task)

        task.cancel()

        Assertions.assertTrue(registry.isEmpty())
    }

    @Test
    @DisplayName("running before bind does not fail")
    fun `running before bind does not`() {
        val registry = registry()
        val task = FoliaEcoTask(false, registry)
        registry.add(task)

        Assertions.assertDoesNotThrow {
            task.wrap { }.accept(mockk(relaxed = true))
        }
    }

    @Test
    @DisplayName("wrap self hands the task its own handle")
    fun `wrap self hands task own`() {
        val task = FoliaEcoTask(true, registry())
        var seen: Any? = null

        task.wrapSelf { seen = it }.accept(mockk(relaxed = true))

        Assertions.assertSame(task, seen)
    }

    @Test
    @DisplayName("is cancelled reflects the bound task")
    fun `cancelled reflects bound task`() {
        val handle = mockk<ScheduledTask>(relaxed = true)
        every { handle.isCancelled } returns true
        val task = FoliaEcoTask(false, registry())
        task.bind(handle)

        Assertions.assertTrue(task.isCancelled)
    }
}
