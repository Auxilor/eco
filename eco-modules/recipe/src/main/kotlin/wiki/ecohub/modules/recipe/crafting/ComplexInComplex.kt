package wiki.ecohub.modules.recipe.crafting

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin

private const val HOPPER_SIZE = 5

/**
 * Checks crafts of eco recipes against the matched eco recipe and its permission.
 *
 * Denies the craft in a 2x2 crafting grid, when no eco recipe matches, or when the player lacks the recipe's permission.
 */
object ComplexInComplex : RecipeListener {
    override fun handle(event: GenericCraftEvent) {
        val recipe = event.recipe

        if (!EcoPlugin.getPluginNames().contains(recipe.key.namespace)) {
            return
        }

        if (event.inventory.size == HOPPER_SIZE) {
            event.deny()
            return
        }

        val player = event.inventory.viewers.getOrNull(0) as? Player ?: return

        val matrix = event.inventory.matrix

        if (CraftingRecipeListener.validators.any { it.validate(event) }) {
            return
        }

        val matched = Recipes.getMatch(matrix)

        if (matched == null) {
            event.deny()
            return
        }

        if (matched.test(matrix)) {
            if (matched.getPermission() != null) {
                if (player.hasPermission(checkNotNull(matched.getPermission()))) {
                    event.allow(matched)
                } else {
                    event.deny()
                }
            } else {
                event.allow(matched)
            }
        } else {
            event.deny()
        }
    }
}
