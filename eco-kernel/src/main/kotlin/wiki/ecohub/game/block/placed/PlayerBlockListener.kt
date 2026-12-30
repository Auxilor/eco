package wiki.ecohub.game.block.placed

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockMultiPlaceEvent
import org.bukkit.event.block.BlockPistonExtendEvent
import org.bukkit.event.block.BlockPistonRetractEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.world.StructureGrowEvent
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Marks blocks players place, and keeps the markers in step as blocks break, grow and are pushed by pistons.
 *
 * @param plugin The plugin, used to schedule unmarking.
 * @param markers The marker store.
 */
class PlayerBlockListener(
    private val plugin: EcoPlugin,
    private val markers: PlayerPlacedMarkers
) : Listener {
    /**
     * Mark a placed block.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        markers.mark(event.blockPlaced)
    }

    /**
     * Mark the main block of a multi-block placement.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockMultiPlaceEvent) {
        markers.mark(event.blockPlaced)
    }

    /**
     * Unmark a broken block, on the block's region thread.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        this.plugin.scheduler.atLocation(block.location).run {
            markers.unmark(block)
        }
    }

    /**
     * Unmark blocks replaced by a growing structure, on the next tick.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onGrow(event: StructureGrowEvent) {
        markers.unmarkLater(event.blocks.map { it.block } + event.location.block)
    }

    /**
     * Move the markers of blocks pushed by a piston, on the next tick.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onExtend(event: BlockPistonExtendEvent) {
        markers.moveLater(event.blocks.toList(), event.direction)
    }

    /**
     * Move the markers of blocks pulled by a piston, on the next tick.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onRetract(event: BlockPistonRetractEvent) {
        markers.moveLater(event.blocks.toList(), event.direction)
    }
}
