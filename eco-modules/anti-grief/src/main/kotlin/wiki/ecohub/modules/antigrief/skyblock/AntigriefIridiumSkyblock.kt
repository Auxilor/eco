package wiki.ecohub.modules.antigrief.skyblock

import com.iridium.iridiumskyblock.api.IridiumSkyblockAPI
import com.iridium.iridiumskyblock.dependencies.iridiumteams.PermissionType
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for IridiumSkyblock.
 *
 * Checks island permissions at the target location; denies block and explosion actions when the API is not loaded.
 */
class AntigriefIridiumSkyblock : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean {
        val api = IridiumSkyblockAPI.getInstance() ?: return false

        return api.getIslandPermission(api.getIslandViaLocation(block.location).orElse(null) ?: return true, api.getUser(player), PermissionType.BLOCK_BREAK)
    }

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean {
        val api = IridiumSkyblockAPI.getInstance() ?: return false

        return api.getIslandPermission(api.getIslandViaLocation(location).orElse(null) ?: return true, api.getUser(player), PermissionType.BLOCK_BREAK)
    }

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean {
        val api = IridiumSkyblockAPI.getInstance() ?: return false

        return api.getIslandPermission(api.getIslandViaLocation(block.location).orElse(null) ?: return true, api.getUser(player), PermissionType.BLOCK_PLACE)
    }

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val api = IridiumSkyblockAPI.getInstance() ?: return false

        val island = api.getIslandViaLocation(victim.location).orElse(null) ?: return victim !is Player

        return victim is Player || api.getIslandPermission(island, api.getUser(player), PermissionType.KILL_MOBS)
    }

    /*
    val api = IridiumSkyblockAPI.getInstance()
    return api.getIslandPermission(api.getIslandViaLocation(location).orElse(null) ?: return true, api.getUser(player), PermissionType.PICKUP_ITEMS)

    PICKUP_ITEMS was removed in Iridium v4
     */
    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
