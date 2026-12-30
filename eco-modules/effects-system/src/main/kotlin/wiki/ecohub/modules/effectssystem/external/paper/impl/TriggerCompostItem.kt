package wiki.ecohub.modules.effectssystem.external.paper.impl

import io.papermc.paper.event.entity.EntityCompostItemEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `compost_item`.
 *
 * Fires when the player composts an item in a composter.
 */
object TriggerCompostItem : Trigger("compost_item") {
    override val description = "Fires when the player composts an item in a composter."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires Paper to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item that was composted.",
        TriggerParameter.ALT_VALUE to "1 if the compost level will rise, 0 if not."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Dispatches this trigger from [EntityCompostItemEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityCompostItemEvent) {
        val player = event.entity as? Player ?: return
        val item = event.item
        val value = if (event.willRaiseLevel()) 1 else 0

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                item = item,
                event = event,
                altValue = value.toDouble()
            )
        )
    }
}
