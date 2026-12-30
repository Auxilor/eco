package wiki.ecohub.modules.effectssystem.internal.filter.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.durabilityDamage
import wiki.ecohub.game.item.maxDamageFor
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

private const val PERCENT = 100.0

/**
 * Matches when the held item's remaining durability percentage is at or below the given value.
 *
 * Registered as the `item_durability_below_percent` filter; its value is read from the `item_durability_below_percent` key.
 */
object FilterItemDurabilityBelowPercent : Filter<NoCompileData, Double>("item_durability_below_percent") {
    override val description = "Matches when the held item's remaining durability percentage is at or below the given value."
    override val categories = setOf("inventory")
    override val valueType = ArgType.DOUBLE
    override val additionalInfo = listOf("Passes automatically when no item is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Double = config.getDoubleFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Double, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return true
        val meta = item
        val maxDamage = meta.maxDamageFor(item)
        if (maxDamage <= 0) return true

        return (maxDamage - meta.durabilityDamage).toDouble() / maxDamage <= value / PERCENT
    }
}
