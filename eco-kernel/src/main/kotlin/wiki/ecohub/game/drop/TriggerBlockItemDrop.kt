package wiki.ecohub.game.drop

import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.block.data.BlockData
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockDropItemEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * The `block_item_drop` trigger: fires when a block a player broke drops its items, letting drop effects edit them.
 */
object TriggerBlockItemDrop : Trigger("block_item_drop") {
    override val description = "Fires when a block broken by the player drops its items."

    override val categories = setOf("world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block that was broken.",
        TriggerParameter.LOCATION to "The location of the broken block.",
        TriggerParameter.ITEM to "Empty — the drops are exposed through the drop count, not a single item.",
        TriggerParameter.VALUE to "The total number of items dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    @EventHandler(
        ignoreCancelled = true,
        priority = EventPriority.LOW
    )
    /**
     * Implementation notes:
     * - `val contributed = LibreforgeDrops.contributions(DropCause.BLOCK, conte...`: Contributed drops join the same event as the natural ones, so they're
     *   modified and cancellable like any other drop and the trigger still
     *   only fires once for the break.
     * - `val addedStacks = remainingDrops.filter { stack ->`: Drops added by effects (e.g. drop_item with add_to_drops) have no backing
     *   item entity, so the loop above can't emit them. Push them through a
     *   DropQueue (telekinesis-aware). These stacks already have their modifiers
     *   applied in place by the `dropResults` read above, so we must NOT read
     *   editableEvent.items again here or modifiers would be applied twice.
     */
    fun handle(event: BlockDropItemEvent) {
        val player = event.player
        val block = event.block

        if (!canDropFor(player) || event.blockState is Container || !ExternalAntigriefService.canBreakBlock(player, block)) {
            return
        }

        val brokenBlock = BrokenBlock(block, event.blockState.type, event.blockState.blockData)

        val itemEntityToStack = event.items.associateWith { it.itemStack }

        val context = DropContext(
            player = player,
            block = brokenBlock,
            blockState = event.blockState,
            tool = player.inventory.itemInMainHand
        )

        val contributed = LibreforgeDrops.contributions(DropCause.BLOCK, context, block.location)
        val originalDrops = itemEntityToStack.values.toList().filterNotEmpty() + contributed.items

        val editableEvent = EditableDropEvent(
            initialDrops = originalDrops,
            cause = DropCause.BLOCK,
            context = context,
            dropLocation = block.location,
            cancellable = event
        )

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                block = brokenBlock,
                location = block.location,
                event = editableEvent,
                item = null,
                value = originalDrops.sumOf { it.amount }.toDouble()
            )
        )

        val dropResults = editableEvent.items

        val remainingDrops = editableEvent.drops
        keepRemaining(event, itemEntityToStack, remainingDrops)

        val addedStacks = remainingDrops.filter { stack ->
            itemEntityToStack.values.none { it === stack }
        }
        if (addedStacks.isNotEmpty()) {
            DropQueue(player)
                .setLocation(block.location)
                .addItems(addedStacks)
                .push()
        }

        val totalXP = dropResults.sumOf { it.xp } + contributed.xp
        if (totalXP > 0) {
            DropQueue(player)
                .setLocation(block.location)
                .addXP(totalXP)
                .push()
        }
    }

    private class BrokenBlock(
        private val block: Block,
        private val brokenType: Material,
        private val brokenData: BlockData
    ): Block by block {
        override fun getType(): Material = brokenType

        override fun getBlockData(): BlockData = brokenData
    }

    private fun canDropFor(player: Player): Boolean =
        player.gameMode != GameMode.CREATIVE && player.gameMode != GameMode.SPECTATOR

    private fun keepRemaining(event: BlockDropItemEvent, stacks: Map<Item, ItemStack>, remainingDrops: Collection<ItemStack>) {
        event.items.removeIf { item ->
            val stack = stacks[item]
            stack == null || remainingDrops.none { drop -> drop === stack }
        }

        for (item in event.items) {
            stacks[item]?.let { item.setItemStack(it) }
        }
    }
}
