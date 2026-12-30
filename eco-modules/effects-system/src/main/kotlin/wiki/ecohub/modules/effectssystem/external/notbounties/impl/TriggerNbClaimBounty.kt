package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.bounty_events.BountyClaimEvent
import org.bukkit.Bukkit
import wiki.ecohub.modules.effectssystem.external.notbounties.listenForBountyClaim
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `nb_claim_bounty`.
 *
 * Fires when the player claims a NotBounties bounty by killing its target.
 */
object TriggerNbClaimBounty : Trigger("nb_claim_bounty") {
    override val description = "Fires when the player claims a NotBounties bounty by killing its target."

    override val categories = setOf("combat")

    override val additionalInfo = listOf("Requires the NotBounties plugin.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The player whose bounty was claimed.",
        TriggerParameter.VALUE to "The amount of the bounty the player claimed.",
        TriggerParameter.TEXT to "The name of the player whose bounty was claimed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    override fun postRegister() {
        listenForBountyClaim { handle(it) }
    }

    private fun handle(event: BountyClaimEvent) {
        val killer = event.killer ?: return
        val bounty = event.bounty

        this.dispatch(
            killer.toDispatcher(),
            TriggerData(
                player = killer,
                victim = Bukkit.getServer().getPlayer(bounty.uuid),
                event = event,
                value = bounty.getTotalDisplayBounty(killer),
                text = bounty.name
            )
        )
    }
}
