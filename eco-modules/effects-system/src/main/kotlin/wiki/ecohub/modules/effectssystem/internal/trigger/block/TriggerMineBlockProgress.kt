package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockDamageEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `mine_block_progress`, which fires each time the player deals a hit of damage to a block while mining.
 */
object TriggerMineBlockProgress : Trigger("mine_block_progress") {
    override val description = "Fires each time the player deals a hit of damage to a block while mining."

    override val categories = setOf("world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block being mined.",
        TriggerParameter.LOCATION to "The location of the block being mined.",
        TriggerParameter.ITEM to "The item in the player's main hand."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [BlockDamageEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BlockDamageEvent) {
        val player = event.player
        val block = event.block

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                block = block,
                location = block.location,
                event = event,
                item = player.inventory.itemInMainHand
            )
        )
    }
}
