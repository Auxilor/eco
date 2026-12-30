package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.workstation.AnvilRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom anvil recipe.
 *
 * Matches when a player places a qualifying [base] item (and
 * optionally a [material] item) in an anvil. The packet
 * handler validates both inputs against their [TestableItem]
 * predicates at interact-time.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new anvil recipe.
 * @param key             Unique recipe identifier.
 * @param output          The item produced, or null.
 * @param permission      The permission required to use this recipe, or null.
 * @property base            The required base item.
 * @property material        The optional material item, or null.
 * @property baseDisplay     The display item for the base slot, or null.
 * @property materialDisplay The display item for the material slot, or null.
 * @property resultName      The name applied to the result, or null.
 * @property repairCost      The experience level cost.
 */
class AnvilRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The required base item placed in the left anvil slot.
     */
    val base: TestableItem,

    /**
     * The optional material placed in the right anvil slot, or null if no material is required.
     */
    val material: TestableItem?,

    /**
     * The display item registered for the base slot, or null if not set.
     */
    val baseDisplay: ItemStack?,

    /**
     * The display item registered for the material slot, or null if not set.
     */
    val materialDisplay: ItemStack?,

    /**
     * The display name applied to the result item, or null to leave the output name unchanged.
     */
    val resultName: String?,

    /**
     * The experience level cost of this recipe, in levels.
     */
    val repairCost: Int
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)
    }

    /**
     * Builder for [AnvilRecipe].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item produced, or null.
     * @param base   The required base item.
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
        private val base: TestableItem
    ) {
        /**
         * The optional material item.
         */
        private var material: TestableItem? = null

        /**
         * The display item for the base slot.
         */
        private var baseDisplay: ItemStack? = null

        /**
         * The display item for the material slot.
         */
        private var materialDisplay: ItemStack? = null

        /**
         * The name applied to the result item.
         */
        private var resultName: String? = null

        /**
         * The experience level cost.
         */
        private var repairCost = DEFAULT_REPAIR_COST

        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * Set the material item for the right anvil slot.
         *
         * @param material The material predicate, or null for no material requirement.
         * @return This builder.
         */
        fun material(material: TestableItem?): Builder {
            this.material = material
            return this
        }

        /**
         * Set the display item for the base slot.
         *
         * @param baseDisplay The display item.
         * @return This builder.
         */
        fun baseDisplay(baseDisplay: ItemStack?): Builder {
            this.baseDisplay = baseDisplay
            return this
        }

        /**
         * Set the display item for the material slot.
         *
         * @param materialDisplay The display item.
         * @return This builder.
         */
        fun materialDisplay(materialDisplay: ItemStack?): Builder {
            this.materialDisplay = materialDisplay
            return this
        }

        /**
         * Set the display name applied to the result item.
         *
         * @param resultName The name to apply, or null to leave the output name unchanged.
         * @return This builder.
         */
        fun resultName(resultName: String?): Builder {
            this.resultName = resultName
            return this
        }

        /**
         * Set the experience level cost of this recipe.
         *
         * @param repairCost Cost in levels. Defaults to `1`.
         * @return This builder.
         */
        fun repairCost(repairCost: Int): Builder {
            this.repairCost = repairCost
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
         * Build the [AnvilRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): AnvilRecipe = AnvilRecipe(key, output, permission, base, material, baseDisplay, materialDisplay, resultName, repairCost)
    }

    /**
     * Builders and defaults for [AnvilRecipe].
     */
    companion object {
        /**
         * The repair cost used when the builder is not given one.
         */
        private const val DEFAULT_REPAIR_COST = 1

        /**
         * Create a new builder for an [AnvilRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item produced, or null.
         * @param base   The required base item.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            base: TestableItem
        ): Builder = Builder(key, output, base)
    }
}
