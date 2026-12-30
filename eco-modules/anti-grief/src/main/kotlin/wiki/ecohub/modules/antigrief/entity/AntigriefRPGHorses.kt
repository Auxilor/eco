package wiki.ecohub.modules.antigrief.entity

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.plugins.rpghorses.RPGHorsesMain
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for RPGHorses.
 *
 * Only stops players injuring an RPG horse owned by someone else; every other action is allowed.
 */
class AntigriefRPGHorses : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean = true

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean = true

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean = true

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val horse = RPGHorsesMain.getInstance().rpgHorseManager.getRPGHorse(victim)?: return true
        return horse.horseOwner.uuid.equals(player.uniqueId)
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
