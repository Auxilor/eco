package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.workstation.GrindstoneRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom grindstone recipe.
 *
 * Matches when one or two qualifying items are placed in the grindstone slots.
 * At minimum [item1] must be present; [item2]
 * is optional and represents the second input slot. Detection is packet-based.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new grindstone recipe.
 * @param key          Unique recipe identifier.
 * @param output       The item produced, or null.
 * @param permission   The permission required to use this recipe, or null.
 * @property item1        The required first input item.
 * @property item2        The optional second input item, or null.
 * @property item1Display The display item for the first input slot, or null.
 * @property item2Display The display item for the second input slot, or null.
 */
class GrindstoneRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The required item predicate for the first grindstone input slot.
     */
    val item1: TestableItem,

    /**
     * The optional item predicate for the second grindstone input slot, or null if only one input is required.
     */
    val item2: TestableItem?,

    /**
     * The display item registered for the first grindstone input slot, or null if not set.
     */
    val item1Display: ItemStack?,

    /**
     * The display item registered for the second grindstone input slot, or null if not set.
     */
    val item2Display: ItemStack?
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)
    }

    /**
     * Builder for [GrindstoneRecipe].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item produced, or null.
     * @param item1  The required first input item.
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
         * The required first input item.
         */
        private val item1: TestableItem
    ) {
        /**
         * The optional second input item.
         */
        private var item2: TestableItem? = null

        /**
         * The display item for the first input slot.
         */
        private var item1Display: ItemStack? = null

        /**
         * The display item for the second input slot.
         */
        private var item2Display: ItemStack? = null

        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * Set the optional second input item.
         *
         * @param item2 The item predicate, or null for no second input requirement.
         * @return This builder.
         */
        fun item2(item2: TestableItem?): Builder {
            this.item2 = item2
            return this
        }

        /**
         * Set the display item for the first grindstone input slot.
         *
         * @param item1Display The display item.
         * @return This builder.
         */
        fun item1Display(item1Display: ItemStack?): Builder {
            this.item1Display = item1Display
            return this
        }

        /**
         * Set the display item for the second grindstone input slot.
         *
         * @param item2Display The display item.
         * @return This builder.
         */
        fun item2Display(item2Display: ItemStack?): Builder {
            this.item2Display = item2Display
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
         * Build the [GrindstoneRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): GrindstoneRecipe = GrindstoneRecipe(key, output, permission, item1, item2, item1Display, item2Display)
    }

    /**
     * Builders and defaults for [GrindstoneRecipe].
     */
    companion object {
        /**
         * Create a new builder for a [GrindstoneRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item produced, or null.
         * @param item1  The required first input item predicate.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            item1: TestableItem
        ): Builder = Builder(key, output, item1)
    }
}
