package wiki.ecohub.modules.effectssystem.internal.effect.block.mine

import org.bukkit.block.Block
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.matches
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.abs

/**
 * Decides which blocks a mining effect may break, from its `whitelist` and `blacklisted_blocks`.
 *
 * @param config The effect's config.
 * @param data The trigger data.
 * @param player The player who is mining.
 * @param origin The block the player mined.
 * @param checkHardness If blocks harder than [origin] are left alone.
 */
internal class MineableBlocks(
    config: Config,
    data: TriggerData,
    private val player: Player,
    private val origin: Block,
    private val checkHardness: Boolean
) {
    private val whitelist = config.getStringsOrNull("whitelist")?.map { Blocks.lookup(it) }
    private val blacklist = config.getFormattedStrings("blacklisted_blocks", data).map { Blocks.lookup(it) }
    private val originHardness = Blocks.hardness(origin)

    /**
     * Check that a block is loaded, passes the config's lists, can be broken, and is not protected.
     *
     * @param target The block.
     * @return If the block may be broken.
     */
    fun allows(target: Block): Boolean =
        target.location.isReachable() && isListed(target) && isBreakable(target) &&
            ExternalAntigriefService.canBreakBlock(player, target)

    /**
     * Check that a block passes [allows], is within the height limits of the world, and is not air.
     *
     * @param target The block.
     * @return If the block may be broken.
     */
    fun allowsSolid(target: Block): Boolean =
        target.location.isReachable() && target.y in origin.world.minHeight..origin.world.maxHeight &&
            !target.type.isAir && allows(target)

    private fun isListed(target: Block): Boolean =
        !blacklist.matches(target) && (whitelist == null || whitelist.matches(target))

    private fun isBreakable(target: Block): Boolean {
        val hardness = Blocks.hardness(target)

        return hardness >= 0 && (!checkHardness || hardness <= originHardness)
    }
}

/**
 * Check if an offset is on an edge of a cube, where at least two axes are at the full radius.
 *
 * @param radius The radius of the cube.
 * @param x The x offset.
 * @param y The y offset.
 * @param z The z offset.
 * @return If the offset is on an edge.
 */
internal fun isCubeEdge(radius: Int, x: Int, y: Int, z: Int): Boolean =
    listOf(x, y, z).count { abs(it) == radius } >= 2
