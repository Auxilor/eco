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
 * Passes when the player is standing inside any HuskTowns claim.
 *
 * Registered as the `in_any_claim` condition.
 */
object ConditionInAnyClaim : Condition<NoCompileData>("in_any_claim") {
    override val description = "Passes when the player is standing inside any HuskTowns claim."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the HuskTowns plugin.")

    override fun isMet(dispatcher: Dispatcher<*>, config: Config, holder: ProvidedHolder, compileData: NoCompileData): Boolean {
        dispatcher.get<Player>() ?: return false
        val location = dispatcher.location ?: return false
        return BukkitHuskTownsAPI.getInstance().getClaimAt(location).isPresent
    }
}
