package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import com.Zrips.CMI.Modules.Statistics.StatsManager.CMIStatistic
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when a CMI statistic of the player is above a specified amount.
 *
 * Registered as the `cmi_statistic_above` condition. Reads `statistic` and `amount`.
 */
object ConditionCmiStatisticAbove : Condition<NoCompileData>("cmi_statistic_above") {
    override val description = "Passes when a CMI statistic of the player is above a specified amount."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val arguments = arguments {
        require(
            name = "statistic",
            message = "You must specify a valid CMI statistic!",
            getter = Config::getString
        ) { name ->
            lookup(name) != null
        }
        describe(
            "statistic",
            description = "The CMI statistic to read.",
            type = ArgType.STRING,
            enumClass = CMIStatistic::class
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The value the statistic must exceed. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    private fun lookup(name: String?): CMIStatistic? =
        CMIStatistic.values().firstOrNull { it.name.equals(name, ignoreCase = true) }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false
        val statistic = lookup(config.getString("statistic")) ?: return false

        return user.getStatistic(statistic) > config.getDoubleFromExpression("amount", player)
    }
}
