package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.core.event.EntityDeathByEntityEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.entity.tryAsLivingEntity
import wiki.ecohub.rules.trigger.EditableXpDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.rules.trigger.XpDropCause
import wiki.ecohub.rules.trigger.XpDropContext

/**
 * Trigger `entity_xp_drop`, which fires when an entity killed by the player drops experience.
 */
object TriggerEntityXpDrop : Trigger("entity_xp_drop") {
    override val description = "Fires when an entity killed by the player drops experience."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that died.",
        TriggerParameter.LOCATION to "The location of the entity.",
        TriggerParameter.VALUE to "The amount of XP dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    @EventHandler(
        ignoreCancelled = true,
        priority = EventPriority.LOW
    )
    /**
     * Dispatches this trigger from [EntityDeathByEntityEvent].
     *
     * @param event The event.
     */
    fun handle(event: EntityDeathByEntityEvent) {
        if (Platform.current.isPaper && event.deathEvent.isCancelled) {
            return
        }

        val entity = event.victim
        val killer = event.killer.tryAsLivingEntity() ?: return

        if (event.deathEvent.droppedExp <= 0) {
            return
        }

        val editableEvent = EditableXpDropEvent(
            initialXp = event.deathEvent.droppedExp,
            cause = XpDropCause.ENTITY,
            context = XpDropContext(
                player = killer as? Player,
                entity = entity
            ),
            dropLocation = entity.location
        )

        this.dispatch(
            killer.toDispatcher(),
            TriggerData(
                player = killer as? Player,
                victim = entity,
                location = entity.location,
                event = editableEvent,
                value = event.deathEvent.droppedExp.toDouble()
            )
        )

        event.deathEvent.droppedExp = editableEvent.finalXp
    }
}
