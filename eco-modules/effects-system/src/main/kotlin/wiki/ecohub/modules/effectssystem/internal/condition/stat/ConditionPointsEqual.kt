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
 * Passes when the player's points of the specified type exactly equal the given amount.
 *
 * Registered as the `points_equal` condition. Reads `type` and `amount`.
 */
object ConditionPointsEqual : Condition<NoCompileData>("points_equal") {
    override val description = "Passes when the player's points of the specified type exactly equal the given amount."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The points type identifier to check.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of points!",
            description = "The exact points amount the player must have.",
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
        val type = config.getString("type")
        val amount = config.getDoubleFromExpression("amount", player)

        return player.points[type] == amount
    }
}
