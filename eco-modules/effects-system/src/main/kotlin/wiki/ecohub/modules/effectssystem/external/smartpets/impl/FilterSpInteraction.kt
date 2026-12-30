package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetInteractEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the SmartPets interaction is one of the given types.
 *
 * Registered as the `sp_interaction` filter. Reads the `sp_interaction` key as the filter value.
 */
object FilterSpInteraction : Filter<NoCompileData, Collection<String>>("sp_interaction") {
    override val description = "Matches when the SmartPets interaction is one of the given types."
    override val categories = setOf("pets")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a matching SmartPets event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? PetInteractEvent ?: return true

        return value.containsIgnoreCase(event.type.name)
    }
}
