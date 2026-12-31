package wiki.ecohub.modules.lookupsystems.item

import com.denizenscript.denizen.objects.ItemTag
import com.denizenscript.denizen.scripts.containers.core.ItemScriptHelper
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for Denizen item scripts, under the `denizen` prefix.
 */
class CustomItemsDenizen : CustomItemsProvider, Listener {
    override fun registerProvider() {
        Items.registerProvider(DenizenProvider())
    }

    @LookupKey("denizen:<id>", name = "Denizen")
    private class DenizenProvider : ItemProvider("denizen") {
        override fun provideForKey(key: String): TestableItem? {
            val item = ItemTag.valueOf(key, false) ?: return null
            val id = item.scriptName
            val namespacedKey = NamespacedKeyUtils.create(namespace = "denizen", key = id)
            val stack = item.itemStack
            return CustomItem(
                namespacedKey,
                { id.equals(ItemScriptHelper.getItemScriptNameText(it), ignoreCase = true) },
                stack
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            ItemScriptHelper.getItemScriptNameText(itemStack)
    }
}
