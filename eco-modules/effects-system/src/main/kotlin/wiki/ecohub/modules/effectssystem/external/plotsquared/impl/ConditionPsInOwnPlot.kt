package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.currentPlot
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing inside a PlotSquared plot they own.
 *
 * Registered as the `ps_in_own_plot` condition.
 */
object ConditionPsInOwnPlot : Condition<NoCompileData>("ps_in_own_plot") {
    override val description = "Passes when the player is standing inside a PlotSquared plot they own."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the PlotSquared plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.currentPlot?.isOwner(player.uniqueId) == true
    }
}
