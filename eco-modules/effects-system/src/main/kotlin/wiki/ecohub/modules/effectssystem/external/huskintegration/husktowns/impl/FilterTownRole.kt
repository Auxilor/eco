package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.events.MemberRoleChangeEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the player's new HuskTowns town role matches one of the given role names.
 *
 * Registered as the `town_role` filter. Reads the `town_role` key as the filter value.
 */
object FilterTownRole : Filter<NoCompileData, Collection<String>>("town_role") {
    override val description = "Matches when the player's new HuskTowns town role matches one of the given role names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a HuskTowns role change event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? MemberRoleChangeEvent ?: return true

        return value.containsIgnoreCase(event.newRole.name)
    }
}
