package wiki.ecohub.modules.lookupsystems.item

import dev.lone.itemsadder.api.CustomStack
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider
import java.util.function.Predicate

/**
 * Custom item provider for ItemsAdder, under the `itemsadder` prefix.
 *
 * Keys without a namespace are looked up in the `itemsadder` namespace.
 * The item provider is registered again when ItemsAdder reloads its data.
 *
 * @param plugin The plugin used to register the reload listener.
 */
class CustomItemsItemsAdder(
    plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    init {
        plugin.eventManager.registerListener(this)
    }

    override fun registerProvider() {
        Items.registerProvider(ItemsAdderProvider())
    }

    /**
     * Register the item provider again when ItemsAdder reloads its data.
     *
     * @param event The load data event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onReload(event: ItemsAdderLoadDataEvent) {
        registerProvider()
    }

    @LookupKey(
        "itemsadder:<namespace>__<key>",
        name = "ItemsAdder",
        description = "The namespace and key are separated by a double underscore, `__`."
    )
    private class ItemsAdderProvider : ItemProvider("itemsadder") {
        override fun provideForKey(key: String): TestableItem? {
            val internalId = if (key.contains(":")) key else "itemsadder:$key"

            val item = CustomStack.getInstance(internalId) ?: return null
            val id = item.id
            val namespacedKey = namespacedKeyOf(namespace = "itemsadder", key.lowercase().replace(oldValue = ":", newValue = "__"))
            val stack = item.itemStack
            return CustomItem(
                namespacedKey,
                Predicate { test: ItemStack ->
                    CustomStack.byItemStack(test)?.id.equals(id, ignoreCase = true)
                },
                stack
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            CustomStack.byItemStack(itemStack)?.namespacedID
    }
}
