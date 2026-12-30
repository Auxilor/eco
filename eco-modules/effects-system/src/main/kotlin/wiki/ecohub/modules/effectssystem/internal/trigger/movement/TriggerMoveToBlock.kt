package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerMoveEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `move_to_block`, which fires when the player moves to a new block, with the block they are now on.
 */
object TriggerMoveToBlock : Trigger("move_to_block") {
    override val description = "Fires when the player moves to a new block, with the block they are now on."

    override val categories = setOf("movement", "world")

    override val additionalInfo = listOf(
        "The block is the one at the player's feet when it is a liquid or has collision (water, lava, carpet, slab), otherwise the block below.",
        "Use the blocks filter to choose which blocks fire it."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location that was moved to.",
        TriggerParameter.BLOCK to "The block the player is now on."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.BLOCK
    )

    /**
     * Dispatches this trigger from [PlayerMoveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        if (!TriggerMove.hasChangedBlock(event)) {
            return
        }

        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = event.to,
                block = blockMovedTo(event.to.block)
            )
        )
    }

    private fun blockMovedTo(feet: Block): Block =
        if (feet.isLiquid || !feet.isPassable) feet else feet.getRelative(BlockFace.DOWN)
}
