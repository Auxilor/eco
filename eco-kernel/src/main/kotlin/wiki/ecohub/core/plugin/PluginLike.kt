package wiki.ecohub.core.plugin

import wiki.ecohub.config.file.ConfigHandler
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.provider.ExternalProvider
import wiki.ecohub.provider.ExternalProviderManager
import java.io.File
import java.util.logging.Logger

/**
 * Represents any class that acts like a plugin, for example [EcoPlugin]
 * or [Extension]. This exists to create
 * things such as extension base configs rather than needing to pass an instance
 * of the owning plugin.
 *
 * Everything plugin-like is also an [ExternalProvider], so an extension can be any kind of
 * provider and is loaded through [ExternalProviderManager] like one.
 */
interface PluginLike : ExternalProvider {
    /**
     * Get the data folder.
     *
     * Returns the plugin data folder for a plugin, or the extension's own folder.
     *
     * @return The data folder.
     */
    fun getDataFolder(): File

    /**
     * Get the handler class for updatable classes.
     *
     * @return The config handler.
     */
    fun getConfigHandler(): ConfigHandler

    /**
     * Get the logger.
     *
     * @return The logger.
     */
    fun getLogger(): Logger

    /**
     * Get the actual file.
     *
     * @return The file, i.e. the jar file, or null if the implementation has no backing file.
     */
    fun getFile(): File? = null
}
