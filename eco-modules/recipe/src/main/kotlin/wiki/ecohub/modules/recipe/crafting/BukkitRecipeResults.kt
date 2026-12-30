package wiki.ecohub.modules.recipe.crafting

import org.bukkit.inventory.ItemStack

/**
 * Builds the results of the Bukkit copies of eco recipes.
 */
internal object BukkitRecipeResults {
    /**
     * Get the result for the output of a recipe, limited to a single full stack.
     *
     * The server turns a larger result into an empty item, and then fails to read the recipe back.
     * Crafting tables still give the whole output, as eco sets it when the craft is prepared.
     *
     * @param output The output.
     * @return The result.
     */
    fun resultOf(output: ItemStack): ItemStack {
        val result = output.clone()
        result.amount = result.amount.coerceAtMost(result.maxStackSize)
        return result
    }
}
