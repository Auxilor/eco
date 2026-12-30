package wiki.ecohub.core.plugin

import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.price.pointsPlaceholder
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.rules.holder.HolderStates

/**
 * The registry of loaded eco plugins.
 */
object Plugins : Registry<LoadedLibreforgePlugin>()

/**
 * A loaded eco plugin.
 */
interface LoadedLibreforgePlugin : Registrable, PluginLike {
    /**
     * The actual eco plugin instance.
     */
    val plugin: EcoPlugin

    /**
     * The config categories.
     */
    val categories: List<NativeConfigCategory>

    override fun getID() = plugin.getID()

    /**
     * Implementation notes:
     * - `plugin.onReload(LifecyclePosition.END)`: After the plugin's categories have reloaded, so the re-ask sees the new holders.
     * - `plugin.onDisable(LifecyclePosition.START)`: While the plugin's code is still usable.
     */
    override fun onRegister() {
        pointsPlaceholder(plugin).register()

        plugin.onReload(LifecyclePosition.END) {
            HolderStates.resetAllStates()
        }

        plugin.onDisable(LifecyclePosition.START) {
            HolderStates.onPluginDisable(plugin)
        }
    }
}
