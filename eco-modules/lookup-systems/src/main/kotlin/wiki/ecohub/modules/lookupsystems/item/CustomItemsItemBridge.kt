package wiki.ecohub.modules.lookupsystems.item

import com.jojodmo.itembridge.ItemBridge
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for ItemBridge, under the `itembridge` prefix.
 *
 * Keys take the form `<item key>:<item>`.
 */
class CustomItemsItemBridge : CustomItemsProvider {
    override fun registerProvider() {
        Items.registerProvider(ItemBridgeProvider())
    }

    @LookupKey("itembridge:saved__<id>", name = "ItemBridge", description = "for items you have saved.")
    @LookupKey("itembridge:<prefix>__<id>", name = "ItemBridge", description = "for items of the plugins that ItemBridge supports.")
    private class ItemBridgeProvider : ItemProvider("itembridge") {
        override fun provideForKey(key: String): TestableItem? {
            val split = key.split(":").toMutableList()

            if (split.size < 2) {
                return null
            }

            val itemKey = split[0]

            val item = split[1]

            val stack = ItemBridge.getItemStack(itemKey, item) ?: kotlin.run {
                return null
            }

            return CustomItem(
                namespacedKeyOf("eco:${key.lowercase().replace(oldValue = ":", newValue = "__")}"),
                { test: ItemStack ->
                    ItemBridge.isItemStack(test, itemKey, item)
                },
                stack
            )
        }
    }
}
