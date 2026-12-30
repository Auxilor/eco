package wiki.ecohub.provider

import org.bukkit.Bukkit
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Plugins that server owners have chosen not to integrate with, set in eco's
 * `disabled-integrations` config option.
 *
 * Eco plugins can never be disabled this way. The list is read once and needs a restart to change,
 * because providers are only loaded on startup.
 */
object DisabledIntegrations {
    /**
     * The lowercase names of the disabled plugins.
     */
    private var disabledPlugins: Set<String>? = null

    /**
     * Get if providers with a plugin are disabled.
     *
     * @param pluginName The plugin name.
     * @return If disabled.
     */
    @JvmStatic
    fun isDisabled(pluginName: String): Boolean {
        return getDisabledPlugins().contains(pluginName.lowercase())
                && Bukkit.getPluginManager().getPlugin(pluginName) !is EcoPlugin
    }

    /**
     * Get if a plugin is enabled on the server and providers with it are not disabled.
     *
     * @param pluginName The plugin name.
     * @return If enabled and not disabled.
     */
    @JvmStatic
    fun isEnabled(pluginName: String): Boolean = Bukkit.getPluginManager().isPluginEnabled(pluginName) && !isDisabled(pluginName)

    private fun getDisabledPlugins(): Set<String> {
        return disabledPlugins ?: Eco.get().getEcoPlugin().configYml.getStrings("disabled-integrations")
            .map { it.lowercase() }
            .toSet()
            .also { disabledPlugins = it }
    }
}
