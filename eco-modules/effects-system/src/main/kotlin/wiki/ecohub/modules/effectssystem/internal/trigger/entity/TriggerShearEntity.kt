package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerShearEntityEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `shear_entity`, which fires when the player shears a living entity.
 */
@Deprecated("Use 'shear' instead")
object TriggerShearEntity : Trigger("shear_entity") {
    override val description = "Fires when the player shears a living entity."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf(
        "Deprecated — use 'shear' instead, which also handles shearing blocks."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was sheared.",
        TriggerParameter.ITEM to "The shears item used.",
        TriggerParameter.LOCATION to "The location of the sheared entity.",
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
     * - `val originalDrops = if (Platform.current.isPaper) event.drops.filterNo...`: Spigot exposes no shear drops, so the trigger fires there with none to edit.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerShearEntityEvent) {
        val entity = event.entity as? LivingEntity ?: return


        val originalDrops = if (Platform.current.isPaper) event.drops.filterNotEmpty() else emptyList()

        if (Platform.current.isPaper && originalDrops.isEmpty()) {
            return
        }

        val editableEvent = EditableDropEvent(
            initialDrops = originalDrops,
            cause = DropCause.SHEAR,
            context = DropContext(
                player = event.player,
                entity = entity,
                tool = event.item
            ),
            dropLocation = entity.location,
            cancellable = event
        ).apply { duplicationSafe = true }

        this.dispatch(
            event.player.toDispatcher(),
            TriggerData(
                player = event.player,
                victim = entity,
                item = event.item,
                location = entity.location,
                event = editableEvent,
                value = originalDrops.sumOf { it.amount }.toDouble()
            )
        )

        val totalXP = editableEvent.items.sumOf { it.xp }
        val extraDrops = if (Platform.current.isPaper) emptyList() else editableEvent.drops

        if (Platform.current.isPaper) {
            event.drops = editableEvent.drops
        }

        if (totalXP > 0 || extraDrops.isNotEmpty()) {
            DropQueue(event.player)
                .setLocation(entity.location)
                .addItems(extraDrops)
                .addXP(totalXP)
                .push()
        }
    }
}
