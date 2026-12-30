package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.MineBlockEffect
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `mine_block`, which fires when the player successfully breaks a block.
 */
object TriggerMineBlock : Trigger("mine_block") {
    override val description = "Fires when the player successfully breaks a block."

    override val categories = setOf("world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block that was broken.",
        TriggerParameter.LOCATION to "The location of the broken block.",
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
     * Implementation notes:
     * - `if (block.hasMetadata(MineBlockEffect.preventTriggerKey))`: Broken by a mine effect with prevent_trigger: keep_events, so the events fire as normal
     *   but the block shouldn't re-run the effect chain that broke it.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block

        if (!ExternalAntigriefService.canBreakBlock(player, block)) {
            return
        }

        if (block.hasMetadata(MineBlockEffect.preventTriggerKey)) {
            return
        }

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
