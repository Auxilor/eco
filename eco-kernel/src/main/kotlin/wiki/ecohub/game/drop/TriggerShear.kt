package wiki.ecohub.game.drop

import io.papermc.paper.event.block.PlayerShearBlockEvent
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerShearEntityEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * The `shear` trigger: fires when a player shears an entity or a block.
 */
object TriggerShear : Trigger("shear") {
    override val description = "Fires when the player shears an entity or a block."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was sheared, if shearing an entity.",
        TriggerParameter.BLOCK to "The block that was sheared, if shearing a block.",
        TriggerParameter.ITEM to "The shears item used.",
        TriggerParameter.LOCATION to "The location of the entity or block that was sheared.",
        TriggerParameter.VALUE to "The number of items dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.BLOCK,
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

    override fun postRegister() {
        if (Platform.current.isPaper) {
            plugin.eventManager.registerListener(PaperExclusiveListeners)
        }
    }

    private object PaperExclusiveListeners : Listener {
        @EventHandler(ignoreCancelled = true)
        fun handle(event: PlayerShearBlockEvent) {
            val block = event.block
            val originalDrops = event.drops.filterNotEmpty()

            if (originalDrops.isEmpty()) {
                return
            }

            val editableEvent = EditableDropEvent(
                initialDrops = originalDrops,
                cause = DropCause.BLOCK,
                context = DropContext(
                    player = event.player,
                    block = block,
                    tool = event.item
                ),
                dropLocation = block.location,
                cancellable = event
            )

            TriggerShear.dispatch(
                event.player.toDispatcher(),
                TriggerData(
                    player = event.player,
                    block = block,
                    item = event.item,
                    location = block.location,
                    event = editableEvent,
                    value = originalDrops.sumOf { it.amount }.toDouble()
                )
            )

            event.drops.clear()
            event.drops.addAll(editableEvent.drops)

            val totalXP = editableEvent.items.sumOf { it.xp }
            if (totalXP > 0) {
                DropQueue(event.player)
                    .setLocation(block.location)
                    .addXP(totalXP)
                    .push()
            }
        }
    }
}
