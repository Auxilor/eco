package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerUnleashEntityEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `unleash_entity`, which fires when the player removes a lead from a leashed entity.
 */
object TriggerUnleashEntity : Trigger("unleash_entity") {
    override val description = "Fires when the player removes a lead from a leashed entity."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was unleashed.",
        TriggerParameter.LOCATION to "The entity's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [PlayerUnleashEntityEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerUnleashEntityEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.entity.location,
                victim = event.entity as? LivingEntity,
                event = event
            )
        )
    }
}
