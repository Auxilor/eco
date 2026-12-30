package wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl

import net.william278.huskclaims.event.BukkitDeleteClaimEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player deletes a HuskClaims claim.
 *
 * Registered as the `delete_claim` trigger.
 */
object TriggerDeleteClaim : Trigger("delete_claim") {
    override val description = "Fires when the player deletes a HuskClaims claim."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires HuskClaims to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Handles `BukkitDeleteClaimEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BukkitDeleteClaimEvent) {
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
