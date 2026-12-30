package wiki.ecohub.config

import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Legacy location of a config.
 */
data class LegacyLocation(
    /**
     * The filename of the config, including the extension.
     */
    val filename: String,
    /**
     * The section of the config that holds the values.
     */
    val section: String,
    /**
     * Other directories that the legacy config may be in.
     */
    val alternativeDirectories: List<String> = emptyList()
) {
    /**
     * Read the legacy config file from the plugin data folder.
     *
     * @param plugin The plugin.
     * @return The config, or an empty config if the file does not exist.
     */
    fun getConfig(plugin: EcoPlugin) =
        plugin.dataFolder.resolve(filename)
            .let { if (it.exists()) it.readConfig() else emptyConfig() }
}
