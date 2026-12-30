package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import io.papermc.paper.event.entity.EntityMoveEvent
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `move`, which fires when the player or a living entity moves to a new block.
 */
object TriggerMove : Trigger("move") {
    override val description = "Fires when the player or a living entity moves to a new block."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location that was moved to.",
        TriggerParameter.VELOCITY to "The velocity of the entity.",
        TriggerParameter.ITEM to "The item held in the main hand.",
        TriggerParameter.VALUE to "The distance moved."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VELOCITY,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [PlayerMoveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        val player = event.player

        if (!hasChangedBlock(event)) {
            return
        }

        val distance = if (event.to.world == event.from.world) {
            event.to.distance(event.from)
        } else {
            0.0
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                velocity = player.velocity,
                event = event,
                item = player.equipment.itemInMainHand,
                value = distance
            )
        )
    }

    /**
     * If [event] moved the player to a different block, using Paper's own check where available.
     *
     * @param event The move event.
     * @return If the block changed.
     */
    fun hasChangedBlock(event: PlayerMoveEvent): Boolean =
        if (Platform.current.isPaper) event.hasChangedBlock() else event.from.block != event.to.block

    /** Listeners for Paper-only events, registered only on Paper. */
    internal object PaperExclusiveListeners : Listener {
        /** Dispatches this trigger when a non-player living entity moves to a different block. */
        @EventHandler(ignoreCancelled = true)
        fun handle(event: EntityMoveEvent) {
            val entity = event.entity as? LivingEntity ?: return

            if (entity is Player || !event.hasChangedBlock()) {
                return
            }

            val distance = if (event.to.world == event.from.world) {
                event.to.distance(event.from)
            } else {
                0.0
            }

            TriggerMove.dispatch(
                entity.toDispatcher(),
                TriggerData(
                    location = entity.location,
                    velocity = entity.velocity,
                    event = event,
                    item = entity.getEquippedItem(EquipmentSlot.HAND),
                    value = distance
                )
            )
        }
    }
}
