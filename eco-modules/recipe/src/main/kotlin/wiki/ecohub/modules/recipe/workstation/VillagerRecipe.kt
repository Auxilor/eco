package wiki.ecohub.modules.recipe.workstation

import org.bukkit.NamespacedKey
import org.bukkit.entity.Villager
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.workstation.VillagerRecipe.Companion.builder
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * A custom villager (or wandering trader) trade recipe.
 *
 * Represents a two-input trade: [input1] is the primary
 * payment item; [input2] is an optional second payment.
 * Trades can be restricted to a specific [profession][Villager.profession]
 * and minimum villager level, or flagged for wandering traders instead.
 *
 * The [chance] field controls the probability that this
 * trade appears in the villager's offer list on each refresh.
 *
 * Use [builder] to construct instances.
 *
 * @constructor Create a new villager trade recipe.
 * @param key             Unique recipe identifier.
 * @param output          The item given to the player, or null.
 * @param permission      The permission required to use this recipe, or null.
 * @property input1          The primary payment item predicate.
 * @property input2          The optional secondary payment item predicate, or null.
 * @property input1Display   The display item for the primary payment slot, or null.
 * @property input2Display   The display item for the secondary payment slot, or null.
 * @property profession      The profession restriction, or null for any profession.
 * @property minLevel        The minimum villager level.
 * @property chance          The probability this trade appears on offer refresh.
 * @property isWanderingTrader Whether this trade targets wandering traders.
 * @property villagerXp      The XP awarded to the villager on trade completion.
 */
