package wiki.ecohub.provider.economy

import org.bukkit.OfflinePlayer
import wiki.ecohub.provider.ServicedProvider
import java.math.BigDecimal

/**
 * Wrapper interface for economy providers.
 *
 * Implemented for economy providers such as Vault, so that eco can read and modify player
 * balances without depending on them directly.
 *
 * If you're adding your economy to be supported in eco,
 * it's recommended to override the [BigDecimal] methods
 * as opposed to the `double` methods.
 *
 * **You must override at least one of all methods**,
 * i.e. one `hasAmount`, one `giveMoney`, etc.,
 * otherwise your integration will cause [StackOverflowError].
 *
 * All methods are marked as default to preserve compatibility with
 * providers made before 6.43.0.
 */
interface EconomyProvider : ServicedProvider<EconomyProvider> {
    /**
     * Get if a player has a certain amount.
     *
     * @param player The player.
     * @param amount The amount.
     * @return If the player has the amount.
     */
    @Deprecated("Use BigDecimal methods instead.")
    fun hasAmount(
        player: OfflinePlayer,
        amount: Double
    ): Boolean = hasAmount(player, BigDecimal.valueOf(amount))

    /**
     * Get if a player has a certain amount.
     *
     * @param player The player.
     * @param amount The amount.
     * @return If the player has the amount.
     */
    @Suppress("DEPRECATION")
    fun hasAmount(
        player: OfflinePlayer,
        amount: BigDecimal
    ): Boolean = hasAmount(player, amount.toDouble())

    /**
     * Give money to a player.
     *
     * @param player The player.
     * @param amount The amount to give.
     * @return If the transaction was a success.
     */
    @Deprecated("Use BigDecimal methods instead.")
    fun giveMoney(
        player: OfflinePlayer,
        amount: Double
    ): Boolean = giveMoney(player, BigDecimal.valueOf(amount))

    /**
     * Give money to a player.
     *
     * @param player The player.
     * @param amount The amount to give.
     * @return If the transaction was a success.
     */
    @Suppress("DEPRECATION")
    fun giveMoney(
        player: OfflinePlayer,
        amount: BigDecimal
    ): Boolean = giveMoney(player, amount.toDouble())

    /**
     * Remove money from a player.
     *
     * @param player The player.
     * @param amount The amount to remove.
     * @return If the transaction was a success.
     */
    @Deprecated("Use BigDecimal methods instead.")
    fun removeMoney(
        player: OfflinePlayer,
        amount: Double
    ): Boolean = removeMoney(player, BigDecimal.valueOf(amount))

    /**
     * Remove money from a player.
     *
     * @param player The player.
     * @param amount The amount to remove.
     * @return If the transaction was a success.
     */
    @Suppress("DEPRECATION")
    fun removeMoney(
        player: OfflinePlayer,
        amount: BigDecimal
    ): Boolean = removeMoney(player, amount.toDouble())

    /**
     * Get the balance of a player.
     *
     * @param player The player.
     * @return The balance.
     */
    @Deprecated("Use BigDecimal methods instead.")
    fun getBalance(player: OfflinePlayer): Double = getExactBalance(player).toDouble()

    /**
     * Get the balance of a player.
     *
     * @param player The player.
     * @return The balance.
     */
    @Suppress("DEPRECATION")
    fun getExactBalance(player: OfflinePlayer): BigDecimal = BigDecimal.valueOf(getBalance(player))

    override val service get() = ExternalEconomyService
}
