package wiki.ecohub.data

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.TaskContext
import wiki.ecohub.data.profile.ProfileHandler
import wiki.ecohub.data.profile.ProfileWriter
import wiki.ecohub.data.profile.migration.DataYml

/**
 * data.yml is written to for exactly as long as a migration is carrying profiles out of it: the
 * dual-write is what a half-finished copy resumes from on the next boot. Once the migration is
 * done the file is gone, and saving it on a timer would delete and rewrite -- or recreate -- a file
 * eco has just retired.
 */
class AutosaveTests {
    private val config = mockk<ConfigYml>()
    private val scheduler = mockk<Scheduler>()
    private val global = mockk<TaskContext>()
    private val dataYml = mockk<DataYml>(relaxed = true)
    private val plugin = mockk<EcoPlugin>()
    private val handler = mockk<ProfileHandler>()

    /**
     * Implementation notes:
     * - `every { config.getIntOrNull("autosave-interval") } returns null`: config.yml no longer ships the key, so the writer's own default is what servers get.
     */
    init {
        every { plugin.configYml } returns config
        every { plugin.scheduler } returns scheduler
        every { handler.dataYml } returns dataYml
        every { scheduler.global() } returns global

        every { config.getInt("save-interval") } returns 1
        every { config.getIntOrNull("autosave-interval") } returns null
    }

    private fun tick(): Runnable {
        val task = slot<Runnable>()
        every { global.runTimer(36_000L, 36_000L, capture(task)) } returns mockk()

        ProfileWriter(plugin, handler).startTickingAutosave()

        return task.captured
    }

    @Test
    @DisplayName("the autosave timer saves data yml while a migration is reading it")
    fun `autosave timer saves data yml`() {
        every { handler.liveMigration } returns mockk()

        tick().run()

        verify(exactly = 1) { dataYml.save() }
    }

    @Test
    @DisplayName("the autosave timer leaves a retired data yml alone")
    fun `autosave timer leaves retired`() {
        every { handler.liveMigration } returns null

        tick().run()

        verify(exactly = 0) { dataYml.save() }
    }
}
