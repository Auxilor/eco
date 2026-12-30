package wiki.ecohub.modules.antigrief.claim

import com.bekvon.bukkit.residence.containers.Flags
import com.bekvon.bukkit.residence.listeners.ResidenceBlockListener
import com.bekvon.bukkit.residence.listeners.ResidenceEntityListener
import com.bekvon.bukkit.residence.protection.FlagPermissions
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for Residence.
 *
 * Delegates to Residence's own block and entity listeners and checks the `explode` and `itempickup` flags.
 */
class AntigriefResidence : AntigriefProvider {
    override fun canBreakBlock(player: Player, block: Block): Boolean = ResidenceBlockListener.canBreakBlock(player, block, false)

    override fun canPlaceBlock(player: Player, block: Block): Boolean = ResidenceBlockListener.canPlaceBlock(player, block, false)

    override fun canCreateExplosion(player: Player, location: Location): Boolean {
        return FlagPermissions.getPerms(location, player)
            .has(Flags.explode, FlagPermissions.FlagCombo.TrueOrNone)
    }

    override fun canInjure(player: Player, victim: LivingEntity): Boolean = ResidenceEntityListener.canDamageEntity(player, victim, false)

    override fun canPickupItem(player: Player, location: Location): Boolean {
        return FlagPermissions.getPerms(location, player)
            .playerHas(player, Flags.itempickup, FlagPermissions.FlagCombo.TrueOrNone)
    }
}
