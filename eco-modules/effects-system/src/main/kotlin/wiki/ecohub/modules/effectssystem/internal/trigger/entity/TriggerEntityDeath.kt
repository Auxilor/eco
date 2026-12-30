package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDeathEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `entity_death`, which fires when any living entity dies.
 */
object TriggerEntityDeath : Trigger("entity_death") {
    override val description = "Fires when any living entity dies."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that died.",
        TriggerParameter.LOCATION to "The location where the entity died."
    )

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntityDeathEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EntityDeathEvent) {
        val entity = event.entity as? LivingEntity ?: return

        this.dispatch(
            entity.toDispatcher(),
            TriggerData(
                victim = entity,
                location = entity.location
            )
        )
    }

    /**
     * Dispatches this trigger for the death of [victim], without a death event.
     *
     * @param victim The entity that died.
     * @param allowDuplicates If the dispatch goes through even when it duplicates an earlier one.
     */
    fun force(victim: LivingEntity, allowDuplicates: Boolean = false) {
        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                victim = victim,
                location = victim.location
            ),
            allowDuplicates = allowDuplicates
        )
    }
}
