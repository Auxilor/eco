package wiki.ecohub.provider

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.config.CapturingLogger
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.TaskContext

class ProviderTasksTests {
    private val logger = CapturingLogger()

    private val global = mockk<TaskContext>(relaxed = true)

    private val scheduler = mockk<Scheduler> {
        every { global() } returns global
    }

    @Test
    fun `tasks use the global scheduler`() {
        val once = Runnable { }
        val repeating = Runnable { }
        val provider = object : ExternalProvider {
            override fun getTasks() = listOf(ProviderTask(5, once))

            override fun getRepeatableTasks() = listOf(RepeatableProviderTask(delay = 10, interval = 20, runnable = repeating))
        }

        provider.scheduleTasks(scheduler, logger.logger)

        verify(exactly = 1) { global.runLater(5L, once) }
        verify(exactly = 1) { global.runTimer(10L, repeat = 20L, runnable = repeating) }
    }

    @Test
    fun `failing provider is skipped`() {
        val provider = object : ExternalProvider {
            override fun getRepeatableTasks(): Collection<RepeatableProviderTask> = error("broken API")
        }

        provider.scheduleTasks(scheduler, logger.logger)

        assertEquals(1, logger.warnings.size)
    }

    @Test
    fun `no tasks schedules nothing`() {
        object : ExternalProvider {}.scheduleTasks(scheduler, logger.logger)

        verify(exactly = 0) { global.runLater(any<Long>(), any<Runnable>()) }
        verify(exactly = 0) { global.runTimer(any<Long>(), any<Long>(), any<Runnable>()) }
    }
}
