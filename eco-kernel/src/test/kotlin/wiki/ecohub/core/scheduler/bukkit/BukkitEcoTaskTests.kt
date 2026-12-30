package wiki.ecohub.core.scheduler.bukkit

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.scheduler.BukkitTask
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

internal class BukkitEcoTaskTests {
    @Test
    @DisplayName("cancel delegates to the wrapped task")
    fun `cancel delegates wrapped task`() {
        val bukkitTask = mockk<BukkitTask>(relaxed = true)
        val task = BukkitEcoTask(false)
        task.bind(bukkitTask)

        task.cancel()

        verify { bukkitTask.cancel() }
    }

    @Test
    @DisplayName("cancel before bind cancels on bind")
    fun `cancel before bind cancels`() {
        val bukkitTask = mockk<BukkitTask>(relaxed = true)
        val task = BukkitEcoTask(false)

        task.cancel()
        task.bind(bukkitTask)

        Assertions.assertTrue(task.isCancelled)
        verify { bukkitTask.cancel() }
    }

    @Test
    @DisplayName("is cancelled reflects the wrapped task once bound")
    fun `cancelled reflects wrapped`() {
        val bukkitTask = mockk<BukkitTask>(relaxed = true)
        every { bukkitTask.isCancelled } returns true
        val task = BukkitEcoTask(false)
        task.bind(bukkitTask)

        Assertions.assertTrue(task.isCancelled)
    }

    @Test
    @DisplayName("repeating flag is whatever it was constructed with")
    fun `repeating flag whatever was`() {
        Assertions.assertTrue(BukkitEcoTask(true).isRepeating)
        Assertions.assertFalse(BukkitEcoTask(false).isRepeating)
    }
}
