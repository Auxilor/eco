package wiki.ecohub.modules.effectssystem.external.vault.impl

import net.milkbowl.vault.economy.Economy
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.provider.RepeatableProviderTask
import wiki.ecohub.modules.effectssystem.internal.trigger.player.TriggerGainCurrency
import wiki.ecohub.rules.trigger.TriggerData
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Polls Vault balances and fires the gain currency trigger when a player's balance goes up.
 */
object VaultBalancePoller : Listener {
    private val lastSeenBalances = ConcurrentHashMap<UUID, BigDecimal>()

    /**
     * The poll task, read from config each time tasks are created. None when polling is off.
     */
    fun getTasks(): List<RepeatableProviderTask> {
        val intervalTicks = plugin.configYml.getInt("triggers.gain-currency.vault-poll-interval").toLong()

        if (intervalTicks <= 0) {
            return emptyList()
        }

        return listOf(RepeatableProviderTask(intervalTicks, intervalTicks) { poll() })
    }

    /**
     * Forget every balance seen, so a later load does not compare against stale ones.
     */
    fun reset() {
        lastSeenBalances.clear()
    }

    // Implementation notes:
    // - `if (economy.javaClass.name.startsWith("wiki.ecohub.ecobits."))`: EcoBits fires its own CurrencyGainEvent when it's the registered Vault provider,
    //   so polling it here too would double-fire the gain_currency trigger.
    private fun poll() {
        val registration = Bukkit.getServicesManager().getRegistration(Economy::class.java) ?: return
        val economy = registration.provider

        if (economy.javaClass.name.startsWith("wiki.ecohub.ecobits.")) {
            return
        }

        for (player in Bukkit.getServer().onlinePlayers) {
            val newBalance = economy.getBalance(player).toBigDecimal()
            val previousBalance = lastSeenBalances[player.uniqueId]

            lastSeenBalances[player.uniqueId] = newBalance

            if (previousBalance != null && newBalance > previousBalance) {
                player.runOwned {
                    TriggerGainCurrency.dispatch(
                        player.toDispatcher(),
                        TriggerData(
                            player = player,
                            value = (newBalance - previousBalance).toDouble(),
                            altValue = newBalance.toDouble(),
                            text = "vault"
                        )
                    )
                }
            }
        }
    }

    /**
     * Forgets the player's last seen balance.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        lastSeenBalances.remove(event.player.uniqueId)
    }
}
