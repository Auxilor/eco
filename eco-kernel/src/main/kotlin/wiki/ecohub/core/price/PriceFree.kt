package wiki.ecohub.core.price

import org.bukkit.entity.Player

/**
 * Free (default) price.
 */
class PriceFree : Price {
    override fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean = true

    override fun pay(
        player: Player,
        multiplier: Double
    ) = Unit

    override fun giveTo(
        player: Player,
        multiplier: Double
    ) = Unit

    override fun getMultiplier(player: Player): Double = 1.0

    override fun setMultiplier(
        player: Player,
        multiplier: Double
    ) = Unit

    override fun getValue(
        player: Player,
        multiplier: Double
    ): Double = 0.0

    override fun getIdentifier(): String = "eco:free"
}
