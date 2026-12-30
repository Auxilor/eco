package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerBedLeaveEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `leave_bed`, which fires when the player leaves a bed.
 */
object TriggerLeaveBed : Trigger("leave_bed") {
    override val description = "Fires when the player leaves a bed."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [PlayerBedLeaveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerBedLeaveEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location
            )
        )
    }
}
