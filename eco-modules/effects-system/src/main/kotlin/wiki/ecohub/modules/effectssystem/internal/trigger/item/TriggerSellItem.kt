package wiki.ecohub.modules.effectssystem.internal.trigger.item

import wiki.ecohub.rules.RequiresModule
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `sell_item`, which fires when the player sells an item to a shop.
 *
 * Only loaded when the `shops` module is present.
 */
@RequiresModule("shops")
object TriggerSellItem : Trigger("sell_item") {
    override val description = "Fires when the player sells an item to a shop."

    override val categories = setOf("economy")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that was sold.",
        TriggerParameter.VALUE to "The total sell value of the items."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [ShopSellEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: ShopSellEvent) {
        val player = event.player
        val item = event.item

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = item,
                value = event.value.getValue(player, event.multiplier)
            )
        )
    }
}
