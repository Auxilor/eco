package wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl

import net.william278.huskclaims.api.BukkitHuskClaimsAPI
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing inside a HuskClaims admin claim.
 *
 * Registered as the `in_admin_claim` condition.
 */
object ConditionInAdminClaim : Condition<NoCompileData>("in_admin_claim") {
    override val description = "Passes when the player is standing inside a HuskClaims admin claim."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the HuskClaims plugin.")

    override fun isMet(dispatcher: Dispatcher<*>, config: Config, holder: ProvidedHolder, compileData: NoCompileData): Boolean {
        dispatcher.get<Player>() ?: return false
        val location = dispatcher.location ?: return false
        val position = BukkitHuskClaimsAPI.getInstance().getPosition(location)
        val claimOptional = BukkitHuskClaimsAPI.getInstance().getClaimAt(position)
        if (!claimOptional.isPresent) return false
        return claimOptional.get().isAdminClaim()
    }
}
