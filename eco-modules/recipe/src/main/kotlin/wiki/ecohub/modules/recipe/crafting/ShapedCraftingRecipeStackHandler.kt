package wiki.ecohub.modules.recipe.crafting

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Stacked recipe handler for [ShapedCraftingRecipe], reading the part at each grid position.
 */
object ShapedCraftingRecipeStackHandler : StackedRecipeHandler {
    override val recipeType = ShapedCraftingRecipe::class.java
    override fun makeData(recipe: CraftingRecipe): Any? = null

    override fun getPart(recipe: CraftingRecipe, position: Int, item: ItemStack, data: Any?): TestableItem? =
        recipe.getParts()[position]
}
