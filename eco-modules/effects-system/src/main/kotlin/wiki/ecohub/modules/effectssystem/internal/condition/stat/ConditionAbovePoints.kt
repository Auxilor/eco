package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player's points of the given type are at or above the minimum.
 *
 * Registered as the `above_points` condition. Reads `type` and `amount`.
 */
object ConditionAbovePoints : Condition<NoCompileData>("above_points") {
    override val description = "Passes when the player's points of the given type are at or above the minimum."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The points type identifier.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the minimum amount of points!",
            description = "The minimum number of points required.",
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
        val player = dispatcher.get<Player>() ?: return false

        return player.points[config.getString("type")] >= config.getDoubleFromExpression("amount", player)
    }
}
