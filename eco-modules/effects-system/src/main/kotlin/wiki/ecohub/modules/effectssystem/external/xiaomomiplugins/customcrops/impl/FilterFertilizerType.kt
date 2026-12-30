package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.FertilizerUseEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `fertilizer_type`.
 *
 * Matches when the fertilizer used matches one of the given fertilizer IDs.
 * Reads the `fertilizer_type` filter value.
 */
object FilterFertilizerType : Filter<NoCompileData, Collection<String>>("fertilizer_type") {
    override val description = "Matches when the fertilizer used matches one of the given fertilizer IDs."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a CustomCrops fertilizer event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? FertilizerUseEvent ?: return true

        return value.contains(event.fertilizer().id())
    }
}
