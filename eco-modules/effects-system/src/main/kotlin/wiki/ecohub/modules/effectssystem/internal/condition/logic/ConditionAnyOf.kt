package wiki.ecohub.modules.effectssystem.internal.condition.logic

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Passes when at least one of the listed conditions is met.
 *
 * Registered as the `any_of` condition. Reads `conditions`.
 */
object ConditionAnyOf : Condition<ConditionList>("any_of") {
    override val description = "Passes when at least one of the listed conditions is met."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "conditions",
            message = "You must specify the conditions that can be met!",
            description = "List of conditions — passes when any one is met.",
            type = ArgType.CONDITION_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: ConditionList
    ): Boolean = compileData.any { it.isMet(dispatcher, holder) }

    override fun makeCompileData(config: Config, context: ViolationContext): ConditionList = Conditions.compile(config.getSubsections("conditions"), context.with("any_of conditions"))
}
