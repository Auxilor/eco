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
 * Passes when the player is a member of a HuskTowns town.
 *
 * Registered as the `has_town` condition.
 */
object ConditionHasTown : Condition<NoCompileData>("has_town") {
    override val description = "Passes when the player is a member of a HuskTowns town."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the HuskTowns plugin.")

    override fun isMet(dispatcher: Dispatcher<*>, config: Config, holder: ProvidedHolder, compileData: NoCompileData): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        return BukkitHuskTownsAPI.getInstance().getUserTown(player).isPresent
    }
}
