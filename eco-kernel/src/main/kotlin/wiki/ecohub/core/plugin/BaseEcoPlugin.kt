package wiki.ecohub.core.plugin

import org.bukkit.Server
import org.bukkit.plugin.java.JavaPlugin
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.ExternalProviderManager

/**
 * The base for every plugin built on eco.
 */
open class BaseEcoPlugin protected constructor() : JavaPlugin() {
    /**
     * Loads and unloads this plugin's external providers.
     */
    val externalProviderManager = ExternalProviderManager(this)

    /**
     * The running server.
     */
    val ecoServer: Server by lazy { server }

    override fun onEnable() {
        super.onEnable()

        externalProviderManager.load()
    }

    override fun onDisable() {
        super.onDisable()

        externalProviderManager.unload()
    }

    /**
     * Get the loaders for every third-party plugin this plugin hooks into.
     *
     * @return The loaders.
     */
    open fun getExternalProviderLoaders(): List<ExternalProviderLoader> = emptyList()

    /**
     * Get if providers for a plugin have been disabled, for example in config.
     *
     * @param pluginName The plugin name.
     * @return If disabled.
     */
    open fun isProviderDisabled(pluginName: String): Boolean = false
}
