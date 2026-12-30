package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

/**
 * Base class for all workstation-based recipes.
 *
 * Workstation recipes are not standard crafting table recipes; they cover
 * anvils, brewing stands, grindstones, smithing tables, furnaces, and similar
 * workstations. Subclasses define the ingredient requirements and register
 * themselves with the server via [register].
 *
 * @constructor Constructs a new workstation recipe.
 * @property key        Unique identifier for this recipe.
 * @property output     The item produced by this recipe, or null for recipes
 *                   that do not produce a fixed output item.
 * @param permission Permission node required to use this recipe, or null
 *                   if no permission is required.
 */
abstract class WorkstationRecipe protected constructor(
    /**
     * The unique key of this recipe.
     */
    val key: NamespacedKey,

    /**
     * The item produced by this recipe, or null if it has no fixed output.
     */
    val output: ItemStack?,
    permission: String?
) {
    /**
     * The permission required to use this recipe, or null if none is required.
     */
    val permission: String? = if (permission == null || permission.isBlank()) null else permission

    /**
     * Register this recipe with [WorkstationRecipes] and, where
     * applicable, with the Bukkit recipe system.
     *
     * Implementations that back onto Bukkit recipes also call
     * [WorkstationRecipes.trackBukkitKey] so those recipes are
     * removed again on [WorkstationRecipes.clear].
     */
    abstract fun register()
}
