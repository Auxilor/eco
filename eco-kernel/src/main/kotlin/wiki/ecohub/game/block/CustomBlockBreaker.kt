package wiki.ecohub.game.block

import org.bukkit.block.Block
import org.bukkit.entity.Player

/**
 * Breaks blocks that belong to a custom block plugin which refuses breaks it did not start.
 */
interface CustomBlockBreaker {
    /**
     * Get if a block belongs to this plugin and can't be broken through the server.
     *
     * @param player The player who breaks the block.
     * @param block The block.
     * @return If this breaker has to break the block.
     */
    fun handles(player: Player, block: Block): Boolean

    /**
     * Break a block and drop the loot of the custom block.
     *
     * @param player The player who breaks the block.
     * @param block The block.
     * @param silent If no events should be fired.
     */
    fun breakBlock(player: Player, block: Block, silent: Boolean)
}
