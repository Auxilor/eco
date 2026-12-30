package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.ShapedRecipe
import wiki.ecohub.modules.recipe.crafting.BukkitRecipeResults
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.workstation.CrafterRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.Collections

private const val GRID_SIZE = 9

/**
 * A custom crafter (auto-crafter) recipe.
 *
 * Wraps a 3x3 grid of up to nine ingredient slots. Each slot is defined by a
 * [TestableItem] predicate (for match logic) and
 * a display [ItemStack] (registered with Bukkit as an
 * [RecipeChoice.ExactChoice] so the crafter UI shows the correct icon).
 *
 * When [register] is called and the recipe has an output, a Bukkit
 * [ShapedRecipe] is also registered under the key
 * `<namespace>:<key>_crafter` so the vanilla crafter block can preview and
 * execute the recipe. If the output is null, only the eco-side registration happens.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new crafter recipe.
 * @param key          Unique recipe identifier.
 * @param output       The item produced, or null.
 * @param permission   The permission required to use this recipe, or null.
 * @property parts        The nine ingredient predicates, in matrix order.
 * @property partDisplays The nine display items, in matrix order.
 * @property isShapeless Whether the recipe is flagged as shapeless.
 */
class CrafterRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The ingredient predicates for all nine crafter slots (indices 0-8,
     * left-to-right, top-to-bottom). Null entries represent empty slots.
     */
    val parts: List<TestableItem?>,

    /**
     * The display items for all nine crafter slots, in matrix order.
     *
     * These are registered with Bukkit as [RecipeChoice.ExactChoice]s so
     * the crafter block shows the correct ingredient icons.
     */
    val partDisplays: List<ItemStack?>,

    /**
     * Whether this recipe is flagged as shapeless, meaning ingredients may be placed in
     * any order.
     *
     * This is only a flag carried on the recipe for consumers to act on;
     * [register] always registers a shaped Bukkit recipe regardless of its value.
     */
    val isShapeless: Boolean
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)

        val output = output ?: return

        val crafterKey = NamespacedKey(key.namespace, key.key + "_crafter")

        val shapedRecipe = ShapedRecipe(crafterKey, BukkitRecipeResults.resultOf(output))

        val slotChars = CharArray(9)
        for (i in 0 until GRID_SIZE) {
            if (parts[i] != null && partDisplays[i] != null) {
                slotChars[i] = 'A' + i
            } else {
                slotChars[i] = ' '
            }
        }

        val row0 = "" + slotChars[0] + slotChars[1] + slotChars[2]
        val row1 = "" + slotChars[3] + slotChars[4] + slotChars[5]
        val row2 = "" + slotChars[6] + slotChars[7] + slotChars[8]
        shapedRecipe.shape(row0, row1, row2)

        for (i in 0 until GRID_SIZE) {
            val display = partDisplays[i]
            if (parts[i] != null && display != null) {
                val slotChar = slotChars[i]
                shapedRecipe.setIngredient(slotChar, RecipeChoice.ExactChoice(display.clone()))
            }
        }

        Recipes.queueBukkitRecipe(shapedRecipe)
        WorkstationRecipes.trackBukkitKey(crafterKey)
    }

    /**
     * Builder for [CrafterRecipe].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item produced, or null.
     */
    class Builder internal constructor(
        /**
         * The unique recipe identifier.
         */
        private val key: NamespacedKey,

        /**
         * The item produced, or null.
         */
        private val output: ItemStack?
    ) {
        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * The nine ingredient predicates, in matrix order. Defaults to all null.
         */
        private var parts: List<TestableItem?> = Collections.synchronizedList(ArrayList(arrayOfNulls<TestableItem>(9).asList()))

        /**
         * The nine display items, in matrix order. Defaults to all null.
         */
        private var partDisplays: List<ItemStack?> = Collections.synchronizedList(ArrayList(arrayOfNulls<ItemStack>(9).asList()))

        /**
         * Whether the recipe is flagged as shapeless.
         */
        private var shapeless = false

        /**
         * Set the ingredient predicates and their corresponding display items.
         *
         * Both lists must have exactly nine elements (null for empty slots).
         *
         * @param parts    The ingredient predicates.
         * @param displays The display items registered with Bukkit.
         * @return This builder.
         */
        fun parts(parts: List<TestableItem?>, displays: List<ItemStack?>): Builder {
            this.parts = parts
            this.partDisplays = displays
            return this
        }

        /**
         * Set whether this recipe is flagged as shapeless.
         *
         * The flag is exposed through [CrafterRecipe.isShapeless]; the Bukkit
         * recipe registered by [CrafterRecipe.register] is always shaped.
         *
         * @param shapeless True to flag ingredients as matching in any order.
         * @return This builder.
         */
        fun shapeless(shapeless: Boolean): Builder {
            this.shapeless = shapeless
            return this
        }

        /**
         * Set the permission required to use this recipe.
         *
         * @param permission The permission node.
         * @return This builder.
         */
        fun permission(permission: String): Builder {
            this.permission = permission
            return this
        }

        /**
         * Build the [CrafterRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): CrafterRecipe = CrafterRecipe(key, output, permission, parts, partDisplays, shapeless)
    }

    /**
     * Builders and defaults for [CrafterRecipe].
     */
    companion object {
        /**
         * Create a new builder for a [CrafterRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item produced, or null.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?
        ): Builder = Builder(key, output)
    }
}
