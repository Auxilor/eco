package wiki.ecohub.modules.lookupsystems.block

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.game.block.BlockProvider
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.CustomBlock
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomBlocksProvider
import java.util.function.Predicate
import dev.lone.itemsadder.api.CustomBlock as ItemsAdderCustomBlock

/**
 * Custom block provider for ItemsAdder, under the `itemsadder` prefix.
 *
 * Keys without a namespace are looked up in the `itemsadder` namespace. Drops come from the ItemsAdder block loot.
 */
class CustomBlocksItemsAdder : CustomBlocksProvider {
    override fun registerProvider() {
        Blocks.registerProvider(ItemsAdderProvider())
    }

    @LookupKey(
        "itemsadder:<namespace>__<key>",
        name = "ItemsAdder",
        description = "The namespace and key are separated by a double underscore, `__`."
    )
    private class ItemsAdderProvider : BlockProvider("itemsadder") {
        override fun provideForKey(key: String): TestableBlock? {
            val internalId = if (key.contains(":")) key else "itemsadder:$key"

            val block = ItemsAdderCustomBlock.getInstance(internalId) ?: return null
            val id = block.id
            val namespacedKey = namespacedKeyOf(namespace = "itemsadder", key.lowercase().replace(oldValue = ":", newValue = "__"))
            return CustomBlock(
                namespacedKey,
                Predicate { test: Block ->
                    ItemsAdderCustomBlock.byAlreadyPlaced(test)?.id.equals(id, ignoreCase = true)
                },
                { location ->
                    ItemsAdderCustomBlock.place(id, location)
                    location.block
                },
                -1f
            ) { worldBlock, tool ->
                ItemsAdderCustomBlock.byAlreadyPlaced(worldBlock)?.let { placed ->
                    runCatching { placed.getLoot(tool ?: ItemStack(Material.AIR), true) }
                        .getOrElse { emptyList() }
                }
            }
        }
    }
}
