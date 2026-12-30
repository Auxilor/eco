package wiki.ecohub.game.drop

import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.EventHandler
import wiki.ecohub.core.event.EntityDeathByEntityEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.entity.tryAsLivingEntity
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * The `entity_item_drop` trigger: fires when an entity a player killed drops items, letting drop effects edit them.
 */
object TriggerEntityItemDrop : Trigger("entity_item_drop") {
    override val description = "Fires when the player kills an entity and the entity drops items."

    override val categories = setOf("entity", "combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was killed and dropped items.",
        TriggerParameter.ITEM to "The first item from the drop pool.",
        TriggerParameter.LOCATION to "The location of the killed entity.",
        TriggerParameter.VALUE to "The number of items dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Implementation notes:
     * - `if (contributed.xp > 0)`: Contributed xp joins the death event's own xp, so that later handlers
     *   (telekinesis at HIGH, which reads the live value) pick it up too.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDeathByEntityEvent) {
        if (Platform.current.isPaper && event.deathEvent.isCancelled) {
            return
        }

        val entity = event.victim
        val killer = event.killer.tryAsLivingEntity() ?: return

        val context = DropContext(
            player = killer as? Player,
            entity = entity
        )

        val contributed = LibreforgeDrops.contributions(DropCause.ENTITY, context, entity.location)
        val originalDrops = event.drops.filterNotEmpty() + contributed.items

        val editableEvent = EditableDropEvent(
            initialDrops = originalDrops,
            cause = DropCause.ENTITY,
            context = context,
            dropLocation = entity.location,
            cancellable = event.deathEvent as? Cancellable
        )

        this.dispatch(
            killer.toDispatcher(),
            TriggerData(
                player = killer as? Player,
                victim = entity,
                location = entity.location,
                event = editableEvent,
                value = originalDrops.sumOf { it.amount }.toDouble()
            )
        )

        event.drops.clear()
        event.drops.addAll(editableEvent.drops)

        if (contributed.xp > 0) {
            event.deathEvent.droppedExp += contributed.xp
        }

        if (killer is Player) {
            val totalXP = editableEvent.items.sumOf { it.xp }
            if (totalXP > 0) {
                DropQueue(killer)
                    .setLocation(entity.location)
                    .addXP(totalXP)
                    .push()
            }
        }
    }
}
