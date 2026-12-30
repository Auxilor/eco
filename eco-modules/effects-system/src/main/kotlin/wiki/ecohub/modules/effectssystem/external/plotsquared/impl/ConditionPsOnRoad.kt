package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.currentPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.plotArea
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing on a PlotSquared road.
 *
 * Registered as the `ps_on_road` condition.
 */
object ConditionPsOnRoad : Condition<NoCompileData>("ps_on_road") {
    override val description = "Passes when the player is standing on a PlotSquared road."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the PlotSquared plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.plotArea != null && player.currentPlot == null
    }
}
