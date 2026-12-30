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
 * Passes when the player is standing inside a PlotSquared plot they own, are trusted on, or are a member of.
 *
 * Registered as the `ps_in_trusted_plot` condition.
 */
object ConditionPsInTrustedPlot : Condition<NoCompileData>("ps_in_trusted_plot") {
    override val description = "Passes when the player is standing inside a PlotSquared plot they own, are trusted on, or are a member of."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the PlotSquared plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.currentPlot?.isAdded(player.uniqueId) == true
    }
}
