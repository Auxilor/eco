package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.block.BellRingEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `ring_bell`, which fires when the player rings a bell.
 */
object TriggerRingBell : Trigger("ring_bell") {
    override val description = "Fires when the player rings a bell."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [BellRingEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BellRingEvent) {
        val player = event.entity as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event
            )
        )
    }
}
