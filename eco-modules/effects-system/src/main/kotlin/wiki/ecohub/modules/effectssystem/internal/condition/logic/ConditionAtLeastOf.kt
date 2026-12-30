package wiki.ecohub.modules.effectssystem.internal.condition.logic

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when at least the specified number of the listed conditions are met.
 *
 * Registered as the `at_least_of` condition. Reads `conditions` and `amount`.
 */
object ConditionAtLeastOf : Condition<ConditionList>("at_least_of") {
    override val description = "Passes when at least the specified number of the listed conditions are met."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "conditions",
            message = "You must specify the conditions that can be met!",
            description = "List of conditions to evaluate.",
            type = ArgType.CONDITION_LIST
        )
        require(
            name = "amount",
            message = "You must specify the minimum amount of conditions to meet!",
            description = "The minimum number of conditions that must pass.",
            type = ArgType.INT
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: ConditionList
    ): Boolean {
        return compileData.count { it.isMet(dispatcher, holder) } >=
                config.getIntFromExpression("amount", dispatcher.get<Player>())
    }

    override fun makeCompileData(config: Config, context: ViolationContext): ConditionList {
        return Conditions.compile(
            config.getSubsections("conditions"),
            context.with("at_least_of conditions")
        )
    }
}
