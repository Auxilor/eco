package wiki.ecohub.plugin

import org.bukkit.configuration.file.YamlConfiguration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.logging.Logger

class LeaderboardIntervalMigrationTests {
    @TempDir
    lateinit var folder: File

    private val logger = Logger.getLogger("test")

    private fun write(contents: String) = folder.resolve("config.yml").apply { writeText(contents) }

    @Test
    @DisplayName("the reconcile interval replaces the refresh interval")
    fun `reconcile interval replaces`() {
        val file = write("leaderboards:\n  reconcile-interval: 1800\n  refresh-interval: 60\n")

        LeaderboardIntervalMigration.migrate(file, logger)

        val config = YamlConfiguration.loadConfiguration(file)
        assertEquals(1800, config.getInt("leaderboards.refresh-interval"))
        assertFalse(config.contains("leaderboards.reconcile-interval"))
    }

    @Test
    @DisplayName("a config without the reconcile interval is left unchanged")
    fun `config without reconcile`() {
        val contents = "leaderboards:\n  refresh-interval: 120\n"
        val file = write(contents)

        LeaderboardIntervalMigration.migrate(file, logger)

        assertEquals(contents, file.readText())
    }

    @Test
    fun `a missing config is ignored`() {
        LeaderboardIntervalMigration.migrate(folder.resolve("config.yml"), logger)

        assertFalse(folder.resolve("config.yml").exists())
    }
}
