package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim's current health percentage is at or above the given value.
 *
 * Registered as the `above_health_percent` filter; its value is read from the `above_health_percent` key.
 */
object FilterAboveHealthPercent : Filter<NoCompileData, Double>("above_health_percent") {
    override val description = "Matches when the victim's current health percentage is at or above the given value."
    override val categories = setOf("entity", "combat")
    override val valueType = ArgType.DOUBLE
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Double = config.getDoubleFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Double, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true
        val maxHealth = entity.getAttributeValue("minecraft:max_health") ?: 20.0
        val percent = entity.health / maxHealth * 100

        return percent >= value
    }
}
