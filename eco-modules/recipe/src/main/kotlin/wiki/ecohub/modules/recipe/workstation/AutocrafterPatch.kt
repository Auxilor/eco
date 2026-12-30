@file:Suppress("UnstableApiUsage")

package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.CrafterCraftEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes

/**
 * Stops crafters crafting eco recipes that are not marked as crafter-supported.
 */
object AutocrafterPatch : Listener {
    /**
     * Implementation notes:
     * - `val lookupKey = if (key.key.endsWith("_crafter"))`: Strip the "_crafter" suffix used by support-crafter Bukkit recipes
     *   so we can look up the underlying eco CraftingRecipe.
     */
    @EventHandler
    fun preventEcoRecipes(event: CrafterCraftEvent) {
        val key = event.recipe.key
        if (!EcoPlugin.getPluginNames().contains(key.namespace)) {
            return
        }

        val lookupKey = if (key.key.endsWith("_crafter")) {
            NamespacedKey(key.namespace, key.key.removeSuffix("_crafter"))
        } else {
            key
        }
        val recipe = Recipes.getRecipe(lookupKey)
        if (recipe != null && recipe.isCrafterSupported()) {
            return
        }

        event.isCancelled = true
    }
}
