package wiki.ecohub.core.price

import org.bukkit.entity.Player
import java.util.Collections

/**
 * A group of [ConfiguredPrice]s in order to show them
 * to players in one go.
 *
 * @param player The player.
 * @param prices The prices.
 */
class CombinedDisplayPrice private constructor(
    /**
     * The player to format for.
     */
    private val player: Player,

    /**
     * Maps configured prices to multipliers.
     */
    private val prices: Map<ConfiguredPrice, Double>
) {
    /**
     * The display strings.
     */
    val displayStrings: Array<String>
        get() {
            val displayStrings = mutableListOf<String>()

            for ((price, multiplier) in prices) {
                displayStrings.add(price.getDisplay(player, multiplier))
            }

            return displayStrings.toTypedArray()
        }

    /**
     * The builder.
     *
     * @param player The player.
     */
    class Builder internal constructor(
        /**
         * The player.
         */
        private val player: Player
    ) {
        /**
         * All multiplied prices.
         */
        private val prices: MutableList<MultipliedPrice> = Collections.synchronizedList(ArrayList())

        /**
         * Add a new price with a certain multiplier.
         *
         * @param price      The price.
         * @param multiplier The multiplier.
         * @return The builder.
         */
        fun add(
            price: ConfiguredPrice,
            multiplier: Double
        ): Builder {
            prices.add(MultipliedPrice(price, multiplier))
            return this
        }

        /**
         * Add a new price.
         *
         * @param price The price.
         * @return The builder.
         */
        fun add(price: ConfiguredPrice): Builder = this.add(price, 1.0)

        /**
         * Build into a [CombinedDisplayPrice].
         *
         * Implementation notes:
         * - `for (price in prices)`: Take first configured price at each ID as the format for all prices with that ID.
         * - `val unitMultiplier = 1 / base.getValue(player)`: Find the multiplier for a value of 1, e.g. a price that's worth 20 will be 0.05.
         *
         * @return The combined price.
         */
        fun build(): CombinedDisplayPrice {
            val unitPrices = HashMap<ConfiguredPrice, Double>()

            for (price in prices) {
                val base = unitPrices.keys
                    .firstOrNull { it.getIdentifier() == price.price.getIdentifier() }
                    ?: price.price

                val unitMultiplier = 1 / base.getValue(player)

                var currentMultiplier = unitPrices.getOrDefault(base, 0.0)
                currentMultiplier += unitMultiplier * price.price.getValue(player, price.multiplier)
                unitPrices[base] = currentMultiplier
            }

            return CombinedDisplayPrice(player, unitPrices)
        }

        /**
         * A price with a multiplier.
         *
         * @property price      The price.
         * @property multiplier The multiplier.
         */
        private data class MultipliedPrice(
            val price: ConfiguredPrice,
            val multiplier: Double
        )
    }

    /**
     * Static members of [CombinedDisplayPrice].
     */
    companion object {
        /**
         * Create a new builder for a player.
         *
         * @param player The player.
         * @return The builder.
         */
        @JvmStatic
        fun builder(player: Player): Builder = Builder(player)
    }
}
