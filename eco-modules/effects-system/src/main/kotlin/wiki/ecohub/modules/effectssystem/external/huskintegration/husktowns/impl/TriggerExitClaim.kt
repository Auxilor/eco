package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.events.PlayerLeaveTownEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player exits a HuskTowns town claim.
 *
 * Registered as the `exit_claim` trigger.
 */
object TriggerExitClaim : Trigger("exit_claim") {
    override val description = "Fires when the player exits a HuskTowns town claim."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires HuskTowns to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The name of the town whose claim was exited."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PlayerLeaveTownEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerLeaveTownEvent) {
        val player = event.player
        val town = event.leftTownClaim.town.name ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = town
            )
        )
    }
}
