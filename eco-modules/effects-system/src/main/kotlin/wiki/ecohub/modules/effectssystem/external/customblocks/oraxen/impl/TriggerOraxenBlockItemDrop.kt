package wiki.ecohub.modules.effectssystem.external.customblocks.oraxen.impl

import io.th0rgal.oraxen.api.events.noteblock.OraxenNoteBlockBreakEvent
import io.th0rgal.oraxen.api.events.stringblock.OraxenStringBlockBreakEvent
import io.th0rgal.oraxen.utils.drops.Drop
import org.bukkit.GameMode
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.drop.LibreforgeDrops
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.game.drop.TriggerBlockItemDrop
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext

/**
 * Routes Oraxen custom block drops through eco's drop pipeline.
 */
object TriggerOraxenBlockItemDrop : Listener {
    /**
     * Replaces the drops of a broken Oraxen note block with eco's drop pipeline.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun handle(event: OraxenNoteBlockBreakEvent) {
        val items = event.drop.loots.mapNotNull { it.itemStack }
        dispatchFor(event.player, event.block, items) { event.drop = Drop.emptyDrop() }
    }

    /**
     * Replaces the drops of a broken Oraxen string block with eco's drop pipeline.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun handle(event: OraxenStringBlockBreakEvent) {
        val items = event.drop.loots.mapNotNull { it.itemStack }
        dispatchFor(event.player, event.block, items) { event.drop = Drop.emptyDrop() }
    }

    private fun dispatchFor(player: Player, block: Block, rawItems: List<ItemStack>, clearDrop: () -> Unit) {
        if (!TriggerBlockItemDrop.isEnabled && !TelekinesisUtils.testPlayer(player)) return
        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) return
        if (!ExternalAntigriefService.canBreakBlock(player, block)) return

        val items = rawItems.filterNotEmpty()
        if (items.isEmpty()) return

        clearDrop()

        LibreforgeDrops.dropAll(
            items,
            DropCause.BLOCK,
            DropContext(
                player = player,
                block = block,
                tool = player.inventory.getItem(EquipmentSlot.HAND)
            ),
            block.location
        )
    }
}
