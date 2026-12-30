package wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl

import net.william278.huskclaims.event.BukkitExitClaimEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player exits a HuskClaims claim.
 *
 * Registered as the `leave_claim` trigger.
 */
object TriggerLeaveClaim : Trigger("leave_claim") {
    override val description = "Fires when the player exits a HuskClaims claim."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires HuskClaims to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Handles `BukkitExitClaimEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BukkitExitClaimEvent) {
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
