package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the victim's name is in the given list.
 *
 * Registered as the `victim_name` filter; its value is read from the `victim_name` key.
 */
object FilterVictimName : Filter<NoCompileData, Collection<String>>("victim_name") {
    override val description = "Matches when the victim's name is in the given list."
    override val categories = setOf("entity")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return true

        return value.containsIgnoreCase(victim.name)
    }
}
