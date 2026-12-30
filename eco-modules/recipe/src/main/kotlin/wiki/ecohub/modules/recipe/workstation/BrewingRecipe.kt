package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.workstation.BrewingRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom brewing stand recipe.
 *
 * Matches when a qualifying [ingredient] is placed above
 * a qualifying [base] potion in a brewing stand. Detection is
 * packet-based; the vanilla brewing stand is not used directly.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new brewing recipe.
 * @param key        Unique recipe identifier.
 * @param output     The item produced, or null.
 * @param permission The permission required to use this recipe, or null.
 * @property base       The required base item.
 * @property ingredient The required ingredient item.
 * @property brewTime   The brew duration in ticks.
 * @property fuelCost   The fuel each brew uses, or [DEFAULT_FUEL_COST] to follow `custom-brewing-uses-fuel`.
 * @property requiredFuel The fuel the brewing stand must hold, or null for any fuel.
 */
class BrewingRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The required base item predicate, placed in one of the three bottle slots.
     */
    val base: TestableItem,

    /**
     * The required ingredient item predicate, placed in the top ingredient slot.
     */
    val ingredient: TestableItem,

    /**
     * The brew duration in ticks.
     */
    val brewTime: Int,

    /**
     * The fuel each brew uses, or [DEFAULT_FUEL_COST] to follow `custom-brewing-uses-fuel`.
     */
    val fuelCost: Int,

    /**
     * The fuel the brewing stand must hold, or null for any fuel.
     */
    val requiredFuel: TestableItem?
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)
    }

    /**
     * Builder for [BrewingRecipe].
     *
     * @constructor Create a new builder.
     * @param key        Unique recipe identifier.
     * @param output     The item produced, or null.
     * @param base       The required base item.
     * @param ingredient The required ingredient item.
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
         * The required base item.
         */
        private val base: TestableItem,

        /**
         * The required ingredient item.
         */
        private val ingredient: TestableItem
    ) {
        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * The brew duration in ticks.
         */
        private var brewTime = DEFAULT_BREW_TIME

        /**
         * The fuel each brew uses.
         */
        private var fuelCost = DEFAULT_FUEL_COST

        /**
         * The fuel the brewing stand must hold.
         */
        private var requiredFuel: TestableItem? = null

        /**
         * Set the brew duration.
         *
         * @param brewTime Duration in ticks. Defaults to `400`.
         * @return This builder.
         */
        fun brewTime(brewTime: Int): Builder {
            this.brewTime = brewTime
            return this
        }

        /**
         * Set the fuel each brew uses. A recipe with a fuel cost uses fuel even when
         * `custom-brewing-uses-fuel` is off.
         *
         * @param fuelCost The fuel units used per brew.
         * @return This builder.
         */
        fun fuelCost(fuelCost: Int): Builder {
            this.fuelCost = fuelCost
            return this
        }

        /**
         * Set the fuel the brewing stand must hold. A recipe with a required fuel uses fuel even
         * when `custom-brewing-uses-fuel` is off.
         *
         * @param requiredFuel The fuel.
         * @return This builder.
         */
        fun requiredFuel(requiredFuel: TestableItem): Builder {
            this.requiredFuel = requiredFuel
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
         * Build the [BrewingRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): BrewingRecipe = BrewingRecipe(key, output, permission, base, ingredient, brewTime, fuelCost, requiredFuel)
    }

    /**
     * Builders and defaults for [BrewingRecipe].
     */
    companion object {
        /**
         * The brew time used when the builder is not given one.
         */
        private const val DEFAULT_BREW_TIME = 400

        /**
         * The fuel cost of a recipe that does not set one: 1 fuel when `custom-brewing-uses-fuel` is on,
         * otherwise none.
         */
        const val DEFAULT_FUEL_COST = -1

        /**
         * Create a new builder for a [BrewingRecipe].
         *
         * @param key        Unique recipe identifier.
         * @param output     The item produced, or null.
         * @param base       The required base item predicate.
         * @param ingredient The required ingredient item predicate.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            base: TestableItem,
            ingredient: TestableItem
        ): Builder = Builder(key, output, base, ingredient)
    }
}
