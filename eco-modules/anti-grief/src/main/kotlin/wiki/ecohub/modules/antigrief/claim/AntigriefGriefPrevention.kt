package wiki.ecohub.modules.antigrief.claim

import me.ryanhamshire.GriefPrevention.Claim
import me.ryanhamshire.GriefPrevention.GriefPrevention
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AntigriefProvider

/**
 * Antigrief provider for GriefPrevention.
 *
 * Checks the claim at the target location; actions outside any claim are allowed. PvP is only allowed outside claims.
 */
class AntigriefGriefPrevention : AntigriefProvider {
    override fun canBreakBlock(
        player: Player,
        block: Block
    ): Boolean {
        val claim: Claim? = GriefPrevention.instance.dataStore.getClaimAt(block.location, false, null)
        return if (claim != null) {
            claim.allowBreak(player, block.type) == null
        } else {
            true
        }
    }

    override fun canCreateExplosion(
        player: Player,
        location: Location
    ): Boolean {
        val claim: Claim? = GriefPrevention.instance.dataStore.getClaimAt(location, false, null)
        return claim?.areExplosivesAllowed != false
    }

    override fun canPlaceBlock(
        player: Player,
        block: Block
    ): Boolean {
        val claim: Claim? = GriefPrevention.instance.dataStore.getClaimAt(block.location, false, null)
        return if (claim != null) {
            claim.allowBuild(player, block.type) == null
        } else {
            true
        }
    }

    override fun canInjure(
        player: Player,
        victim: LivingEntity
    ): Boolean {
        val claim: Claim? = GriefPrevention.instance.dataStore.getClaimAt(victim.location, false, null)
        return if (victim is Player) {
            claim == null
        } else {
            if (claim?.ownerID != null) {
                claim.ownerID == player.uniqueId
            } else {
                true
            }
        }
    }

    override fun canPickupItem(player: Player, location: Location): Boolean = true
}
