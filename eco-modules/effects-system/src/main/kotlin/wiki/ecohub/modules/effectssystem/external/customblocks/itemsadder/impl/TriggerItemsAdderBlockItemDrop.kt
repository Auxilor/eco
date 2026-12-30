package wiki.ecohub.modules.effectssystem.external.customblocks.itemsadder.impl

import dev.lone.itemsadder.api.Events.CustomBlockBreakEvent
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.ItemSpawnEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin
import wiki.ecohub.game.drop.DropContribution
import wiki.ecohub.game.drop.LibreforgeDrops
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.game.world.worldName
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.game.drop.TriggerBlockItemDrop
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Routes ItemsAdder custom block drops through eco's drop pipeline.
 *
 * When a player breaks a custom block, the items it spawns are captured for one tick and then dropped with the
 * block item drop contributions applied.
 */
object TriggerItemsAdderBlockItemDrop : Listener {
    private data class PendingBreak(
        val playerUuid: UUID,
        val items: MutableList<ItemStack>,
        val contribution: DropContribution
    )

    private val pending = ConcurrentHashMap<Location, PendingBreak>()
    private val reDropping = ThreadLocal.withInitial { false }

    /**
     * Starts capturing drops for a broken ItemsAdder block.
     *
     * Skips creative and spectator players, players the antigrief check denies, and does nothing when the block item
     * drop trigger is disabled. The captured drops are processed one tick later.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: CustomBlockBreakEvent) {
        val player = event.player
        if (!TriggerBlockItemDrop.isEnabled && !TelekinesisUtils.testPlayer(player)) return
        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) return
        if (!ExternalAntigriefService.canBreakBlock(player, event.block)) return

        val loc = event.block.location
        val contribution = LibreforgeDrops.contributions(
            DropCause.BLOCK,
            DropContext(
                player = player,
                block = event.block,
                tool = player.inventory.getItem(EquipmentSlot.HAND)
            ),
            loc
        )
        pending[loc] = PendingBreak(player.uniqueId, mutableListOf(), contribution)

        plugin.scheduler.atLocation(loc).runLater(1) {
            pending.remove(loc)?.let { processDrops(loc, it) }
        }
    }

    /**
     * Clears the extra drop contribution when the block break was cancelled.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handleCancelled(event: CustomBlockBreakEvent) {
        if (!event.isCancelled) return

        pending.computeIfPresent(event.block.location) { _, pendingBreak ->
            pendingBreak.copy(contribution = DropContribution.EMPTY)
        }
    }

    /**
     * Captures and cancels items that spawn within two blocks of a pending custom block break.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun handle(event: ItemSpawnEvent) {
        if (reDropping.get()) return

        val itemLoc = event.entity.location

        val entry = pending.entries.firstOrNull { (blockLoc, _) ->
            blockLoc.worldName == itemLoc.worldName &&
                itemLoc.distanceSquared(blockLoc.clone().add(0.5, 0.5, 0.5)) <= 4.0
        } ?: return

        event.isCancelled = true
        entry.value.items.add(event.entity.itemStack.clone())
    }

    // Implementation notes:
    // - `reDropping.set(true)`: The pipeline delivers through a DropQueue, which drops in the world
    //   when the player has no telekinesis - guard so we don't re-collect our
    //   own drops in the ItemSpawnEvent handler above.
    private fun processDrops(loc: Location, pendingBreak: PendingBreak) {
        val items = pendingBreak.items.filterNotEmpty()
        val contribution = pendingBreak.contribution
        if (items.isEmpty() && contribution.items.isEmpty() && contribution.xp == 0) return

        val player = Bukkit.getServer().getPlayer(pendingBreak.playerUuid) ?: return

        reDropping.set(true)
        try {
            LibreforgeDrops.dropAll(
                items,
                DropCause.BLOCK,
                DropContext(
                    player = player,
                    block = loc.block,
                    tool = player.inventory.getItem(EquipmentSlot.HAND)
                ),
                loc,
                contribution = contribution
            )
        } finally {
            reDropping.set(false)
        }
    }
}
