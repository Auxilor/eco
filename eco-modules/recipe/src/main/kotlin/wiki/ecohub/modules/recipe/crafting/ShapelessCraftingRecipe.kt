package wiki.ecohub.modules.recipe.crafting

import com.google.common.annotations.Beta
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.ShapelessRecipe
import wiki.ecohub.modules.recipe.crafting.ShapelessCraftingRecipe.Companion.builder
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.Collections

/**
 * Shapeless crafting recipe.
 *
 * The parts list holds one entry per required ingredient, in no particular order, and
 * unlike [ShapedCraftingRecipe] it is not padded to nine entries. A matrix matches
 * when every non-empty stack in it consumes a distinct part and no parts are left over.
 *
 * Instances are created through [builder] and are only live
 * once [register] has been called.
 *
 * @constructor Create a new shapeless crafting recipe.
 * @property plugin           The plugin that owns the recipe.
 * @param key              The recipe key, namespaced under the plugin's ID.
 * @param parts            The recipe parts, one per required ingredient.
 * @param output           The output.
 * @param permission       The permission required to craft, or null for none.
 * @param crafterSupported Whether the recipe also fires in the vanilla Crafter block.
 */
@Beta
class ShapelessCraftingRecipe private constructor(
    /**
     * The plugin.
     */
    val plugin: EcoPlugin,
    key: String,

    /**
     * Recipe parts.
     */
    private val parts: List<TestableItem>,

    /**
     * The recipe's output.
     */
    private val output: ItemStack,
    permission: String?,

    /**
     * Whether this recipe also fires inside the vanilla Crafter block.
     */
    private val crafterSupported: Boolean
) : CraftingRecipe {
    /**
     * The key of the recipe.
     */
    private val key: NamespacedKey = plugin.namespacedKeyFactory.create(key)

    /**
     * The key of the displayed recipe.
     */
    private val displayedKey: NamespacedKey = plugin.namespacedKeyFactory.create(key + "_displayed")

    /**
     * The permission.
     */
    private val permission: String? = if (permission == null || permission.isBlank()) null else permission

    override fun isCrafterSupported(): Boolean = this.crafterSupported

    /**
     * Make a new test, holding a fresh mutable copy of this recipe's parts.
     *
     * @return The test.
     */
    fun newTest(): RecipeTest = RecipeTest(this)

    override fun test(matrix: Array<out ItemStack?>?): Boolean {
        if (matrix == null) {
            return false
        }

        val test = newTest()

        for (stack in matrix) {
            if (stack == null || stack.type.isAir || stack.amount <= 0) {
                continue
            }

            if (test.matchAndRemove(stack) == null) {
                return false
            }
        }

        return test.remaining.isEmpty()
    }

    /**
     * Implementation notes:
     * - `if (part is EmptyTestableItem)`: Mirror ShapedCraftingRecipe: skip empty/AIR parts so Bukkit
     *   doesn't reject the recipe with IllegalArgumentException.
     */
    override fun register() {
        Recipes.register(this)

        Recipes.scheduleBukkitRecipeRemoval(this.getKey())
        Recipes.scheduleBukkitRecipeRemoval(this.getDisplayedKey())

        val shapelessRecipe = ShapelessRecipe(this.getKey(), BukkitRecipeResults.resultOf(this.getOutput()))
        for (part in parts) {
            if (part is EmptyTestableItem) {
                continue
            }
            shapelessRecipe.addIngredient(part.getItem().type)
        }

        if (Eco.get().getEcoPlugin().configYml.getBool("displayed-recipes")) {
            val displayedRecipe = ShapelessRecipe(this.getDisplayedKey(), BukkitRecipeResults.resultOf(this.getOutput()))
            for (part in parts) {
                displayedRecipe.addIngredient(RecipeChoice.ExactChoice(DisplayedRecipeItems.displayItemsOf(part)))
            }

            Recipes.queueBukkitRecipe(displayedRecipe)
        }

        Recipes.queueBukkitRecipe(shapelessRecipe)

        if (this.crafterSupported) {
            val crafterKey = NamespacedKey(
                this.getKey().namespace,
                this.getKey().key + "_crafter"
            )
            Recipes.scheduleBukkitRecipeRemoval(crafterKey)

            val crafterRecipe = ShapelessRecipe(crafterKey, BukkitRecipeResults.resultOf(this.getOutput()))
            for (part in parts) {
                if (part is EmptyTestableItem) {
                    continue
                }
                crafterRecipe.addIngredient(RecipeChoice.ExactChoice(part.getItem().clone()))
            }
            Recipes.queueBukkitRecipe(crafterRecipe)
        }
    }

    /**
     * Get the parts.
     *
     * @return The parts.
     */
    override fun getParts(): List<TestableItem> = this.parts

    /**
     * Get the key.
     *
     * @return The key.
     */
    override fun getKey(): NamespacedKey = this.key

    /**
     * Get the displayed key.
     *
     * @return The displayed key.
     */
    override fun getDisplayedKey(): NamespacedKey = this.displayedKey

    /**
     * Get the output.
     *
     * @return The output.
     */
    override fun getOutput(): ItemStack = this.output

    /**
     * Get the permission.
     *
     * @return The permission.
     */
    override fun getPermission(): String? = permission

    /**
     * Builder for [ShapelessCraftingRecipe]s.
     *
     * @constructor Create a new recipe builder.
     * @param plugin The plugin that owns the recipe.
     * @param key    The recipe key.
     */
    class Builder internal constructor(
        /**
         * The plugin that created the recipe.
         */
        private val plugin: EcoPlugin,

        /**
         * The key of the recipe.
         */
        private val key: String
    ) {
        /**
         * The recipe parts, in the order they were added.
         */
        private val recipeParts: MutableList<TestableItem> = Collections.synchronizedList(ArrayList())

        /**
         * The output of the recipe.
         */
        private var output: ItemStack? = null

        /**
         * The permission for the recipe.
         */
        private var permission: String? = null

        /**
         * Whether the recipe also fires in the vanilla Crafter block.
         */
        private var crafterSupported = false

        /**
         * Add a recipe part.
         *
         * @param part The part of the recipe.
         * @return The builder.
         */
        fun addRecipePart(part: TestableItem): Builder {
            recipeParts.add(part)
            return this
        }

        /**
         * Set the output of the recipe.
         *
         * @param output The output.
         * @return The builder.
         */
        fun setOutput(output: ItemStack): Builder {
            this.output = output
            return this
        }

        /**
         * Set the permission required to craft the recipe.
         *
         * @param permission The permission.
         * @return The builder.
         */
        fun setPermission(permission: String?): Builder {
            this.permission = permission
            return this
        }

        /**
         * Set whether the recipe also fires in the vanilla Crafter block.
         *
         * When true, [ShapelessCraftingRecipe.register] additionally
         * registers a Bukkit [ShapelessRecipe] at the key
         * `<namespace>:<key>_crafter` with [RecipeChoice.ExactChoice]
         * ingredients so the Crafter can match it; `AutocrafterPatch`
         * will not cancel events fired for these recipes.
         *
         * @param crafterSupported Whether to enable Crafter support.
         * @return The builder.
         */
        fun setCrafterSupported(crafterSupported: Boolean): Builder {
            this.crafterSupported = crafterSupported
            return this
        }

        /**
         * Check if recipe parts are all air.
         *
         * Returns true if no parts have been added at all.
         *
         * @return If recipe parts are all air.
         */
        fun isAir(): Boolean {
            for (recipePart in this.recipeParts) {
                if (recipePart !is EmptyTestableItem) {
                    return false
                }
            }
            return true
        }

        /**
         * Build the recipe.
         *
         * The built recipe is not registered; call
         * [ShapelessCraftingRecipe.register] on the result.
         *
         * @return The built recipe.
         */
        fun build(): ShapelessCraftingRecipe = ShapelessCraftingRecipe(plugin, key.lowercase(), recipeParts, checkNotNull(output), permission, crafterSupported)
    }

    /**
     * Stateful, single-use test for shapeless recipes.
     *
     * Each call to [matchAndRemove] consumes at most one remaining part,
     * so a recipe is satisfied when every input has matched and nothing remains.
     *
     * @constructor Create a new test over a copy of the recipe's parts.
     * @param recipe The recipe to test against.
     */
    class RecipeTest internal constructor(recipe: ShapelessCraftingRecipe) {
        /**
         * The remaining items left to be found.
         */
        internal val remaining: MutableList<TestableItem> = Collections.synchronizedList(ArrayList(recipe.getParts()))

        /**
         * If the item is in the recipe, remove it from the remaining items to test and
         * return the matching item.
         *
         * @param itemStack The item.
         * @return The matching item, or null if no match was found.
         */
        fun matchAndRemove(itemStack: ItemStack): TestableItem? {
            if (remaining.isEmpty() && !EmptyTestableItem().matches(itemStack)) {
                return null
            }

            val match = remaining.stream()
                .filter { item -> item.matches(itemStack) }
                .findFirst()

            match.ifPresent { remaining.remove(it) }

            return match.orElse(null)
        }
    }

    /**
     * Factories for [ShapelessCraftingRecipe].
     */
    companion object {
        /**
         * Create a new recipe builder.
         *
         * The key is lowercased and namespaced under the plugin's ID when the recipe is built.
         *
         * @param plugin The plugin that owns the recipe.
         * @param key    The recipe key.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            plugin: EcoPlugin,
            key: String
        ): Builder = Builder(plugin, key)
    }
}
