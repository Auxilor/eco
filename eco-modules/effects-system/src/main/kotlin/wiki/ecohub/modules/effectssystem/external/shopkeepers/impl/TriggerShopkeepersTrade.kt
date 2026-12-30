package wiki.ecohub.modules.effectssystem.external.shopkeepers.impl

import com.nisovin.shopkeepers.api.events.ShopkeeperTradeCompletedEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `shopkeepers_trade`.
 *
 * Fires when the player completes a trade with a Shopkeepers shopkeeper.
 */
object TriggerShopkeepersTrade : Trigger("shopkeepers_trade") {
    override val description = "Fires when the player completes a trade with a Shopkeepers shopkeeper."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("Requires Shopkeepers to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The shopkeeper's location.",
        TriggerParameter.ITEM to "The result item from the trade.",
        TriggerParameter.VALUE to "The stack size of the result item."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [ShopkeeperTradeCompletedEvent].
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: ShopkeeperTradeCompletedEvent) {
        val trade = event.completedTrade
        val player = trade.player
        val resultItem = trade.tradingRecipe.resultItem
        val location = event.shopkeeper.location ?: player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location,
                item = resultItem.copy(),
                value = resultItem.amount.toDouble()
            )
        )
    }
}
