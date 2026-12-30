package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockPlaceEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `place_block`, which fires when the player places a block.
 */
object TriggerPlaceBlock : Trigger("place_block") {
    override val description = "Fires when the player places a block."

    override val categories = setOf("world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block that was placed.",
        TriggerParameter.LOCATION to "The location where the block was placed.",
        TriggerParameter.ITEM to "The item that was placed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [BlockPlaceEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BlockPlaceEvent) {
        val player = event.player
        val block = event.blockPlaced

        if (!ExternalAntigriefService.canPlaceBlock(player, block)) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                block = block,
                location = block.location,
                event = event,
                item = event.itemInHand
            )
        )
    }
}
