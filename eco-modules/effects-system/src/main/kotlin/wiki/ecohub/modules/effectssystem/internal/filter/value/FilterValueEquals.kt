package wiki.ecohub.modules.effectssystem.internal.filter.value

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.absoluteValue

private const val EPSILON = 0.0000001

/**
 * Matches when the trigger value equals the given amount.
 *
 * Registered as the `value_equals` filter; its value is read from the `value_equals` key.
 */
object FilterValueEquals : Filter<NoCompileData, Double>("value_equals") {
    override val description = "Matches when the trigger value equals the given amount."
    override val categories = setOf("value")
    override val valueType = ArgType.DOUBLE

    override fun getValue(config: Config, data: TriggerData?, key: String): Double = config.getDoubleFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Double, compileData: NoCompileData): Boolean = (data.value - value).absoluteValue < EPSILON
}
