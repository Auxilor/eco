package wiki.ecohub.modules.effectssystem.external.customblocks.nexo

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.customblocks.nexo.impl.TriggerNexoBlockItemDrop
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the Nexo integration's listeners.
 */
class NexoProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(TriggerNexoBlockItemDrop)
}
