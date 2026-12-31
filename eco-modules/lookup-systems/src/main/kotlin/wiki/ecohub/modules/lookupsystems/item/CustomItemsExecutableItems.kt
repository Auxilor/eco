package wiki.ecohub.modules.lookupsystems.item

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider
import java.util.Optional
import java.util.function.Predicate

/**
 * Custom item provider for ExecutableItems, under the `executableitems` prefix.
 *
 * IDs are matched case-insensitively.
 */
class CustomItemsExecutableItems : CustomItemsProvider {
    override fun registerProvider() {
        Items.registerProvider(ExecutableItemsProvider())
    }

    @LookupKey("executableitems:<id>", name = "ExecutableItems")
    private class ExecutableItemsProvider : ItemProvider("executableitems") {
        /*
        Item lookup strings are lowercased, but ExecutableItems IDs are
        case-sensitive, so resolve the actual ID before looking the item up.
         */
        override fun provideForKey(key: String): TestableItem? {
            val manager = ExecutableItemsAPI.getExecutableItemsManager()
            val id = manager.executableItemIdsList.firstOrNull { it.equals(key, ignoreCase = true) }
            val item = id?.let { manager.getExecutableItem(it).orElse(null) } ?: return null
            return CustomItem(
                NamespacedKeyUtils.create(namespace = "executableitems", key = key.lowercase()),
                Predicate { test: ItemStack ->
                    val customStack = ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(test).orElse(null)

                    customStack?.id.equals(id, ignoreCase = true)
                },
                item.buildItem(1, Optional.empty())
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(itemStack).orElse(null)?.id
    }
}
