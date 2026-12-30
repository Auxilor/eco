package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.InventoryClickEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `move_item`, which fires when a player clicks an item in an inventory.
 */
object TriggerMoveItem : Trigger("move_item") {
    override val description = "Fires when a player clicks an item in an inventory."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that was clicked.",
        TriggerParameter.VALUE to "The stack size of the clicked item."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [InventoryClickEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val item = event.currentItem ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = item,
                event = event,
                value = item.amount.toDouble()
            )
        )
    }
}
