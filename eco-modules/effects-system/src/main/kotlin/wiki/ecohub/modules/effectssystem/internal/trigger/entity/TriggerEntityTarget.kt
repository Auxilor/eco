package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityTargetEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `entity_target`, which fires when an entity selects a new target.
 */
object TriggerEntityTarget : Trigger("entity_target") {
    override val description = "Fires when an entity selects a new target."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that is doing the targeting."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM
    )

    /**
     * Dispatches this trigger from [EntityTargetEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityTargetEvent) {
        val target = event.target ?: return
        val entity = event.entity as? LivingEntity ?: return

        this.dispatch(
            target.toDispatcher(),
            TriggerData(
                player = target as? Player,
                victim = entity
            )
        )
    }
}
