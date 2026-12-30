package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.plotPlayer
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has not reached their PlotSquared plot limit.
 *
 * Registered as the `ps_can_claim_plot` condition.
 */
object ConditionPsCanClaimPlot : Condition<NoCompileData>("ps_can_claim_plot") {
    override val description = "Passes when the player has not reached their PlotSquared plot limit."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the PlotSquared plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val plotPlayer = dispatcher.get<Player>()?.plotPlayer ?: return false

        return plotPlayer.plotCount < plotPlayer.allowedPlots
    }
}
