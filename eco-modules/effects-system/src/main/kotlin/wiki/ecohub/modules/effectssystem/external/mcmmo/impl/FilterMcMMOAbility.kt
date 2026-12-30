package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.events.skills.abilities.McMMOPlayerAbilityEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `mcmmo_ability`.
 *
 * Matches when the McMMO ability involved in the event matches one of the given ability names.
 * Reads the `mcmmo_ability` filter value.
 */
object FilterMcMMOAbility : Filter<NoCompileData, Collection<String>>("mcmmo_ability") {
    override val description = "Matches when the McMMO ability involved in the event matches one of the given ability names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a McMMO ability event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? McMMOPlayerAbilityEvent ?: return true

        return value.contains(event.ability.name)
    }
}
