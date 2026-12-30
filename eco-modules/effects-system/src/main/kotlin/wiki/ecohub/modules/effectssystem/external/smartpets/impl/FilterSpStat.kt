package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetStatChangeEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the SmartPets stat that changed is one of the given stats.
 *
 * Registered as the `sp_stat` filter. Reads the `sp_stat` key as the filter value.
 */
object FilterSpStat : Filter<NoCompileData, Collection<String>>("sp_stat") {
    override val description = "Matches when the SmartPets stat that changed is one of the given stats."
    override val categories = setOf("pets")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a matching SmartPets event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? PetStatChangeEvent ?: return true

        return value.containsIgnoreCase(event.stat.name)
    }
}
