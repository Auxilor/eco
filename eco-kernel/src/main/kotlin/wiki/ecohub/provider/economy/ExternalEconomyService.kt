package wiki.ecohub.provider.economy

import org.bukkit.OfflinePlayer
import wiki.ecohub.provider.ExternalProviderService
import java.math.BigDecimal

/**
 * Queries [EconomyProvider]s. Only the first provider found is used.
 */
object ExternalEconomyService : ExternalProviderService<EconomyProvider>() {
    /**
     * Get if any economy provider is registered.
     *
     * @return If there is a provider.
     */
    fun hasProvider(): Boolean = providers.isNotEmpty()

    /**
     * Get if a player has at least an amount of money.
     *
     * @param player The player.
     * @param amount The amount.
     * @return If they have it. False if there is no provider.
     */
    fun hasAmount(player: OfflinePlayer, amount: BigDecimal): Boolean = providers.firstSafely({ it.hasAmount(player, amount) }, false)

    /**
     * Give a player money.
     *
     * @param player The player.
     * @param amount The amount.
     * @return If it succeeded. False if there is no provider.
     */
    fun giveMoney(player: OfflinePlayer, amount: BigDecimal): Boolean = providers.firstSafely({ it.giveMoney(player, amount) }, false)

    /**
     * Take money from a player.
     *
     * @param player The player.
     * @param amount The amount.
     * @return If it succeeded. False if there is no provider.
     */
    fun removeMoney(player: OfflinePlayer, amount: BigDecimal): Boolean = providers.firstSafely({ it.removeMoney(player, amount) }, false)

    /**
     * Get a player's balance.
     *
     * @param player The player.
     * @return The balance. Zero if there is no provider.
     */
    fun getBalance(player: OfflinePlayer): BigDecimal = providers.firstSafely({ it.getExactBalance(player) }, BigDecimal.ZERO)
}
