package wiki.ecohub.modules.effectssystem.internal.condition.logic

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
 * Passes when the given mathematical expression evaluates to 1.
 *
 * Registered as the `is_expression_true` condition. Reads `expression`.
 */
object ConditionIsExpressionTrue : Condition<NoCompileData>("is_expression_true") {
    override val description = "Passes when the given mathematical expression evaluates to 1."

    override val categories = setOf("meta")

    override val additionalInfo = listOf(
        "The expression must evaluate to exactly 1.0 to pass — any other value (including 0) fails."
    )

    override val arguments = arguments {
        require(
            name = "expression",
            message = "You must specify the expression!",
            description = "A mathematical expression or placeholder that must evaluate to 1 for the condition to pass.",
            type = ArgType.EXPRESSION,
            example = "%player_level% >= 10"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>()

        return config.getDoubleFromExpression("expression", player) == 1.0
    }
}
