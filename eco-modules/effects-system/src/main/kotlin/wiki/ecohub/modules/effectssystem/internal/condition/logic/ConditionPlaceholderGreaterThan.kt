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
import wiki.ecohub.ui.placeholder.placeholderContext

/**
 * Passes when the resolved placeholder value is numerically greater than or equal to the specified value.
 *
 * Registered as the `placeholder_greater_than` condition. Reads `placeholder` and `value`.
 */
object ConditionPlaceholderGreaterThan : Condition<NoCompileData>("placeholder_greater_than") {
    override val description = "Passes when the resolved placeholder value is numerically greater than or equal to the specified value."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "placeholder",
            message = "You must specify the placeholder!",
            description = "The placeholder string to resolve and evaluate as a number.",
            type = ArgType.STRING,
            example = "%player_level%"
        )
        require(
            name = "value",
            message = "You must specify the value!",
            description = "The minimum numeric threshold the placeholder must meet or exceed.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>()

        return config.getDoubleFromExpression("placeholder", placeholderContext(player = player)) >=
                config.getDoubleFromExpression("value", placeholderContext(player = player))
    }
}
