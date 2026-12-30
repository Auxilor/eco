package wiki.ecohub.plugin

import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.util.attempt
import java.io.File
import java.util.logging.Logger

/**
 * Moves `leaderboards.reconcile-interval` back to `leaderboards.refresh-interval` in eco's
 * config.yml, keeping the value the server was using, before unused keys are removed on update.
 */
internal object LeaderboardIntervalMigration {
    private const val OLD_KEY = "leaderboards.reconcile-interval"
    private const val NEW_KEY = "leaderboards.refresh-interval"

    /**
     * Move the old key to the new one, if the old key is set.
     *
     * Logs a warning instead of throwing if the file cannot be read or saved.
     *
     * @param configFile eco's config.yml.
     * @param logger The logger.
     */
    fun migrate(configFile: File, logger: Logger) {
        if (!configFile.exists()) {
            return
        }

        attempt {
            val config = YamlConfiguration.loadConfiguration(configFile)

            if (!config.contains(OLD_KEY)) {
                return
            }

            config[NEW_KEY] = config[OLD_KEY]
            config[OLD_KEY] = null
            config.save(configFile)

            logger.info("Moved $OLD_KEY to $NEW_KEY in config.yml")
        }.onFailure { e ->
            logger.warning("Could not move $OLD_KEY to $NEW_KEY in config.yml: ${e.message.orEmpty()}")
        }
    }
}
