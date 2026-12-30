package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.SmartPetEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the unique ID of the SmartPets pet in the event is one of the given IDs.
 *
 * Registered as the `sp_pet_id` filter. Reads the `sp_pet_id` key as the filter value.
 */
object FilterSpPetId : Filter<NoCompileData, Collection<String>>("sp_pet_id") {
    override val description = "Matches when the unique ID of the SmartPets pet in the event is one of the given IDs."
    override val categories = setOf("pets")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a matching SmartPets event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? SmartPetEvent ?: return true

        return value.containsIgnoreCase(event.pet.uniqueId)
    }
}
