package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.bounty_events.BountyClaimEvent
import org.bukkit.Bukkit
import wiki.ecohub.modules.effectssystem.external.notbounties.listenForBountyClaim
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `nb_bounty_claimed`.
 *
 * Fires when another player claims the player's NotBounties bounty.
 */
object TriggerNbBountyClaimed : Trigger("nb_bounty_claimed") {
    override val description = "Fires when another player claims the player's NotBounties bounty."

    override val categories = setOf("combat")

    override val additionalInfo = listOf("Requires the NotBounties plugin.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The player who claimed the bounty.",
        TriggerParameter.VALUE to "The amount of the bounty that was claimed.",
        TriggerParameter.TEXT to "The name of the player who claimed the bounty."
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
        val player = Bukkit.getServer().getPlayer(bounty.uuid) ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = killer,
                event = event,
                value = bounty.getTotalDisplayBounty(killer),
                text = killer.name
            )
        )
    }
}
