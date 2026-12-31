@file:Suppress("DEPRECATION")

package wiki.ecohub.modules.lookupsystems.item

import me.wolfyscript.utilities.util.NamespacedKey
import me.wolfyscript.utilities.util.Registry
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider
import java.util.function.Predicate
import me.wolfyscript.utilities.api.inventory.custom_items.CustomItem as WolfyCustomItem

/**
 * Custom item provider for CustomCrafting, under the `customcrafting` prefix.
 */
class CustomItemsCustomCrafting : CustomItemsProvider {
    override fun registerProvider() {
        Items.registerProvider(CustomCraftingProvider())
    }

    @LookupKey("customcrafting:<id>", name = "CustomCrafting")
    private class CustomCraftingProvider : ItemProvider("customcrafting") {
        override fun provideForKey(key: String): TestableItem? {
            val nKey = key.replace(oldValue = "customcrafting:", newValue = "", ignoreCase = true)
            val itemKey = NamespacedKey("customcrafting", nKey)
            val item = Registry.CUSTOM_ITEMS[itemKey] ?: return null
            val namespacedKey = NamespacedKeyUtils.create("customcrafting", key)
            val stack = item.create(1)
            return CustomItem(
                namespacedKey,
                Predicate { test: ItemStack ->
                    WolfyCustomItem.getByItemStack(test)?.namespacedKey == itemKey
                },
                stack
            )
        }
    }
}
