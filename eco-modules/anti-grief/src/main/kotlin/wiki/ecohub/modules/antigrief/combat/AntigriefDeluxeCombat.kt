package wiki.ecohub.modules.antigrief.combat

import nl.marido.deluxecombat.api.DeluxeCombatAPI
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for DeluxeCombat.
 *
 * Only restricts PvP between players according to DeluxeCombat; every other action is allowed.
 */
class AntigriefDeluxeCombat: AntigriefProvider {
    override fun canBreakBlock(player: Player, block: Block): Boolean = true

    override fun canCreateExplosion(player: Player, location: Location): Boolean = true

    override fun canPlaceBlock(player: Player, block: Block): Boolean = true

    override fun canInjure(player: Player, victim: LivingEntity): Boolean {
        val api = DeluxeCombatAPI()

        if (victim !is Player) {
            return true
        }

        val canAttack = !api.hasProtection(player) && api.hasPvPEnabled(player)
        val canBeAttacked = !api.hasProtection(victim) && api.hasPvPEnabled(victim)

        return canAttack && (canBeAttacked || api.isInCombat(victim))
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
