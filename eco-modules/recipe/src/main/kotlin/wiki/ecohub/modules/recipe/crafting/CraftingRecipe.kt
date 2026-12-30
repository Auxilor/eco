package wiki.ecohub.modules.recipe.crafting

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Any crafting recipe.
 *
 * A crafting recipe consists of [TestableItem]s.
 */
interface CraftingRecipe {
    /**
     * Test matrix against recipe.
     *
     * @param matrix The matrix to check.
     * @return If the recipe matches.
     */
    fun test(matrix: Array<out ItemStack?>?): Boolean

    /**
     * Register the recipe with eco and with the server.
     *
     * Adds the recipe to [Recipes] and schedules the
     * corresponding Bukkit recipes (the real recipe, the displayed recipe if displayed
     * recipes are enabled, and the Crafter recipe if [isCrafterSupported]).
     */
    fun register()

    /**
     * The recipe parts.
     *
     * @return The parts.
     */
    fun getParts(): List<TestableItem>

    /**
     * Get the recipe key, namespaced under the ID of the owning plugin.
     *
     * @return The key.
     */
    fun getKey(): NamespacedKey

    /**
     * Get the displayed recipe key, which is [getKey] with a
     * `_displayed` suffix on the key portion.
     *
     * @return The key.
     */
    fun getDisplayedKey(): NamespacedKey

    /**
     * Get the recipe output.
     *
     * @return The output.
     */
    fun getOutput(): ItemStack

    /**
     * Get the recipe permission.
     *
     * @return The permission.
     */
    fun getPermission(): String? = null

    /**
     * Whether this recipe also fires inside the vanilla Crafter block.
     *
     * When true, [register] additionally schedules a Bukkit recipe
     * (shaped or shapeless, matching the implementation) at the key
     * `<namespace>:<key>_crafter` with
     * [RecipeChoice.ExactChoice] ingredients, so the
     * Crafter block can match and auto-craft this recipe; eco's
     * `AutocrafterPatch` skips its cancellation for these recipes.
     *
     * @return True if the recipe supports the Crafter block.
     */
    fun isCrafterSupported(): Boolean = false
}
