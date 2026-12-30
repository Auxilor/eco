package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.events.experience.McMMOPlayerExperienceEvent
import com.gmail.nossr50.events.skills.McMMOPlayerSkillEvent
import com.gmail.nossr50.events.skills.abilities.McMMOPlayerAbilityEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `skill`.
 *
 * Matches when the McMMO skill involved in the event matches one of the given skill names.
 * Reads the `skill` filter value.
 */
object FilterMcMMOSkill : Filter<NoCompileData, Collection<String>>("skill") {
    override val description = "Matches when the McMMO skill involved in the event matches one of the given skill names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a McMMO skill event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event

        if (event is McMMOPlayerSkillEvent) {
            return value.any { skillName ->
                skillName.equals(event.skill.name, ignoreCase = true)
            }
        }

        if (event is McMMOPlayerAbilityEvent) {
            return value.any { skillName ->
                skillName.equals(event.skill.name, ignoreCase = true)
            }
        }

        if (event is McMMOPlayerExperienceEvent) {
            return value.any { skillName ->
                skillName.equals(event.skill.name, ignoreCase = true)
            }
        }

        return true
    }
}
