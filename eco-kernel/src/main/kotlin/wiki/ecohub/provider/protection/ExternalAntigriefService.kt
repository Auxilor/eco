package wiki.ecohub.provider.protection

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [AntigriefProvider]s. An action is only allowed if every provider allows it.
 */
object ExternalAntigriefService : ExternalProviderService<AntigriefProvider>() {
    /**
     * Get if a player can pick up an item at a location.
     *
     * @param player   The player.
     * @param location The location.
     * @return If every provider allows it.
     */
    fun canPickupItem(player: Player, location: Location): Boolean = providers.allSafely { it.canPickupItem(player, location) }

    /**
     * Get if a player can break a block.
     *
     * @param player The player.
     * @param block  The block.
     * @return If every provider allows it.
     */
    fun canBreakBlock(player: Player, block: Block): Boolean = providers.allSafely { it.canBreakBlock(player, block) }

    /**
     * Get if a player can create an explosion at a location.
     *
     * @param player   The player.
     * @param location The location.
     * @return If every provider allows it.
     */
    fun canCreateExplosion(player: Player, location: Location): Boolean = providers.allSafely { it.canCreateExplosion(player, location) }

    /**
     * Get if a player can place a block.
     *
     * @param player The player.
     * @param block  The block.
     * @return If every provider allows it.
     */
    fun canPlaceBlock(player: Player, block: Block): Boolean = providers.allSafely { it.canPlaceBlock(player, block) }

    /**
     * Get if a player can injure an entity.
     *
     * @param player The player.
     * @param victim The entity.
     * @return If every provider allows it.
     */
    fun canInjure(player: Player, victim: LivingEntity): Boolean = providers.allSafely { it.canInjure(player, victim) }
}
