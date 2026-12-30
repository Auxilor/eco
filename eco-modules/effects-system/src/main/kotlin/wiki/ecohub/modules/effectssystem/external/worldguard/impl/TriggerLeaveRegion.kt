package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `leave_region`.
 *
 * Fires when the player leaves a WorldGuard region.
 */
object TriggerLeaveRegion : Trigger("leave_region") {
    override val description = "Fires when the player leaves a WorldGuard region."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires WorldGuard to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location when leaving the region."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatch this trigger for a player leaving a region.
     *
     * @param player The player.
     * @param event The region event.
     */
    fun dispatch(player: Player, event: RegionEvent) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.location,
                event = event
            )
        )
    }
}
