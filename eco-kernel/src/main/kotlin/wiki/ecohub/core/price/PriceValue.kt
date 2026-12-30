package wiki.ecohub.core.price

import org.bukkit.entity.Player

/**
 * The value of a price, and the multipliers applied to it.
 */
interface PriceValue {
    /**
     * Get the numerical value that backs this price.
     *
     * @param player The player.
     * @return The value.
     */
    fun getValue(player: Player): Double = getValue(player, 1.0)

    /**
     * Get the numeral value that backs this price multiplied x times.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     * @return The value.
     */
    fun getValue(
        player: Player,
        multiplier: Double
    ): Double {
        throw UnsupportedOperationException("Override getValue(Player, double) in your Price implementation!")
    }

    /**
     * Get the value multiplier for the player.
     *
     * @param player The player.
     * @return The multiplier.
     */
    fun getMultiplier(player: Player): Double = 1.0

    /**
     * Set the value multiplier for the player.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     */
    fun setMultiplier(
        player: Player,
        multiplier: Double
    ) {
        throw UnsupportedOperationException("Override setMultiplier(Player, double) in your Price implementation!")
    }

    /**
     * If the price is backed by a value, get it here.
     *
     * @return The value.
     */
    @Deprecated("Use getValue(Player) instead.")
    fun getValue(): Double = 0.0

    /**
     * If the price is backed by a value, set it here.
     *
     * @param value The value.
     */
    @Deprecated("Values shouldn't be fixed. This method should never work.")
    fun setValue(value: Double) {
    }
}
