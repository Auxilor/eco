package wiki.ecohub.provider.protection

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for antigrief, land claim, and combat protection providers.
 *
 * Implemented for plugins such as WorldGuard, GriefPrevention, Towny, Lands, Kingdoms,
 * BentoBox, SuperiorSkyblock2, and CombatLogX, so that eco can check whether a player is
 * allowed to perform an action at a given location before doing it on their behalf.
 *
 * All methods are permissive by convention: return `true` if the action is allowed.
 *
 * @see ExternalAntigriefService
 */
interface AntigriefProvider : ServicedProvider<AntigriefProvider> {
    /**
     * Can player break block.
     *
     * @param player The player.
     * @param block  The block.
     * @return If player can break block.
     */
    fun canBreakBlock(player: Player, block: Block): Boolean

    /**
     * Can player create explosion at location.
     *
     * @param player   The player.
     * @param location The location.
     * @return If player can create explosion.
     */
    fun canCreateExplosion(player: Player, location: Location): Boolean

    /**
     * Can player place block.
     *
     * @param player The player.
     * @param block  The block.
     * @return If player can place block.
     */
    fun canPlaceBlock(player: Player, block: Block): Boolean

    /**
     * Can player injure living entity.
     *
     * @param player The player.
     * @param victim The victim.
     * @return If player can injure.
     */
    fun canInjure(player: Player, victim: LivingEntity): Boolean

    /**
     * Can player pick up item.
     *
     * Defaults to true; override only if the plugin protects item pickup.
     *
     * @param player   The player.
     * @param location The location.
     * @return If player can pick up item.
     */
    fun canPickupItem(player: Player, location: Location): Boolean = true

    override val service get() = ExternalAntigriefService
}
