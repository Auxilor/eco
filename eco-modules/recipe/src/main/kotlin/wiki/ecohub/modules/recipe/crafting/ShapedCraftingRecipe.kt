package wiki.ecohub.modules.recipe.crafting

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.ShapedRecipe
import wiki.ecohub.modules.recipe.crafting.ShapedCraftingRecipe.Companion.builder
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem

private const val GRID_SIZE = 9

/**
 * Shaped 3x3 crafting recipe.
 *
 * The parts list always has exactly nine entries, indexed by
 * [RecipePosition.index] (0 is the top left of the matrix, 8 the bottom
 * right). Empty slots are represented by [EmptyTestableItem] rather than null.
 *
 * Instances are created through [builder] and are only
 * live once [register] has been called.
 *
 * @constructor Create a new shaped crafting recipe.
 * @property plugin           The plugin that owns the recipe.
 * @param key              The recipe key, namespaced under the plugin's ID.
 * @param parts            The nine recipe parts, in matrix order.
 * @param output           The output.
 * @param permission       The permission required to craft, or null for none.
 * @param crafterSupported Whether the recipe also fires in the vanilla Crafter block.
 */
class ShapedCraftingRecipe private constructor(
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

    override fun test(matrix: Array<out ItemStack?>?): Boolean {
        if (matrix == null) {
            return false
        }

        val dynamicMatrix = matrix.asList()
        var matches = true
        for (i in 0 until GRID_SIZE) {
            if (!parts[i].matches(dynamicMatrix.getOrNull(i))) {
                matches = false
            }
        }

        return matches
    }

    override fun register() {
        Recipes.register(this)

        Recipes.scheduleBukkitRecipeRemoval(this.getKey())
        Recipes.scheduleBukkitRecipeRemoval(this.getDisplayedKey())

        val shapedRecipe = ShapedRecipe(this.getKey(), BukkitRecipeResults.resultOf(this.getOutput()))
        shapedRecipe.shape("012", "345", "678")
        for (i in 0 until GRID_SIZE) {
            if (parts[i] is EmptyTestableItem) {
                continue
            }

            val character = i.toString()[0]
            shapedRecipe.setIngredient(character, parts[i].getItem().type)
        }

        if (Eco.get().getEcoPlugin().configYml.getBool("displayed-recipes")) {
            val displayedRecipe = ShapedRecipe(this.getDisplayedKey(), BukkitRecipeResults.resultOf(this.getOutput()))
            displayedRecipe.shape("012", "345", "678")
            for (i in 0 until GRID_SIZE) {
                if (parts[i] is EmptyTestableItem) {
                    continue
                }

                val character = i.toString()[0]

                displayedRecipe.setIngredient(character, RecipeChoice.ExactChoice(DisplayedRecipeItems.displayItemsOf(parts[i])))
            }

            Recipes.queueBukkitRecipe(displayedRecipe)
        }

        Recipes.queueBukkitRecipe(shapedRecipe)

        if (this.crafterSupported) {
            val crafterKey = NamespacedKey(
                this.getKey().namespace,
                this.getKey().key + "_crafter"
            )
            Recipes.scheduleBukkitRecipeRemoval(crafterKey)

            val crafterRecipe = ShapedRecipe(crafterKey, BukkitRecipeResults.resultOf(this.getOutput()))
            crafterRecipe.shape("012", "345", "678")
            for (i in 0 until GRID_SIZE) {
                if (parts[i] is EmptyTestableItem) {
                    continue
                }
                val slotChar = i.toString()[0]
                crafterRecipe.setIngredient(
                    slotChar,
                    RecipeChoice.ExactChoice(parts[i].getItem().clone())
                )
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
     * Builder for [ShapedCraftingRecipe]s.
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
         * The nine recipe parts, in matrix order. Unset positions are null until
         * [build] replaces them with [EmptyTestableItem]s.
         */
        private val recipeParts: MutableList<TestableItem?> = MutableList(9) { null }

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
         * Set a recipe part.
         *
         * @param position The position of the recipe within a crafting matrix.
         * @param part     The part of the recipe.
         * @return The builder.
         */
        fun setRecipePart(
            position: RecipePosition,
            part: TestableItem
        ): Builder {
            recipeParts[position.index] = part
            return this
        }

        /**
         * Set a recipe part.
         *
         * @param position The index within a crafting matrix, from 0 (top left) to 8 (bottom right).
         * @param part     The part of the recipe.
         * @return The builder.
         */
        fun setRecipePart(
            position: Int,
            part: TestableItem
        ): Builder {
            recipeParts[position] = part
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
         * When true, [ShapedCraftingRecipe.register] additionally
         * registers a Bukkit [ShapedRecipe] at the key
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
         * Positions that have not been set count as air.
         *
         * @return If recipe parts are all air.
         */
        fun isAir(): Boolean {
            for (recipePart in this.recipeParts) {
                if (recipePart != null && recipePart !is EmptyTestableItem) {
                    return false
                }
            }
            return true
        }

        /**
         * Build the recipe.
         *
         * Any position that has not been set is filled with an [EmptyTestableItem].
         * The built recipe is not registered; call [ShapedCraftingRecipe.register]
         * on the result.
         *
         * @return The built recipe.
         */
        fun build(): ShapedCraftingRecipe {
            for (i in 0 until GRID_SIZE) {
                if (recipeParts[i] == null) {
                    recipeParts[i] = EmptyTestableItem()
                }
            }

            @Suppress("UNCHECKED_CAST")
            return ShapedCraftingRecipe(
                plugin,
                key.lowercase(),
                recipeParts as List<TestableItem>,
                checkNotNull(output),
                permission,
                crafterSupported
            )
        }
    }

    /**
     * Factories for [ShapedCraftingRecipe].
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
