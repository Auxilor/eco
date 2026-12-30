package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.modules.effectssystem.external.luckperms.mutatedNode
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the LuckPerms node key in the trigger is one of the given keys.
 *
 * Registered as the `lp_permission` filter. Reads the `lp_permission` key as the filter value.
 */
object FilterLpPermission : Filter<NoCompileData, Collection<String>>("lp_permission") {
    override val description = "Matches when the LuckPerms node key in the trigger is one of the given keys."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Matches against raw node keys, so a group node is group.vip rather than vip.",
        "Fails when the trigger has no LuckPerms node attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val node = event.mutatedNode ?: return false

        return value.containsIgnoreCase(node.key)
    }
}
