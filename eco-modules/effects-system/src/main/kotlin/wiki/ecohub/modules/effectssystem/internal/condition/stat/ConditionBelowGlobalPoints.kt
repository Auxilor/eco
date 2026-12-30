package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.price.globalPoints
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the global points of the given type are below the specified amount.
 *
 * Registered as the `below_global_points` condition. Reads `type` and `amount`.
 */
object ConditionBelowGlobalPoints : Condition<NoCompileData>("below_global_points") {
    override val description = "Passes when the global points of the given type are below the specified amount."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The global points type identifier.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the maximum amount of points!",
            description = "The global points threshold; the value must be below this amount.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        return globalPoints[config.getString("type")] <
                config.getDoubleFromExpression("amount", dispatcher.get<Player>())
    }
}
