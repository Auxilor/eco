package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntitySpawnEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `entity_spawn`, which fires when any entity spawns in the world.
 */
object TriggerEntitySpawn : Trigger("entity_spawn") {
    override val description = "Fires when any entity spawns in the world."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that spawned.",
        TriggerParameter.LOCATION to "The location where the entity spawned."
    )

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntitySpawnEvent].
     *
     * The holders are asked for here, as a spawning entity is not tracked yet.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EntitySpawnEvent) {
        val entity = event.entity
        val dispatcher = entity.toDispatcher()

        this.dispatch(
            dispatcher,
            TriggerData(
                victim = entity as? LivingEntity,
                location = entity.location,
            ),
            forceHolders = dispatcher.holders
        )
    }
}
