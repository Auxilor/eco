package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerWarpEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the player used one of the given CMI warps.
 *
 * Registered as the `cmi_warp` filter. Reads the `cmi_warp` key as the filter value.
 */
object FilterCmiWarp : Filter<NoCompileData, List<String>>("cmi_warp") {
    override val description = "Matches when the player used one of the given CMI warps."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Passes automatically when the event is not a CMI warp event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: List<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? CMIPlayerWarpEvent ?: return true

        return value.containsIgnoreCase(event.warp?.name ?: return false)
    }
}
