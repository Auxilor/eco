package wiki.ecohub.game.block

import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockFertilizeEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin

private const val CHUNK_MASK = 15

/**
 * Tracks blocks grown or changed by bone meal, stored in each chunk's persistent data container.
 */
object BonemealedBlocks : Listener {
    /**
     * Get if a block was grown or changed by bone meal.
     *
     * @param block The block.
     * @return If it was bonemealed.
     */
    fun isBonemealed(block: Block): Boolean =
        block.chunk.persistentDataContainer.has(block.bonemealedKey(), PersistentDataType.BYTE)

    /**
     * Get if a block is bonemealed once an event completes. Triggers read filters before this
     * listener sees the event, so a block being fertilised counts as bonemealed and a block being
     * placed does not.
     *
     * @param block The block.
     * @param event The event being handled, or null.
     * @return If the block is bonemealed after the event.
     */
    fun isBonemealedAfter(block: Block, event: Event?): Boolean = when (event) {
        is BlockFertilizeEvent -> event.block == block || event.blocks.any { it.block == block } || isBonemealed(block)
        is BlockPlaceEvent -> event.block != block && isBonemealed(block)
        else -> isBonemealed(block)
    }

    /**
     * Forget the mark on a block, for blocks removed without a [BlockBreakEvent].
     *
     * @param block The block.
     */
    fun clear(block: Block) {
        block.chunk.persistentDataContainer.remove(block.bonemealedKey())
    }

    /**
     * Mark every block a fertilize event grows or changes.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onFertilize(event: BlockFertilizeEvent) {
        mark(event.block)

        for (state in event.blocks) {
            mark(state.block)
        }
    }

    /**
     * Forget the mark on a placed block.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        clear(event.block)
    }

    /**
     * Forget the mark on a broken block a tick later, so effects running on the same break still
     * see the block as bonemealed.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        plugin.scheduler.atLocation(block.location).runLater(1) {
            clear(block)
        }
    }

    private fun mark(block: Block) {
        block.chunk.persistentDataContainer.set(block.bonemealedKey(), PersistentDataType.BYTE, 1)
    }

    private fun Block.bonemealedKey(): NamespacedKey =
        plugin.createNamespacedKey("bonemealed_${this.x and CHUNK_MASK}_${this.y}_${this.z and CHUNK_MASK}")
}

/**
 * If this block was grown or changed by bone meal.
 */
val Block.isBonemealed: Boolean
    get() = BonemealedBlocks.isBonemealed(this)
