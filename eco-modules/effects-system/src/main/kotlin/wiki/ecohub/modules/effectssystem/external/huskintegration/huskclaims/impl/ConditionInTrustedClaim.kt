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
 * Passes when the player is standing inside a HuskClaims claim that they own or are trusted in.
 *
 * Registered as the `in_trusted_claim` condition.
 */
object ConditionInTrustedClaim : Condition<NoCompileData>("in_trusted_claim") {
    override val description = "Passes when the player is standing inside a HuskClaims claim that they own or are trusted in."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the HuskClaims plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val location = dispatcher.location ?: return false
        val api = BukkitHuskClaimsAPI.getInstance()
        val position = api.getPosition(location)

        val claimOptional = api.getClaimAt(position)
        if (!claimOptional.isPresent) return false

        val claim = claimOptional.get()
        val isOwner = claim.owner.map { it == player.uniqueId }.orElse(false)
        return isOwner || claim.trustedUsers.containsKey(player.uniqueId)
    }
}
