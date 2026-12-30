package wiki.ecohub.core.price

import org.bukkit.entity.Player

/**
 * Several prices charged together.
 *
 * The value is the value of the first price, so ratios between values stay correct.
 *
 * @param prices The prices, at least one.
 */
class PriceCombined(prices: List<Price>) : Price {
    init {
        require(prices.isNotEmpty()) { "A combined price needs at least one price" }
    }

    /**
     * The prices.
     */
    val prices: List<Price> = prices.toList()

    override fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean = prices.all { it.canAfford(player, multiplier) }

    override fun pay(
        player: Player,
        multiplier: Double
    ) {
        prices.forEach { it.pay(player, multiplier) }
    }

    override fun giveTo(
        player: Player,
        multiplier: Double
    ) {
        prices.forEach { it.giveTo(player, multiplier) }
    }

    override fun getValue(
        player: Player,
        multiplier: Double
    ): Double = prices.first().getValue(player, multiplier)

    override fun getMultiplier(player: Player): Double = prices.first().getMultiplier(player)

    override fun setMultiplier(
        player: Player,
        multiplier: Double
    ) {
        prices.forEach { it.setMultiplier(player, multiplier) }
    }

    override fun getIdentifier(): String = "eco:combined:" + prices.joinToString(",") { it.getIdentifier() }
}
