package wiki.ecohub.modules.antigrief.combat

import me.chancesd.pvpmanager.player.CombatPlayer
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for PvPManager.
 *
 * Only restricts PvP between players according to PvPManager; every other action is allowed.
 */
class AntigriefPvPManager: AntigriefProvider {
    override fun canBreakBlock(player: Player, block: Block): Boolean = true

    override fun canCreateExplosion(player: Player, location: Location): Boolean = true

    override fun canPlaceBlock(player: Player, block: Block): Boolean = true

    override fun canInjure(player: Player, victim: LivingEntity): Boolean {
        if (victim !is Player) {
            return true
        }

        val defender = CombatPlayer.get(victim) ?: return false

        return defender.hasPvPEnabled() && !defender.isNewbie || defender.isInCombat
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
