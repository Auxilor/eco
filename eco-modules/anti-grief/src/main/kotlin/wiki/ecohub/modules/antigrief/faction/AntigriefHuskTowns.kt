package wiki.ecohub.modules.antigrief.faction

import net.william278.husktowns.api.BukkitHuskTownsAPI
import net.william278.husktowns.claim.Position
import net.william278.husktowns.libraries.cloplib.operation.Operation
import net.william278.husktowns.libraries.cloplib.operation.OperationType
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Monster
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for HuskTowns.
 *
 * Asks HuskTowns whether the matching operation type is allowed; allows everything when the API or user is unavailable.
 */
class AntigriefHuskTowns : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean {
        val api = BukkitHuskTownsAPI.getInstance() ?: return true

        val user = api.getOnlineUser(player) ?: return true

        return api.isOperationAllowed(
            Operation.of(
                user,
                OperationType.BLOCK_BREAK,
                Position.at(
                    block.location.x,
                    block.location.y,
                    block.location.z,
                    api.getWorld(block.world)
                ),
                true
            )
        )
    }

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean {
        val api = BukkitHuskTownsAPI.getInstance() ?: return true

        val user = api.getOnlineUser(player) ?: return true

        return api.isOperationAllowed(
            Operation.of(
                user,
                OperationType.EXPLOSION_DAMAGE_ENTITY,
                Position.at(
                    location.x,
                    location.y,
                    location.z,
                    api.getWorld(location.world)
                ),
                true
            )
        )
    }

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean {
        val api = BukkitHuskTownsAPI.getInstance() ?: return true

        val user = api.getOnlineUser(player) ?: return true

        return api.isOperationAllowed(
            Operation.of(
                user,
                OperationType.BLOCK_PLACE,
                Position.at(
                    block.location.x,
                    block.location.y,
                    block.location.z,
                    api.getWorld(block.world)
                ),
                true
            )
        )
    }

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val api = BukkitHuskTownsAPI.getInstance() ?: return true

        val user = api.getOnlineUser(player) ?: return true

        return api.isOperationAllowed(
            Operation.of(
                user,
                when(victim) {
                    is Monster -> OperationType.PLAYER_DAMAGE_MONSTER
                    is Player -> OperationType.PLAYER_DAMAGE_PLAYER
                    else -> OperationType.PLACE_HANGING_ENTITY
                },
                Position.at(
                    player.location.x,
                    player.location.y,
                    player.location.z,
                    api.getWorld(player.world)
                ),
                true
            )
        )
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
