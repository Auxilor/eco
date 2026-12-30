package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.plotPlayer
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player owns more than the specified number of PlotSquared plots.
 *
 * Registered as the `ps_plot_count_above` condition. Reads `amount`.
 */
object ConditionPsPlotCountAbove : Condition<NoCompileData>("ps_plot_count_above") {
    override val description = "Passes when the player owns more than the specified number of PlotSquared plots."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the PlotSquared plugin.",
        "Counts plots the same way PlotSquared does for the plot limit."
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The number of plots the player must have more than.",
            type = ArgType.EXPRESSION,
            example = "3"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val plotPlayer = player.plotPlayer ?: return false

        return plotPlayer.plotCount > config.getIntFromExpression("amount", player)
    }
}
