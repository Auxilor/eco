package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerToggleFlightEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `toggle_flight`, which fires when the player toggles creative flight.
 */
object TriggerToggleFlight : Trigger("toggle_flight") {
    override val description = "Fires when the player toggles creative flight."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VELOCITY to "The player's velocity at the time of the toggle."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VELOCITY
    )

    /**
     * Dispatches this trigger from [PlayerToggleFlightEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerToggleFlightEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                velocity = player.velocity
            )
        )
    }
}
