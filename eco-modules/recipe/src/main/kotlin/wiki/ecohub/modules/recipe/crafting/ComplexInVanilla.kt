package wiki.ecohub.modules.recipe.crafting

import org.bukkit.NamespacedKey
import org.bukkit.inventory.Recipe
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.ShapedRecipe
import org.bukkit.inventory.ShapelessRecipe
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.materialOf

/**
 * Stops custom items being used as their base material in vanilla recipes.
 *
 * Shields, and items a recipe asks for exactly, are allowed.
 */
object ComplexInVanilla : RecipeListener {
    /**
     * Implementation notes:
     * - `if (event.recipe.key.namespace != NamespacedKey.MINECRAFT)`: Recipes from other plugins ask for their own custom items on purpose, so
     *   only vanilla recipes (which match by material alone) need protecting.
     * - `if (exactChoices.any { it.test(item) })`: If the recipe explicitly asks for this exact item, it isn't being
     *   passed off as its base material, so let it through.
     */
    override fun handle(event: GenericCraftEvent) {
        if (EcoPlugin.getPluginNames().contains(event.recipe.key.namespace)) {
            return
        }

        if (event.recipe.key.namespace != NamespacedKey.MINECRAFT) {
            return
        }

        if (CraftingRecipeListener.validators.any { it.validate(event) }) {
            return
        }

        val exactChoices = exactChoicesOf(event.recipe as? Recipe)

        val hasForbiddenItem = event.inventory.matrix.filterNotNull().any { item ->
            item.type != materialOf("minecraft:shield") &&
                Items.isCustomItem(item) &&
                exactChoices.none { it.test(item) }
        }

        if (hasForbiddenItem) {
            event.deny()
        }
    }

    private fun exactChoicesOf(recipe: Recipe?): List<RecipeChoice.ExactChoice> {
        val choices: Collection<RecipeChoice?> = when (recipe) {
            is ShapedRecipe -> recipe.choiceMap.values
            is ShapelessRecipe -> recipe.choiceList
            else -> emptyList()
        }

        return choices.filterIsInstance<RecipeChoice.ExactChoice>()
    }
}
