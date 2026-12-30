package wiki.ecohub.modules.antigrief.skyblock

import com.songoda.skyblock.SkyBlock
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Monster
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for FabledSkyBlock.
 *
 * Checks island role permissions at the target location, honouring the `fabledskyblock.bypass` permissions.
 */
class AntigriefFabledSkyBlock : AntigriefProvider {
    private val skyblock = JavaPlugin.getPlugin(SkyBlock::class.java)

    override fun canBreakBlock(player: Player, block: Block): Boolean {
        val island = skyblock.islandManager.getIslandAtLocation(block.location) ?: return true

        if (player.hasPermission("fabledskyblock.bypass.destroy")) {
            return true
        }

        return skyblock.permissionManager.hasPermission(island, "Destroy", island.getRole(player))
    }

    override fun canCreateExplosion(player: Player, location: Location): Boolean {
        val island = skyblock.islandManager.getIslandAtLocation(location) ?: return true

        if (player.hasPermission("fabledskyblock.bypass.explosions")) {
            return true
        }

        return skyblock.permissionManager.hasPermission(island, "Explosions", island.getRole(player))
    }

    override fun canPlaceBlock(player: Player, block: Block): Boolean {
        val island = skyblock.islandManager.getIslandAtLocation(block.location) ?: return true

        if (player.hasPermission("fabledskyblock.bypass.place")) {
            return true
        }

        return skyblock.permissionManager.hasPermission(island, "Place", island.getRole(player))
    }

    override fun canInjure(player: Player, victim: LivingEntity): Boolean {
        val island = skyblock.islandManager.getIslandAtLocation(victim.location) ?: return true

        if (victim is Player) return skyblock.permissionManager.hasPermission(island, "PvP", island.getRole(player))

        val islandPermission = if (victim is Monster) "MonsterHurting" else "MobHurting"

        return skyblock.permissionManager.hasPermission(island, islandPermission, island.getRole(player))
    }

    override fun canPickupItem(player: Player, location: Location): Boolean {
        val island = skyblock.islandManager.getIslandAtLocation(location) ?: return true

        if (player.hasPermission("fabledskyblock.bypass.itempickup")) {
            return true
        }

        return skyblock.permissionManager.hasPermission(island, "ItemPickup", island.getRole(player))
    }
}
