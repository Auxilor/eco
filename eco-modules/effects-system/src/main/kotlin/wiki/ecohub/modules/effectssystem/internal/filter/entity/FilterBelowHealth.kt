package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim's current health is at or below the given value.
 *
 * Registered as the `below_health` filter; its value is read from the `below_health` key.
 */
object FilterBelowHealth : Filter<NoCompileData, Double>("below_health") {
    override val description = "Matches when the victim's current health is at or below the given value."
    override val categories = setOf("entity", "combat")
    override val valueType = ArgType.DOUBLE
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Double = config.getDoubleFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Double, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true

        return entity.health <= value
    }
}
