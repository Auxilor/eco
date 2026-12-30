package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.bounty_events.BountySetEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `nb_set_bounty`.
 *
 * Fires when the player sets a NotBounties bounty on another player.
 */
object TriggerNbSetBounty : Trigger("nb_set_bounty") {
    override val description = "Fires when the player sets a NotBounties bounty on another player."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the NotBounties plugin.",
        "Does not fire for bounties set by the console."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The player the bounty was set on, if they are online.",
        TriggerParameter.VALUE to "The amount of the bounty that was set.",
        TriggerParameter.TEXT to "The name of the player the bounty was set on."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [BountySetEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: BountySetEvent) {
        val bounty = event.bounty
        val setter = Bukkit.getServer().getPlayer(bounty.lastSetter?.uuid ?: return) ?: return

        this.dispatch(
            setter.toDispatcher(),
            TriggerData(
                player = setter,
                victim = Bukkit.getServer().getPlayer(bounty.uuid),
                event = event,
                value = bounty.totalDisplayBounty,
                text = bounty.name
            )
        )
    }
}
