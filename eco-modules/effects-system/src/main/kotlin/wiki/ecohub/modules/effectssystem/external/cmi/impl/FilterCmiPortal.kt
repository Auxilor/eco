package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPortalUseEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the player used one of the given CMI portals.
 *
 * Registered as the `cmi_portal` filter. Reads the `cmi_portal` key as the filter value.
 */
object FilterCmiPortal : Filter<NoCompileData, List<String>>("cmi_portal") {
    override val description = "Matches when the player used one of the given CMI portals."
    override val categories = setOf("player", "world")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Passes automatically when the event is not a CMI portal event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: List<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? CMIPortalUseEvent ?: return true

        return value.containsIgnoreCase(event.portal?.name ?: return false)
    }
}
