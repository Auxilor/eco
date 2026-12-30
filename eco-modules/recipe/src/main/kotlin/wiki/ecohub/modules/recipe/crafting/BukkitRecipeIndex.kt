package wiki.ecohub.modules.recipe.crafting

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import java.util.concurrent.atomic.AtomicLong

/**
 * The server's recipes grouped by result material, read in a single pass on first use.
 *
 * [Bukkit.getRecipesFor] converts every recipe on the server on every call, which freezes the
 * server when looking up hundreds of items.
 *
 * @param source Supplies the server's recipes.
 */
internal class BukkitRecipeIndex(private val source: () -> Iterator<Recipe>) {
    /**
     * Incremented on every invalidation, so that an index built from recipes that have since
     * changed is never reused.
     */
    private val version = AtomicLong()

    /**
     * The current index, or null if it hasn't been built yet.
     */
    @Volatile
    private var snapshot: Snapshot? = null

    /**
     * Get the recipes that make an item, using the same check as Bukkit: the type and durability
     * have to match, and a durability of -1 matches any.
     *
     * @param result The item.
     * @return The recipes, in server order.
     */
    @Suppress("DEPRECATION")
    fun getRecipesFor(result: ItemStack): List<Recipe> {
        val durability = result.durability

        return getRecipes()[result.type].orEmpty().filter {
            durability == ANY_DURABILITY || durability == it.result.durability
        }
    }

    /**
     * Make the next lookup read the server's recipes again.
     */
    fun invalidate() {
        version.incrementAndGet()
        snapshot = null
    }

    private fun getRecipes(): Map<Material, List<Recipe>> {
        val currentVersion = version.get()

        snapshot?.takeIf { it.version == currentVersion }?.let { return it.recipes }

        val recipes = readRecipes().groupBy { it.result.type }
        snapshot = Snapshot(currentVersion, recipes)
        return recipes
    }

    /**
     * Read the server's recipes, leaving out any it cannot turn into a Bukkit recipe, so that one
     * broken recipe of another plugin or data pack does not stop every lookup.
     */
    private fun readRecipes(): List<Recipe> {
        val iterator = source()

        return buildList {
            while (iterator.hasNext()) {
                iterator.nextOrNull()?.let(::add)
            }
        }
    }

    private fun Iterator<Recipe>.nextOrNull(): Recipe? = try {
        next()
    } catch (_: IllegalArgumentException) {
        null
    }

    private class Snapshot(val version: Long, val recipes: Map<Material, List<Recipe>>)

    private companion object {
        private const val ANY_DURABILITY: Short = -1
    }
}
