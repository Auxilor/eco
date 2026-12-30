package wiki.ecohub.core.plugin

import wiki.ecohub.config.file.ConfigHandler
import java.io.File
import java.util.logging.Logger

/** The [LoadedLibreforgePlugin] view of an [EcoPlugin], read from the plugin itself. */
internal class LoadedLibreforgePluginImpl(
    override val plugin: EcoPlugin
) : LoadedLibreforgePlugin {
    override val categories
        get() = plugin.categories
    override fun getID() = plugin.getID()
    override fun getConfigHandler(): ConfigHandler = plugin.getConfigHandler()
    override fun getDataFolder(): File = plugin.dataFolder
    override fun getLogger(): Logger = plugin.logger
}
