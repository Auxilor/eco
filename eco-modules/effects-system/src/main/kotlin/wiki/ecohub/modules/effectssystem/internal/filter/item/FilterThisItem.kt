package wiki.ecohub.modules.effectssystem.internal.filter.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the item that triggered the effect is the same item that holds this effect.
 *
 * Registered as the `this_item` filter; its value is read from the `this_item` key.
 */
object FilterThisItem : Filter<NoCompileData, Boolean>("this_item") {
    override val description = "Matches when the item that triggered the effect is the same item that holds this effect."
    override val categories = setOf("inventory", "meta")
    override val valueType = ArgType.BOOLEAN

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean = data.item == data.holder.getProvider()
}
