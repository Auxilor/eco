package wiki.ecohub.modules.effectssystem.external.axplugins.axtrade.impl

import com.artillexstudios.axtrade.api.events.AxTradeCompleteEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `player_trade`.
 *
 * Fires when an AxTrade trade between two players is completed.
 */
object TriggerPlayerTrade : Trigger("player_trade") {
    override val description = "Fires when an AxTrade trade between two players is completed."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("Requires AxTrade to be installed.", "Fires once for each player involved in the trade.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The other player involved in the trade.",
        TriggerParameter.ITEM to "The first item type exchanged in the trade.",
        TriggerParameter.VALUE to "The total count of all items exchanged.",
        TriggerParameter.ALT_VALUE to "The total currency value exchanged in the trade."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Implementation notes:
     * - `this.dispatch`: Kept victim logic so that effects can be run based on victim_conditions.
     *   Could allow for more complex effect systems where affects are run if player has perm, and victim has perm.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: AxTradeCompleteEvent) {
        val player1 = event.trade.player1.player
        val player2 = event.trade.player2.player

        val tradedItems = (event.trade.player1.tradeGui.getItems(false) + event.trade.player2.tradeGui.getItems(false))
            .filterNotNull()
            .groupBy { it.type }
            .mapValues { (_, stacks) ->
                stacks.reduce { acc, item ->
                    acc.clone().apply { amount += item.amount }
                }
            }

        val mergedItem = tradedItems.values.firstOrNull()
        val totalAmount = tradedItems.values.sumOf { it.amount }

        val totalCurrency = sumCurrencies(event)

        this.dispatch(
            player1.toDispatcher(),
            TriggerData(
                player = player1,
                victim = player2,
                item = mergedItem,
                value = totalAmount.toDouble(),
                altValue = totalCurrency
            )
        )

        this.dispatch(
            player2.toDispatcher(),
            TriggerData(
                player = player2,
                victim = player1,
                item = mergedItem,
                value = totalAmount.toDouble(),
                altValue = totalCurrency
            )
        )
    }

    private fun sumCurrencies(event: AxTradeCompleteEvent): Double {
        val trade = event.trade
        val player1Total = trade.player1.currencies.values.sum()
        val player2Total = trade.player2.currencies.values.sum()
        return player1Total + player2Total
    }
}
