package wiki.ecohub.modules.recipe.crafting

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes

/**
 * Gives joining players the crafting and workstation recipes of every plugin that
 * [discovers recipes][EcoPlugin.discoversRecipes]. [CraftingRecipeListener] unlocks the displayed
 * copy of each crafting recipe in its place.
 */
object RecipeDiscoveryListener : Listener {
    /**
     * Discover every recipe of each plugin that discovers recipes for the joining player.
     *
     * @param event The join event.
     */
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val plugins = EcoPlugin.getPluginNames().mapNotNull { EcoPlugin.getPlugin(it) }.distinct()

        for (plugin in plugins) {
            if (!plugin.discoversRecipes) {
                continue
            }

            for (key in Recipes.keysOf(plugin) + WorkstationRecipes.bukkitKeysOf(plugin)) {
                event.player.discoverRecipe(key)
            }
        }
    }
}
