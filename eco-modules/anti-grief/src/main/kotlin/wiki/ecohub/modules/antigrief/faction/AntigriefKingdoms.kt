package wiki.ecohub.modules.antigrief.faction

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.kingdoms.constants.group.Kingdom
import org.kingdoms.constants.land.Land
import org.kingdoms.constants.land.location.SimpleLocation
import org.kingdoms.constants.player.KingdomPlayer
import org.kingdoms.managers.land.BuildingProcessor
import org.kingdoms.managers.pvp.PvPManager
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for Kingdoms.
 *
 * Uses Kingdoms' building processor for block changes and kingdom relations for PvP; actions outside claimed land are allowed.
 */
class AntigriefKingdoms : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean {
        val kp: KingdomPlayer = KingdomPlayer.getKingdomPlayer(player)
        if (kp.isAdmin) {
            return true
        }
        return BuildingProcessor(
            kp,
            SimpleLocation.of(block),
            false
        ).process().isSuccessful
    }

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean = canBreakBlock(player, location.block)

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean {
        val kp: KingdomPlayer = KingdomPlayer.getKingdomPlayer(player)
        if (kp.isAdmin) {
            return true
        }
        return BuildingProcessor(
            kp,
            SimpleLocation.of(block),
            true
        ).process().isSuccessful
    }

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val target = victim
        return if (target is Player) {
            PvPManager.canFight(player, target)
        } else {
            val land = Land.getLand(victim.location) ?: return true
            if (!land.isClaimed) {
                return true
            }
            val kingdom: Kingdom = land.kingdom
            kingdom.isMember(player)
        }
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
