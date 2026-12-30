package wiki.ecohub.modules.effectssystem.external.customblocks.oraxen

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.customblocks.oraxen.impl.TriggerOraxenBlockItemDrop
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the Oraxen integration's listeners.
 */
class OraxenProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(TriggerOraxenBlockItemDrop)
}
