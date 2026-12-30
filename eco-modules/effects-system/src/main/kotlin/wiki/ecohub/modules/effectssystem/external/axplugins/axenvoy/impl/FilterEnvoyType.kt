package wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy.impl

import com.artillexstudios.axenvoy.event.EnvoyCrateCollectEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `envoy_type`.
 *
 * Matches when the collected envoy crate type matches one of the given names.
 * Reads the `envoy_type` filter value.
 */
object FilterEnvoyType : Filter<NoCompileData, Collection<String>>("envoy_type") {
    override val description = "Matches when the collected envoy crate type matches one of the given names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not an AxEnvoy crate collect event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? EnvoyCrateCollectEvent ?: return true
        val crateType = event.crate?.handle?.name ?: return true

        return value.contains(crateType)
    }
}
