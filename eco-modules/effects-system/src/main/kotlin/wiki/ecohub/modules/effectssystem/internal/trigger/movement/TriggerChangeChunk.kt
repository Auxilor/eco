package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import io.papermc.paper.event.entity.EntityMoveEvent
import org.bukkit.Location
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val CHUNK_BITS = 4

/**
 * Trigger `change_chunk`, which fires when the player or a living entity moves into a different chunk.
 */
object TriggerChangeChunk : Trigger("change_chunk") {
    override val description = "Fires when the player or a living entity moves into a different chunk."

    override val categories = setOf("world", "movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that changed chunk, if it is not a player.",
        TriggerParameter.LOCATION to "The location that was moved to.",
        TriggerParameter.VELOCITY to "The velocity of the entity.",
        TriggerParameter.ITEM to "The item held in the main hand."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VELOCITY,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [PlayerMoveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        val player = event.player

        if (Platform.current.isPaper && !event.hasChangedBlock()) {
            return
        }

        if (isSameChunk(from = event.from, to = event.to)) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                velocity = player.velocity,
                event = event,
                item = player.equipment.itemInMainHand,
            )
        )
    }

    /**
     * Registers the listener for non-player entities moving, on Paper only.
     */
    override fun postRegister() {
        if (Platform.current.isPaper) {
            plugin.eventManager.registerListener(PaperExclusiveListeners)
        }
    }

    private fun isSameChunk(from: Location, to: Location): Boolean =
        from.blockX shr CHUNK_BITS == to.blockX shr CHUNK_BITS && from.blockZ shr CHUNK_BITS == to.blockZ shr CHUNK_BITS

    private object PaperExclusiveListeners : Listener {
        @EventHandler(ignoreCancelled = true)
        fun handle(event: EntityMoveEvent) {
            val entity = event.entity as? LivingEntity ?: return

            if (entity is Player) {
                return
            }

            if (!event.hasExplicitlyChangedBlock()) {
                return
            }

            if (isSameChunk(from = event.from, to = event.to)) {
                return
            }

            TriggerChangeChunk.dispatch(
                entity.toDispatcher(), TriggerData(
                    victim = entity as? LivingEntity,
                    location = event.to,
                    velocity = entity.velocity,
                    event = event,
                    item = entity.getEquippedItem(EquipmentSlot.HAND)
                )
            )
        }
    }
}
