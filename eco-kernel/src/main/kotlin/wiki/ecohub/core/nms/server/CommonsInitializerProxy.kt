package wiki.ecohub.core.nms.server

import org.bukkit.NamespacedKey
import org.bukkit.inventory.Recipe
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Proxy for setting up eco's version-specific internals and recipes.
 */
interface CommonsInitializerProxy {
    /**
     * Set up the version-specific internals for a plugin.
     *
     * @param plugin The plugin.
     */
    fun init(plugin: EcoPlugin)

    /**
     * Add a recipe without sending the recipe book to players.
     *
     * @param recipe The recipe.
     */
    fun addBukkitRecipeNoResend(recipe: Recipe)

    /**
     * Send the updated recipes to every player.
     */
    fun reloadBukkitRecipes()

    /**
     * Remove a recipe without sending the recipe book to players.
     *
     * @param key The key of the recipe.
     * @return If a recipe was removed.
     */
    fun removeBukkitRecipeNoResend(key: NamespacedKey): Boolean
}