class VillagerRecipe private constructor(
    key: NamespacedKey,
    output: ItemStack?,
    permission: String?,

    /**
     * The primary payment item predicate.
     */
    val input1: TestableItem,

    /**
     * The optional secondary payment item predicate, or null if no second payment is required.
     */
    val input2: TestableItem?,

    /**
     * The display item for the primary payment slot, or null if not set.
     */
    val input1Display: ItemStack?,

    /**
     * The display item for the secondary payment slot, or null if not set.
     */
    val input2Display: ItemStack?,

    /**
     * The namespaced key of the villager profession this trade is restricted to, such as `minecraft:librarian`, or null to match any profession.
     */
    val profession: String?,

    /**
     * The minimum villager level required for this trade to appear.
     * Minimum level (1-5). `0` means no restriction.
     */
    val minLevel: Int,

    /**
     * The probability that this trade appears in a villager's offer list on refresh.
     * Chance in the range `[0.0, 1.0]`.
     */
    val chance: Double,

    /**
     * Whether this trade targets wandering traders instead of regular villagers.
     */
    val isWanderingTrader: Boolean,

    /**
     * The XP awarded to the villager when this trade is completed.
     * `0` means no XP is awarded.
     */
    val villagerXp: Int
) : WorkstationRecipe(key, output, permission) {
    override fun register() {
        WorkstationRecipes.register(this)
    }

    /**
     * Builder for [VillagerRecipe].
     *
     * @constructor Create a new builder.
     * @param key    Unique recipe identifier.
     * @param output The item given to the player, or null.
     * @param input1 The primary payment item predicate.
     */
    class Builder internal constructor(
        /**
         * The unique recipe identifier.
         */
        private val key: NamespacedKey,

        /**
         * The item given to the player, or null.
         */
        private val output: ItemStack?,

        /**
         * The primary payment item predicate.
         */
        private val input1: TestableItem
    ) {
        /**
         * The optional secondary payment item predicate.
         */
        private var input2: TestableItem? = null

        /**
         * The display item for the primary payment slot.
         */
        private var input1Display: ItemStack? = null

        /**
         * The display item for the secondary payment slot.
         */
        private var input2Display: ItemStack? = null

        /**
         * The profession restriction.
         */
        private var profession: String? = null

        /**
         * The minimum villager level required for this trade.
         */
        private var minLevel = DEFAULT_MIN_LEVEL

        /**
         * The probability this trade appears on offer refresh.
         */
        private var chance = DEFAULT_CHANCE

        /**
         * Whether this trade targets wandering traders.
         */
        private var wanderingTrader = DEFAULT_WANDERING_TRADER

        /**
         * The XP awarded to the villager on trade completion.
         */
        private var villagerXp = DEFAULT_VILLAGER_XP

        /**
         * The permission required to use the recipe.
         */
        private var permission: String? = null

        /**
         * Set the optional secondary payment item.
         *
         * @param input2 The item predicate, or null for no second payment.
         * @return This builder.
         */
        fun input2(input2: TestableItem?): Builder {
            this.input2 = input2
            return this
        }

        /**
         * Set the display item for the primary payment slot.
         *
         * @param input1Display The display item, or null.
         * @return This builder.
         */
        fun input1Display(input1Display: ItemStack?): Builder {
            this.input1Display = input1Display
            return this
        }

        /**
         * Set the display item for the secondary payment slot.
         *
         * @param input2Display The display item, or null.
         * @return This builder.
         */
        fun input2Display(input2Display: ItemStack?): Builder {
            this.input2Display = input2Display
            return this
        }

        /**
         * Restrict this trade to a specific villager profession.
         *
         * @param profession The profession, or null to match any profession.
         * @return This builder.
         */
        fun profession(profession: String?): Builder {
            this.profession = profession
            return this
        }

        /**
         * Set the minimum villager level required for this trade.
         *
         * @param minLevel Minimum level (1-5). Defaults to `0` (no restriction).
         * @return This builder.
         */
        fun minLevel(minLevel: Int): Builder {
            this.minLevel = minLevel
            return this
        }

        /**
         * Set the probability this trade appears on offer refresh.
         *
         * @param chance Value in `[0.0, 1.0]`. Defaults to `1.0`.
         * @return This builder.
         */
        fun chance(chance: Double): Builder {
            this.chance = chance
            return this
        }

        /**
         * Set whether this trade targets wandering traders instead of regular villagers.
         *
         * @param wanderingTrader True for wandering trader trades.
         * @return This builder.
         */
        fun wanderingTrader(wanderingTrader: Boolean): Builder {
            this.wanderingTrader = wanderingTrader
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
         * Set the XP awarded to the villager on trade completion.
         *
         * @param villagerXp XP amount. Defaults to `0`.
         * @return This builder.
         */
        fun villagerXp(villagerXp: Int): Builder {
            this.villagerXp = villagerXp
            return this
        }

        /**
         * Build the [VillagerRecipe].
         *
         * @return The constructed recipe.
         */
        fun build(): VillagerRecipe {
            return VillagerRecipe(
                key, output, permission, input1, input2,
                input1Display, input2Display, profession, minLevel, chance, wanderingTrader, villagerXp
            )
        }
    }

    /**
     * Builders and defaults for [VillagerRecipe].
     */
    companion object {
        /**
         * The minimum villager level used when the builder is not given one.
         */
        private const val DEFAULT_MIN_LEVEL = 0

        /**
         * The appearance chance used when the builder is not given one.
         */
        private const val DEFAULT_CHANCE = 1.0

        /**
         * The wandering trader flag used when the builder is not given one.
         */
        private const val DEFAULT_WANDERING_TRADER = false

        /**
         * The villager XP reward used when the builder is not given one.
         */
        private const val DEFAULT_VILLAGER_XP = 0

        /**
         * Create a new builder for a [VillagerRecipe].
         *
         * @param key    Unique recipe identifier.
         * @param output The item given to the player, or null.
         * @param input1 The primary payment item predicate.
         * @return A new builder.
         */
        @JvmStatic
        fun builder(
            key: NamespacedKey,
            output: ItemStack?,
            input1: TestableItem
        ): Builder = Builder(key, output, input1)
    }
}
