package wiki.ecohub.modules.effectssystem.internal.filter.value

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the given mathematical expression evaluates to a value greater than zero.
 *
 * Registered as the `is_expression_true` filter; its value is read from the `is_expression_true` key.
 */
object FilterIsExpressionTrue : Filter<Config, String>("is_expression_true") {
    override val description = "Matches when the given mathematical expression evaluates to a value greater than zero."
    override val categories = setOf("meta")
    override val valueType = ArgType.EXPRESSION

    override fun getValue(config: Config, data: TriggerData?, key: String): String = config.getString(key)

    override fun isMet(data: TriggerData, value: String, compileData: Config): Boolean = evaluateExpression(value, compileData.toPlaceholderContext(data)) > 0

    override fun makeCompileData(config: Config, context: ViolationContext, values: String): Config = config
}
