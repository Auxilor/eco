package wiki.ecohub.game.block

import org.bukkit.block.Block
import org.bukkit.entity.Player
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The breakers of every loaded custom block plugin that needs one.
 */
object CustomBlockBreakers {
    private val breakers = CopyOnWriteArrayList<CustomBlockBreaker>()

    /**
     * Register a breaker.
     *
     * @param breaker The breaker.
     */
    @JvmStatic
    fun register(breaker: CustomBlockBreaker) {
        breakers.addIfAbsent(breaker)
    }

    /**
     * Unregister a breaker.
     *
     * @param breaker The breaker.
     */
    @JvmStatic
    fun unregister(breaker: CustomBlockBreaker) {
        breakers.remove(breaker)
    }

    /**
     * Get if a block has to be broken through the plugin that owns it.
     *
     * @param player The player who breaks the block.
     * @param block The block.
     * @return If a breaker handles the block.
     */
    @JvmStatic
    fun handles(player: Player, block: Block): Boolean = find(player, block) != null

    /**
     * Break a block through the plugin that owns it.
     *
     * @param player The player who breaks the block.
     * @param block The block.
     * @param silent If no events should be fired.
     * @return If a breaker handled the block. If not, the server should break it.
     */
    @JvmStatic
    fun breakBlock(player: Player, block: Block, silent: Boolean): Boolean {
        val breaker = find(player, block) ?: return false
        breaker.breakBlock(player, block, silent)
        return true
    }

    private fun find(player: Player, block: Block): CustomBlockBreaker? =
        breakers.firstOrNull { it.handles(player, block) }
}
