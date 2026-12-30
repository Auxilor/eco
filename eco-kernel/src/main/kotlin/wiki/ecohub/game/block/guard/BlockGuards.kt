package wiki.ecohub.game.block.guard

import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBurnEvent
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.block.BlockPistonExtendEvent
import org.bukkit.event.block.BlockPistonRetractEvent
import org.bukkit.event.entity.EntityExplodeEvent
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Keep this plugin's own blocks, such as placed crates or sell chests, safe from world damage.
 *
 * Explosions never destroy a guarded block on their own: [onExplosion] decides, and can remove the
 * block itself, for example to drop its contents. The guard is a listener of this plugin, so it
 * stops when the plugin disables.
 *
 * @param stopsPistons If a piston move that would push or pull a guarded block is cancelled.
 * @param stopsFire If fire burning a guarded block away is cancelled.
 * @param onExplosion Called for each guarded block an explosion would destroy, before the world
 * changes. True takes the block out of the explosion; false lets the explosion destroy it.
 * @param isGuarded If a block is one of this plugin's guarded blocks.
 */
fun EcoPlugin.guardBlocks(
    stopsPistons: Boolean = false,
    stopsFire: Boolean = false,
    onExplosion: (Block) -> Boolean = { true },
    isGuarded: (Block) -> Boolean
) {
    eventManager.registerListener(BlockGuardListener(isGuarded, stopsPistons, stopsFire, onExplosion))
}

/** The listener [guardBlocks] registers. */
internal class BlockGuardListener(
    private val isGuarded: (Block) -> Boolean,
    private val stopsPistons: Boolean,
    private val stopsFire: Boolean,
    private val onExplosion: (Block) -> Boolean
) : Listener {
    /** Spares guarded blocks from an entity explosion. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onEntityExplode(event: EntityExplodeEvent) {
        spare(event.blockList())
    }

    /** Spares guarded blocks from a block explosion. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBlockExplode(event: BlockExplodeEvent) {
        spare(event.blockList())
    }

    /** Cancels a piston push that moves a guarded block, if pistons are stopped. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPistonExtend(event: BlockPistonExtendEvent) {
        if (stopsPistons && event.blocks.any(isGuarded)) {
            event.isCancelled = true
        }
    }

    /** Cancels a piston pull that moves a guarded block, if pistons are stopped. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPistonRetract(event: BlockPistonRetractEvent) {
        if (stopsPistons && event.blocks.any(isGuarded)) {
            event.isCancelled = true
        }
    }

    /** Cancels fire burning a guarded block, if fire is stopped. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBurn(event: BlockBurnEvent) {
        if (stopsFire && isGuarded(event.block)) {
            event.isCancelled = true
        }
    }

    private fun spare(blocks: MutableList<Block>) {
        blocks.removeIf { isGuarded(it) && onExplosion(it) }
    }
}
