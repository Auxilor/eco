package wiki.ecohub.modules.lookupsystems.item

import io.th0rgal.oraxen.api.OraxenItems
import io.th0rgal.oraxen.api.events.OraxenItemsLoadedEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginEnableEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for Oraxen, under the `oraxen` prefix.
 *
 * The item provider is registered once Oraxen has loaded its items. Oraxen loads them when it is enabled, but
 * only fires its event a tick later, when configs have been read already.
 *
 * @param plugin The plugin used to register the load listener.
 */
class CustomItemsOraxen(
    private val plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the Oraxen item provider as soon as Oraxen is enabled.
     *
     * @param event The plugin enable event.
     */
    @EventHandler
    fun onEnable(event: PluginEnableEvent) {
        if (event.plugin.name == "Oraxen") {
            Items.registerProvider(OraxenProvider())
        }
    }

    /**
     * Register the Oraxen item provider once Oraxen has loaded its items.
     *
     * @param event The items loaded event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onItemRegister(event: OraxenItemsLoadedEvent) {
        Items.registerProvider(OraxenProvider())
    }

    @LookupKey("oraxen:<id>", name = "Oraxen")
    private class OraxenProvider : ItemProvider("oraxen") {
        override fun provideForKey(key: String): TestableItem? {
            val item = OraxenItems.getItemById(key) ?: return null
            val id = OraxenItems.getIdByItem(item)
            val namespacedKey = namespacedKeyOf(namespace = "oraxen", key = id)
            return CustomItem(
                namespacedKey,
                { id.equals(OraxenItems.getIdByItem(it), ignoreCase = true) },
                item.build()
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            OraxenItems.getIdByItem(itemStack)
    }
}
