package wiki.ecohub.modules.economy.vault

import net.milkbowl.vault.economy.Economy
import org.bukkit.OfflinePlayer
import wiki.ecohub.provider.economy.EconomyProvider
import java.math.BigDecimal

/**
 * Economy provider backed by a Vault economy.
 *
 * @param vault The Vault economy to delegate to.
 */
class EconomyVault(
    private val vault: Economy
) : EconomyProvider {
    override fun hasAmount(player: OfflinePlayer, amount: BigDecimal): Boolean = vault.has(player, amount.toDouble())

    override fun giveMoney(player: OfflinePlayer, amount: BigDecimal): Boolean = vault.depositPlayer(player, amount.toDouble()).transactionSuccess()

    override fun removeMoney(player: OfflinePlayer, amount: BigDecimal): Boolean = vault.withdrawPlayer(player, amount.toDouble()).transactionSuccess()

    override fun getExactBalance(player: OfflinePlayer): BigDecimal = vault.getBalance(player).toBigDecimal()
}
