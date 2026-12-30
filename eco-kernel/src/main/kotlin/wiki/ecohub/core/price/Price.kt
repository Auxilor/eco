package wiki.ecohub.core.price

import org.bukkit.entity.Player

/**
 * A price that a player should pay.
 *
 * There are important implementation details:
 *
 * For backwards compatibility, all methods are default, however you must override the following:
 * - `canAfford(Player, double)`
 * - `pay(Player, double)`
 * - `giveTo(Player, double)`
 * - `getValue(Player, double)`
 * - `setMultiplier(Player, double)`
 *
 * Otherwise, your implementation will throw [UnsupportedOperationException].
 *
 * You should also override `getMultiplier(Player)` if your price supports multipliers;
 * it does not throw, but returns 1 by default.
 *
 * Also, [getValue] should always return the value with player
 * multipliers applied.
 */
interface Price : PriceValue {
    /**
     * Get if a player can afford to pay the price.
     *
     * @param player The player.
     * @return If the player can afford.
     */
    fun canAfford(player: Player): Boolean = this.canAfford(player, 1.0)

    /**
     * Get if a player can afford to pay x times the price.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     * @return If the player can afford.
     */
    fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean {
        throw UnsupportedOperationException("Override canAfford(Player, double) in your Price implementation!")
    }

    /**
     * Make the player pay the price.
     *
     * Check canAfford first.
     *
     * @param player The player.
     */
    fun pay(player: Player) {
        this.pay(player, 1.0)
    }

    /**
     * Make the player pay the price x times.
     *
     * Check canAfford first.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     */
    fun pay(
        player: Player,
        multiplier: Double
    ) {
        throw UnsupportedOperationException("Override pay(Player, double) in your Price implementation!")
    }

    /**
     * Give the price to the player.
     *
     * @param player The player.
     */
    fun giveTo(player: Player) {
        this.giveTo(player, 1.0)
    }

    /**
     * Give the price to the player x times.
     *
     * @param player     The player.
     * @param multiplier The multiplier.
     */
    fun giveTo(
        player: Player,
        multiplier: Double
    ) {
        throw UnsupportedOperationException("Override giveTo(Player, double) in your Price implementation!")
    }

    /**
     * Get the identifier of this price (as type/instance checks break with delegation,
     * this is used for combining prices, etc.)
     *
     * By default, this uses the class name, but it's good practice to override this.
     *
     * It's also good practice to prefix your identifiers with some kind of namespace or
     * internal ID, in order to prevent conflicts.
     *
     * @return The identifier.
     */
    fun getIdentifier(): String = this.javaClass.name
}
