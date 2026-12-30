package wiki.ecohub.modules.recipe.crafting

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.hasLegacyLore
import wiki.ecohub.game.item.legacyLore
import wiki.ecohub.game.item.lookup.GroupedTestableItems
import wiki.ecohub.game.item.lookup.ItemTagTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookup.TestableStack

/**
 * Builds the items shown for a recipe part in the recipe book.
 */
internal object DisplayedRecipeItems {
    /**
     * Get the items to show for a recipe part.
     *
     * A grouped part shows each of its children, a stack shows its amount in the lore, and a tag
     * shows every item in it.
     *
     * @param part The part.
     * @return The items.
     */
    fun displayItemsOf(part: TestableItem): List<ItemStack> {
        val items = if (part is GroupedTestableItems) part.getChildren() else listOf(part)

        return items.flatMap { testableItem ->
            when (testableItem) {
                is TestableStack -> {
                    val item = testableItem.getItem().clone()
                    val lore = if (item.hasLegacyLore()) item.legacyLore.toMutableList() else ArrayList()
                    lore.add("")
                    lore.add(
                        Eco.get().getEcoPlugin().langYml.getFormattedString("multiple-in-craft")
                            .replace(oldValue = "%amount%", newValue = item.amount.toString())
                    )
                    item.legacyLore = lore
                    listOf(item)
                }

                is ItemTagTestableItem -> {
                    testableItem.getDisplayItems()
                }

                else -> {
                    listOf(testableItem.getItem())
                }
            }
        }
    }
}
