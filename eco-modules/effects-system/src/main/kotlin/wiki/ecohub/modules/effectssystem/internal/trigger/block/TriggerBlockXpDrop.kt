package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.GameMode
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.trigger.EditableXpDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.rules.trigger.XpDropCause
import wiki.ecohub.rules.trigger.XpDropContext

/**
 * Trigger `block_xp_drop`, which fires when a block broken by the player drops experience.
 */
object TriggerBlockXpDrop : Trigger("block_xp_drop") {
    override val description = "Fires when a block broken by the player drops experience."

    override val categories = setOf("world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block that was broken.",
        TriggerParameter.LOCATION to "The location of the broken block.",
        TriggerParameter.VALUE to "The amount of XP dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    @EventHandler(
        ignoreCancelled = true,
        priority = EventPriority.LOW
    )
    /**
     * Dispatches this trigger from [BlockBreakEvent].
     *
     * @param event The event.
     */
    fun handle(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block

        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) {
            return
        }

        if (!ExternalAntigriefService.canBreakBlock(player, block)) {
            return
        }

        if (event.expToDrop <= 0) {
            return
        }

        val editableEvent = EditableXpDropEvent(
            initialXp = event.expToDrop,
            cause = XpDropCause.BLOCK,
            context = XpDropContext(
                player = player,
                block = block
            ),
            dropLocation = block.location
        )

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                block = block,
                location = block.location,
                event = editableEvent,
                value = event.expToDrop.toDouble()
            )
        )

        event.expToDrop = editableEvent.finalXp
    }
}
