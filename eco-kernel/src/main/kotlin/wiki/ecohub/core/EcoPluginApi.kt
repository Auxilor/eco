package wiki.ecohub.core

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.PluginProps

/**
 * Keeps track of the plugins running on eco.
 */
interface EcoPluginApi {
    /**
     * Get eco Spigot plugin.
     *
     * @return The plugin.
     */
    fun getEcoPlugin(): EcoPlugin

    /**
     * Clean up ClassLoader (etc.) to allow PlugMan support.
     *
     * @param plugin The plugin to clean up.
     */
    fun clean(plugin: EcoPlugin)

    /**
     * Add new plugin.
     *
     * @param plugin The plugin.
     */
    fun addNewPlugin(plugin: EcoPlugin)

    /**
     * Register a plugin that failed to load because it requires a newer version of eco
     * than the one that is running.
     *
     * @param pluginName      The name of the plugin.
     * @param requiredVersion The version of eco that the plugin requires.
     */
    fun registerOutdatedPlugin(pluginName: String, requiredVersion: Version)

    /**
     * Get plugin by name.
     *
     * @param name The name.
     * @return The plugin.
     */
    fun getPluginByName(name: String): EcoPlugin?

    /**
     * Get all loaded eco plugins.
     *
     * @return A list of plugin names in lowercase.
     */
    fun getLoadedPlugins(): List<String>

    /**
     * Register bStats metrics.
     *
     * @param plugin The plugin.
     */
    fun registerBStats(plugin: EcoPlugin)

    /**
     * Return or get props for a plugin.
     *
     * @param existing The existing constructor props.
     * @param plugin   The plugin.
     * @return The props.
     */
    fun getProps(existing: PluginProps?, plugin: Class<out EcoPlugin>): PluginProps
}
