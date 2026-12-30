package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetInteractEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the SmartPets interaction was (or was not) a GREAT_SUCCESS or SUCCESS.
 *
 * Registered as the `sp_interaction_positive` filter. Reads the `sp_interaction_positive` key as the filter value.
 */
object FilterSpInteractionPositive : Filter<NoCompileData, Boolean>("sp_interaction_positive") {
    override val description = "Matches when the SmartPets interaction was (or was not) a GREAT_SUCCESS or SUCCESS."
    override val categories = setOf("pets")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when the event is not a SmartPets interaction.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val event = data.event as? PetInteractEvent ?: return true

        return value == event.result.isPositive
    }
}
