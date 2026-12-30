package wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl

import net.william278.huskclaims.event.BukkitTransferClaimEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player transfers ownership of a HuskClaims claim.
 *
 * Registered as the `transfer_claim` trigger.
 */
object TriggerTransferClaim : Trigger("transfer_claim") {
    override val description = "Fires when the player transfers ownership of a HuskClaims claim."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires HuskClaims to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.TEXT
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The name of the new claim owner."
    )

    /**
     * Handles `BukkitTransferClaimEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BukkitTransferClaimEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = event.newOwner.name
            )
        )
    }
}
