package wiki.ecohub.modules.economy.vault

import net.milkbowl.vault.economy.Economy
import net.milkbowl.vault.economy.EconomyResponse
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.math.BigDecimal

/**
 * A plugin's currency as a Vault [Economy].
 *
 * Subclasses give the balance, take and give operations; the name, world and bank overloads Vault
 * still requires are done here. Banks are not supported, and say so rather than silently doing
 * nothing. A player has an account once they have joined. A zero withdrawal or deposit succeeds
 * without touching the balance.
 *
 * @param economyName The name Vault reports, also used in the bank refusal.
 * @param createsAccounts What `createPlayerAccount` returns.
 */
@Suppress("DEPRECATION")
abstract class VaultEconomyAdapter(
    private val economyName: String,
    private val createsAccounts: Boolean = false
) : Economy {
    /** The currency's display name, singular and plural. */
    abstract val currencyName: String

    /**
     * Format [amount] for display.
     *
     * @param amount The amount.
     * @return The formatted amount.
     */
    abstract fun formatAmount(amount: BigDecimal): String

    /**
     * The balance of [player].
     *
     * @param player The player.
     * @return The balance.
     */
    abstract fun balance(player: OfflinePlayer): BigDecimal

    /**
     * Take [amount] from [player].
     *
     * @param player The player.
     * @param amount The amount, more than zero.
     * @return If it was taken.
     */
    abstract fun take(player: OfflinePlayer, amount: BigDecimal): Boolean

    /**
     * Give [amount] to [player].
     *
     * @param player The player.
     * @param amount The amount, more than zero.
     * @return If it was given.
     */
    abstract fun give(player: OfflinePlayer, amount: BigDecimal): Boolean

    override fun isEnabled() = true

    override fun getName() = economyName

    override fun hasBankSupport() = false

    /** -1 leaves rounding to the caller. */
    override fun fractionalDigits() = -1

    override fun format(amount: Double): String = formatAmount(amount.toBigDecimal())

    override fun currencyNamePlural(): String = currencyName

    override fun currencyNameSingular(): String = currencyName

    override fun hasAccount(player: OfflinePlayer): Boolean = player.hasPlayedBefore() || player.isOnline

    @Deprecated("Deprecated in Java")
    override fun hasAccount(playerName: String): Boolean = hasAccount(Bukkit.getOfflinePlayer(playerName))

    @Deprecated("Deprecated in Java")
    override fun hasAccount(playerName: String, worldName: String): Boolean = hasAccount(playerName)

    override fun hasAccount(player: OfflinePlayer, worldName: String): Boolean = hasAccount(player)

    override fun getBalance(player: OfflinePlayer): Double = balance(player).toDouble()

    @Deprecated("Deprecated in Java")
    override fun getBalance(playerName: String): Double = getBalance(Bukkit.getOfflinePlayer(playerName))

    @Deprecated("Deprecated in Java")
    override fun getBalance(playerName: String, world: String): Double = getBalance(playerName)

    override fun getBalance(player: OfflinePlayer, world: String): Double = getBalance(player)

    override fun has(player: OfflinePlayer, amount: Double): Boolean = balance(player) >= amount.toBigDecimal()

    @Deprecated("Deprecated in Java")
    override fun has(playerName: String, amount: Double): Boolean = has(Bukkit.getOfflinePlayer(playerName), amount)

    @Deprecated("Deprecated in Java")
    override fun has(playerName: String, worldName: String, amount: Double): Boolean = has(playerName, amount)

    override fun has(player: OfflinePlayer, worldName: String, amount: Double): Boolean = has(player, amount)

    override fun withdrawPlayer(player: OfflinePlayer?, amount: Double): EconomyResponse =
        transact(player, amount, "withdraw", ::take)

    @Deprecated("Deprecated in Java")
    override fun withdrawPlayer(playerName: String, amount: Double): EconomyResponse =
        withdrawPlayer(Bukkit.getOfflinePlayer(playerName), amount)

    @Deprecated("Deprecated in Java")
    override fun withdrawPlayer(playerName: String, worldName: String, amount: Double): EconomyResponse =
        withdrawPlayer(playerName, amount)

    override fun withdrawPlayer(player: OfflinePlayer, worldName: String, amount: Double): EconomyResponse =
        withdrawPlayer(player, amount)

    override fun depositPlayer(player: OfflinePlayer?, amount: Double): EconomyResponse =
        transact(player, amount, "deposit", ::give)

    @Deprecated("Deprecated in Java")
    override fun depositPlayer(playerName: String, amount: Double): EconomyResponse =
        depositPlayer(Bukkit.getOfflinePlayer(playerName), amount)

    @Deprecated("Deprecated in Java")
    override fun depositPlayer(playerName: String, worldName: String, amount: Double): EconomyResponse =
        depositPlayer(playerName, amount)

    override fun depositPlayer(player: OfflinePlayer, worldName: String, amount: Double): EconomyResponse =
        depositPlayer(player, amount)

    override fun createPlayerAccount(player: OfflinePlayer) = createsAccounts

    @Deprecated("Deprecated in Java")
    override fun createPlayerAccount(playerName: String) = createsAccounts

    @Deprecated("Deprecated in Java")
    override fun createPlayerAccount(playerName: String, worldName: String) = createsAccounts

    override fun createPlayerAccount(player: OfflinePlayer, worldName: String) = createsAccounts

    @Deprecated("Deprecated in Java")
    override fun createBank(name: String, player: String): EconomyResponse = noBanks()

    override fun createBank(name: String, player: OfflinePlayer): EconomyResponse = noBanks()

    override fun deleteBank(name: String): EconomyResponse = noBanks()

    override fun bankBalance(name: String): EconomyResponse = noBanks()

    override fun bankHas(name: String, amount: Double): EconomyResponse = noBanks()

    override fun bankWithdraw(name: String, amount: Double): EconomyResponse = noBanks()

    override fun bankDeposit(name: String, amount: Double): EconomyResponse = noBanks()

    @Deprecated("Deprecated in Java")
    override fun isBankOwner(name: String, playerName: String): EconomyResponse = noBanks()

    override fun isBankOwner(name: String, player: OfflinePlayer): EconomyResponse = noBanks()

    @Deprecated("Deprecated in Java")
    override fun isBankMember(name: String, playerName: String): EconomyResponse = noBanks()

    override fun isBankMember(name: String, player: OfflinePlayer): EconomyResponse = noBanks()

    override fun getBanks(): MutableList<String> = mutableListOf()

    private fun transact(
        player: OfflinePlayer?,
        amount: Double,
        verb: String,
        operation: (OfflinePlayer, BigDecimal) -> Boolean
    ): EconomyResponse {
        val value = amount.toBigDecimal()

        return when {
            player == null -> failure("Player cannot be null.")
            amount < 0 -> failure("Cannot $verb a negative amount.")
            value.signum() == 0 -> success(0.0, player)
            !operation(player, value) -> failure("Cannot $verb that much.")
            else -> success(amount, player)
        }
    }

    private fun success(amount: Double, player: OfflinePlayer) =
        EconomyResponse(amount, getBalance(player), EconomyResponse.ResponseType.SUCCESS, null)

    private fun failure(reason: String) = EconomyResponse(0.0, 0.0, EconomyResponse.ResponseType.FAILURE, reason)

    private fun noBanks() = EconomyResponse(
        0.0,
        0.0,
        EconomyResponse.ResponseType.NOT_IMPLEMENTED,
        "$economyName does not support bank accounts."
    )
}
