package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.modules.effectssystem.external.luckperms.groupName
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the LuckPerms group involved in the trigger is one of the given groups.
 *
 * Registered as the `lp_group` filter. Reads the `lp_group` key as the filter value.
 */
object FilterLpGroup : Filter<NoCompileData, Collection<String>>("lp_group") {
    override val description = "Matches when the LuckPerms group involved in the trigger is one of the given groups."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Fails when the trigger has no LuckPerms group attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val group = event.groupName ?: return false

        return value.containsIgnoreCase(group)
    }
}
