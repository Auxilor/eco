package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.api.BukkitHuskTownsAPI
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing inside a HuskTowns claim owned by their town.
 *
 * Registered as the `in_own_claim` condition.
 */
object ConditionInOwnClaim : Condition<NoCompileData>("in_own_claim") {
    override val description = "Passes when the player is standing inside a HuskTowns claim owned by their town."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the HuskTowns plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val location = dispatcher.location ?: return false
        val position = BukkitHuskTownsAPI.getInstance().getPosition(location)

        val claimAtLocation = BukkitHuskTownsAPI.getInstance().getClaimAt(position)
        if (!claimAtLocation.isPresent) {
            return false
        }

        val playerTown = BukkitHuskTownsAPI.getInstance().getUserTown(player)
        if (!playerTown.isPresent) {
            return false
        }

        return claimAtLocation.get().town == playerTown.get().town
    }
}
