package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerDropItemEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `drop_item`, which fires when the player drops an item from their inventory.
 */
object TriggerDropItem : Trigger("drop_item") {
    override val description = "Fires when the player drops an item from their inventory."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that was dropped.",
        TriggerParameter.LOCATION to "The location where the item was dropped.",
        TriggerParameter.VALUE to "The number of items dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [PlayerDropItemEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerDropItemEvent) {
        val player = event.player
        val droppedItem = event.itemDrop
        val itemStack = droppedItem.itemStack

        val editableEvent = EditableDropEvent(
            initialDrops = listOf(itemStack),
            cause = DropCause.CUSTOM,
            context = DropContext(player = player),
            dropLocation = droppedItem.location,
            cancellable = event
        )

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = itemStack,
                value = itemStack.amount.toDouble(),
                event = editableEvent,
                location = droppedItem.location
            )
        )

        if (editableEvent.drops.isEmpty()) {
            droppedItem.remove()
        }
    }
}
