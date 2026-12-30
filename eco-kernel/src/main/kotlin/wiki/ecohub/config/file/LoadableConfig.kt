package wiki.ecohub.config.file

import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import java.io.File
import java.io.IOException
import java.util.logging.Level

/**
 * Interface for configs that physically exist as files in plugins.
 */
interface LoadableConfig : Config {
    /**
     * Create the file on disk if it does not already exist.
     */
    fun createFile()

    /**
     * Get resource path as relative to base directory.
     *
     * @return The resource path.
     */
    fun getResourcePath(): String

    /**
     * Save the config.
     *
     * @throws IOException If error in saving.
     */
    @Throws(IOException::class)
    fun save()

    /**
     * Save the config asynchronously.
     *
     * The default implementation spawns a raw thread and swallows any [IOException]
     * by printing its stack trace; it exists purely for backwards compatibility with
     * legacy [Config] implementations. eco's own implementations override this.
     *
     * Implementation notes:
     * - `Thread`: This default implementation exists purely for backwards compatibility
     *   with legacy Config implementations that don't have saveAsync().
     *   Default eco implementations of Config have saveAsync() implemented.
     */
    fun saveAsync() {
        Thread {
            try {
                this.save()
            } catch (e: IOException) {
                Eco.get().getEcoPlugin().logger.log(Level.WARNING, "Failed to save config", e)
            }
        }.start()
    }

    /**
     * Get the config file.
     *
     * @return The file.
     */
    fun getConfigFile(): File

    /**
     * Get the config name (including extension).
     *
     * @return The name.
     */
    fun getName(): String

    /**
     * Convert the config to a bukkit [YamlConfiguration].
     *
     * @return The bukkit config.
     */
    override fun toBukkit(): YamlConfiguration
}
