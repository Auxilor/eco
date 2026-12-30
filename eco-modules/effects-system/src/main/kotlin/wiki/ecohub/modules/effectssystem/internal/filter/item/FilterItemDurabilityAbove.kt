package wiki.ecohub.modules.effectssystem.internal.filter.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.durabilityDamage
import wiki.ecohub.game.item.maxDamageFor
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the held item's remaining durability is at or above the given amount.
 *
 * Registered as the `item_durability_above` filter; its value is read from the `item_durability_above` key.
 */
object FilterItemDurabilityAbove : Filter<NoCompileData, Int>("item_durability_above") {
    override val description = "Matches when the held item's remaining durability is at or above the given amount."
    override val categories = setOf("inventory")
    override val valueType = ArgType.INT
    override val additionalInfo = listOf("Passes automatically when no item is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Int = config.getIntFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Int, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return true
        val meta = item

        return meta.maxDamageFor(item) - meta.durabilityDamage >= value
    }
}
