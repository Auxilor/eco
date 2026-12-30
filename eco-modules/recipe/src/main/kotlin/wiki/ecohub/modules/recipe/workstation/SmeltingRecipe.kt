package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.BlastingRecipe
import org.bukkit.inventory.CampfireRecipe
import org.bukkit.inventory.CookingRecipe
import org.bukkit.inventory.FurnaceRecipe
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.SmokingRecipe
import wiki.ecohub.modules.recipe.crafting.BukkitRecipeResults
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.workstation.SmeltingRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom smelting recipe for furnace-type workstations.
 *
 * Supports all four cooking workstations via [SmeltingType]. When both an output
 * and an [inputDisplay] item are provided, a matching
 * Bukkit cooking recipe is registered so the recipe appears in the recipe book.
 * The [TestableItem] predicate is used at
 * runtime to validate the actual item in the input slot, allowing custom item
 * matching beyond what Bukkit's exact-choice supports.
 *
 * Default cook times per type:
 * - [SmeltingType.FURNACE] - 200 ticks
 * - [SmeltingType.BLAST_FURNACE] / [SmeltingType.SMOKER] - 100 ticks
 * - [SmeltingType.CAMPFIRE] - 600 ticks
 *
 * Pass a non-negative value to [Builder.cookTime] to override the default.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new smelting recipe.
 * @param key          Unique recipe identifier.
 * @param output       The item produced, or null.
 * @param permission   The permission required to use this recipe, or null.
 * @property input        The input item predicate.
 * @property inputDisplay The display item registered with Bukkit, or null.
 * @property smeltingType The workstation type.
 * @property cookTime     The cook time in ticks, or `-1` for the type default.
 * @property experience   The experience awarded on completion.
 * @property requiredFuel The fuel the furnace must burn, or null for any fuel.
 */
class SmeltingRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The input item predicate used to match the ingredient at runtime.
     */
    val input: TestableItem,

    /**
     * The display item registered with Bukkit's recipe system.
     *
     * If null, or if the recipe has no output, no Bukkit recipe is registered and the
     * recipe will not appear in the recipe book.
     */
    val inputDisplay: ItemStack?,

    /**
     * The smelting workstation type this recipe targets.
     */
    val smeltingType: SmeltingType,

    /**
     * The cook time as configured, in ticks.
     *
     * A value of `-1` (or any negative value) means the default for the
     * recipe's [SmeltingType] is used when registering with Bukkit.
     */
    val cookTime: Int,

    /**
     * The experience points awarded when the recipe completes.
     */
    val experience: Float,

    /**
     * The fuel the furnace must burn to cook this recipe, or null for any fuel.
     */
    val requiredFuel: TestableItem?
) : WorkstationRecipe(key, output, permission) {
    /**
     * Get the effective cook time, falling back to the type-specific default when no
     * explicit cook time was configured.
     *
     * @return The cook time in ticks.
     */
    private fun resolvedCookTime(): Int {
        if (cookTime >= 0) {
            return cookTime
        }
        return when (smeltingType) {
            SmeltingType.FURNACE -> DEFAULT_FURNACE
            SmeltingType.BLAST_FURNACE -> DEFAULT_BLAST_SMOKER
            SmeltingType.SMOKER -> DEFAULT_BLAST_SMOKER
            SmeltingType.CAMPFIRE -> DEFAULT_CAMPFIRE
        }
    }

    override fun register() {
        WorkstationRecipes.register(this)

        val output = output ?: return
        val inputDisplay = inputDisplay ?: return

        val ingredient = RecipeChoice.ExactChoice(inputDisplay)
        val time = resolvedCookTime()
        val result = BukkitRecipeResults.resultOf(output)

        val bukkitRecipe: CookingRecipe<*> = when (smeltingType) {
            SmeltingType.FURNACE -> FurnaceRecipe(key, result, ingredient, experience, time)
            SmeltingType.BLAST_FURNACE -> BlastingRecipe(key, result, ingredient, experience, time)
            SmeltingType.SMOKER -> SmokingRecipe(key, result, ingredient, experience, time)
            SmeltingType.CAMPFIRE -> CampfireRecipe(key, result, ingredient, experience, time)
        }

        Recipes.queueBukkitRecipe(bukkitRecipe)
        WorkstationRecipes.trackBukkitKey(key)
    }

    /**
     * Builder for [SmeltingRecipe].
     *
     * @constructor Create a new builder.
     * @param key          Unique recipe identifier.
     * @param output       The item produced, or null.
     * @param input        The input item predicate.
     * @param smeltingType The workstation type.
     */
    class Builder internal constructor(
        /**
         * The unique recipe identifier.
         */
        private val key: NamespacedKey,

        /**
         * The item produced, or null.
         */
        private val output: ItemStack?,

        /**
         * The input item predicate.
         */
        private val input: TestableItem,

        /**
         * The workstation type.
         */
        private val smeltingType: SmeltingType
    ) {
        /**
         * The display item registered with Bukkit.
         */
        private var inputDisplay: ItemStack? = null

        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * The cook time in ticks, or `-1` for the type-specific default.
         */
        private var cookTime = -1

        /**
         * The experience awarded on completion.
         */
        private var experience = 0f

        /**
         * The fuel the furnace must burn.
         */
        private var requiredFuel: TestableItem? = null

        /**
         * Set the fuel the furnace must burn to cook this recipe.
         *
         * @param requiredFuel The fuel.
         * @return This builder.
         */
        fun requiredFuel(requiredFuel: TestableItem): Builder {
            this.requiredFuel = requiredFuel
            return this
        }

        /**
         * Set the cook time override.
         *
         * @param cookTime Duration in ticks. Pass `-1` (default) to use the
         *                 type-specific default.
         * @return This builder.
         */
        fun cookTime(cookTime: Int): Builder {
            this.cookTime = cookTime
            return this
        }

        /**
         * Set the experience awarded on completion.
         *
         * @param experience Experience points. Defaults to `0`.
         * @return This builder.
         */
        fun experience(experience: Float): Builder {
            this.experience = experience
            return this
        }

        /**
         * Set the display item registered with Bukkit's recipe system.
         *
         * Required for the recipe to appear in the recipe book. The display item
         * is matched via [RecipeChoice.ExactChoice].
         *
         * @param inputDisplay The display item.
         * @return This builder.
         */
        fun inputDisplay(inputDisplay: ItemStack): Builder {
            this.inputDisplay = inputDisplay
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
         * Build the [SmeltingRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): SmeltingRecipe = SmeltingRecipe(key, output, permission, input, inputDisplay, smeltingType, cookTime, experience, requiredFuel)
    }

    /**
     * Builders and defaults for [SmeltingRecipe].
     */
    companion object {
        /**
         * Default cook time, in ticks, for [SmeltingType.FURNACE].
         */
        private const val DEFAULT_FURNACE = 200

        /**
         * Default cook time, in ticks, for [SmeltingType.BLAST_FURNACE] and
         * [SmeltingType.SMOKER].
         */
        private const val DEFAULT_BLAST_SMOKER = 100

        /**
         * Default cook time, in ticks, for [SmeltingType.CAMPFIRE].
         */
        private const val DEFAULT_CAMPFIRE = 600

        /**
         * Create a new builder for a [SmeltingRecipe].
         *
         * @param key          Unique recipe identifier.
         * @param output       The item produced, or null.
         * @param input        The input item predicate.
         * @param smeltingType The workstation type.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            input: TestableItem,
            smeltingType: SmeltingType
        ): Builder = Builder(key, output, input, smeltingType)
    }
}
