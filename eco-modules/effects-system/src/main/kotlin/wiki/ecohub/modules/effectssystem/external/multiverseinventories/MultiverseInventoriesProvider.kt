package wiki.ecohub.modules.effectssystem.external.multiverseinventories

import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the Multiverse-Inventories integration's listeners.
 *
 * @param plugin The plugin passed to the listener.
 */
class MultiverseInventoriesProvider(
    private val plugin: EcoPlugin
) : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(MultiverseInventoriesIntegration(plugin))
}
