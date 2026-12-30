package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetInteractEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the result of the SmartPets interaction is one of the given results.
 *
 * Registered as the `sp_interaction_result` filter. Reads the `sp_interaction_result` key as the filter value.
 */
object FilterSpInteractionResult : Filter<NoCompileData, Collection<String>>("sp_interaction_result") {
    override val description = "Matches when the result of the SmartPets interaction is one of the given results."
    override val categories = setOf("pets")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a matching SmartPets event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? PetInteractEvent ?: return true

        return value.containsIgnoreCase(event.result.name)
    }
}
