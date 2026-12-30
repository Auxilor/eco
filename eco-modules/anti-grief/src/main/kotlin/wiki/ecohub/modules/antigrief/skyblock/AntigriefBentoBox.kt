package wiki.ecohub.modules.antigrief.skyblock

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Monster
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider
import world.bentobox.bentobox.BentoBox
import world.bentobox.bentobox.api.flags.Flag
import world.bentobox.bentobox.api.user.User
import world.bentobox.bentobox.lists.Flags

/**
 * Antigrief provider for BentoBox.
 *
 * Checks the island flags at the target location; actions outside any island are allowed.
 */
class AntigriefBentoBox : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean {
        val island = BentoBox.getInstance().islandsManager.getIslandAt(block.location).orElse(null) ?: return true
        return island.isAllowed(User.getInstance(player), Flags.BREAK_BLOCKS)
    }

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean {
        val island = BentoBox.getInstance().islandsManager.getIslandAt(location).orElse(null) ?: return true
        return island.isAllowed(User.getInstance(player), Flags.TNT_DAMAGE)
    }

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean {
        val island = BentoBox.getInstance().islandsManager.getIslandAt(block.location).orElse(null) ?: return true
        return island.isAllowed(User.getInstance(player), Flags.PLACE_BLOCKS)
    }

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val island = BentoBox.getInstance().islandsManager.getIslandAt(victim.location).orElse(null) ?: return true
        return when (victim) {
            is Player -> island.isAllowed(User.getInstance(player), pvpFlag(victim.world.environment))
            is Monster -> island.isAllowed(User.getInstance(player), Flags.HURT_MONSTERS)
            else -> island.isAllowed(User.getInstance(player), Flags.HURT_ANIMALS)
        }
    }

    override fun canPickupItem(player: Player, location: Location): Boolean {
        val island = BentoBox.getInstance().islandsManager.getIslandAt(location).orElse(null) ?: return true
        return island.isAllowed(User.getInstance(player), Flags.ITEM_PICKUP)
    }

    private fun pvpFlag(environment: World.Environment): Flag = when (environment) {
        World.Environment.NORMAL, World.Environment.CUSTOM -> Flags.PVP_OVERWORLD
        World.Environment.NETHER -> Flags.PVP_NETHER
        World.Environment.THE_END -> Flags.PVP_END
    }
}
