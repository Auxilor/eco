package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.events.ClaimEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player claims a chunk for their HuskTowns town.
 *
 * Registered as the `claim` trigger.
 */
object TriggerClaim : Trigger("claim") {
    override val description = "Fires when the player claims a chunk for their HuskTowns town."

    override val categories = setOf("world")

    override val additionalInfo = listOf("Requires HuskTowns to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Handles `ClaimEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: ClaimEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event
            )
        )
    }
}
