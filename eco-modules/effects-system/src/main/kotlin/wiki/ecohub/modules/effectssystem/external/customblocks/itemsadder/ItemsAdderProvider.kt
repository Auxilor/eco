package wiki.ecohub.modules.effectssystem.external.customblocks.itemsadder

import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.game.block.CustomBlockBreakers
import wiki.ecohub.modules.effectssystem.external.customblocks.itemsadder.impl.TriggerItemsAdderBlockItemDrop
import wiki.ecohub.provider.ExternalProvider

/**
 * Provides the ItemsAdder integration's listeners and block breaker.
 */
class ItemsAdderProvider : ExternalProvider {
    override fun getListeners(): Collection<Listener> = listOf(TriggerItemsAdderBlockItemDrop)

    override fun onLoad(plugin: BaseEcoPlugin) {
        CustomBlockBreakers.register(ItemsAdderBlockBreaker)
    }

    override fun onUnload(plugin: BaseEcoPlugin) {
        CustomBlockBreakers.unregister(ItemsAdderBlockBreaker)
    }
}
