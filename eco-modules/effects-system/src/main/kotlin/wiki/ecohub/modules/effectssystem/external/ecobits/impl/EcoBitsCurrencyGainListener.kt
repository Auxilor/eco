package wiki.ecohub.modules.effectssystem.external.ecobits.impl

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin
import wiki.ecohub.ecobits.api.event.CurrencyGainEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.internal.trigger.player.TriggerGainCurrency
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Fires the gain currency trigger when a player gains an EcoBits currency.
 */
object EcoBitsCurrencyGainListener : Listener {
    /**
     * Dispatches the gain currency trigger from [CurrencyGainEvent].
     *
     * The value is the amount gained, the alt value is the new balance and the text is the currency ID. Plugins can
     * pay players through Vault on any thread, so the trigger waits for the player's own thread then.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: CurrencyGainEvent) {
        val player = event.player.player ?: return

        if (event.isAsynchronous) {
            plugin.scheduler.onEntity(player).run { dispatch(player, event) }
        } else {
            dispatch(player, event)
        }
    }

    private fun dispatch(player: Player, event: CurrencyGainEvent) {
        TriggerGainCurrency.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                value = event.amountGained.toDouble(),
                altValue = event.newBalance.toDouble(),
                text = event.currency.id
            )
        )
    }
}
