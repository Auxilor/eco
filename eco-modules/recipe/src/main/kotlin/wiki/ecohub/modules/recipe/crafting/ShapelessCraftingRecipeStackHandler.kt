package wiki.ecohub.modules.recipe.crafting

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Stacked recipe handler for [ShapelessCraftingRecipe], matching each item to a remaining part.
 */
object ShapelessCraftingRecipeStackHandler :
    StackedRecipeHandler {
    override val recipeType = ShapelessCraftingRecipe::class.java
    override fun makeData(recipe: CraftingRecipe): Any {
        recipe as ShapelessCraftingRecipe
        return recipe.newTest()
    }

    override fun getPart(
        recipe: CraftingRecipe,
        position: Int,
        item: ItemStack,
        data: Any?
    ): TestableItem? {
        recipe as ShapelessCraftingRecipe
        val test = checkNotNull(data) as ShapelessCraftingRecipe.RecipeTest

        return test.matchAndRemove(item)
    }
}
