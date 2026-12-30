package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.bounty_events.BountyRemoveEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `nb_buy_bounty`.
 *
 * Fires when the player buys off their own NotBounties bounty.
 */
object TriggerNbBuyBounty : Trigger("nb_buy_bounty") {
    override val description = "Fires when the player buys off their own NotBounties bounty."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires the NotBounties plugin.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The amount of the bounty that was bought off."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [BountyRemoveEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: BountyRemoveEvent) {
        if (!event.isBought) {
            return
        }

        val player = event.remover as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                value = event.bounty.totalDisplayBounty
            )
        )
    }
}
