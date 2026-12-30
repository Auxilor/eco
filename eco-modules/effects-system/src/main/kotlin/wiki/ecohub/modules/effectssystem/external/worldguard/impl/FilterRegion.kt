package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Filter `region`.
 *
 * Matches when the event occurs in one of the given WorldGuard region IDs.
 * Reads the `region` filter value.
 */
object FilterRegion : Filter<NoCompileData, List<String>>("region") {
    override val description = "Matches when the event occurs in one of the given WorldGuard region IDs."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a region event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: List<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? RegionEvent ?: return true

        return value.containsIgnoreCase(event.region)
    }
}
