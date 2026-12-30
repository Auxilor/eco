package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerItemsSellEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the items were sold through one of the given CMI sell types.
 *
 * Registered as the `cmi_sell_type` filter. Reads the `cmi_sell_type` key as the filter value.
 */
object FilterCmiSellType : Filter<NoCompileData, List<String>>("cmi_sell_type") {
    override val description = "Matches when the items were sold through one of the given CMI sell types."
    override val categories = setOf("economy", "player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Passes automatically when the event is not a CMI item sell event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: List<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? CMIPlayerItemsSellEvent ?: return true

        return value.containsIgnoreCase(event.sellType?.name ?: return false)
    }
}
