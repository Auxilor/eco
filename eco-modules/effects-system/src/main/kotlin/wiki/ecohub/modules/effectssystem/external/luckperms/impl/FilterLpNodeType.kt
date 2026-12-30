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
 * Matches when the LuckPerms node in the trigger is one of the given types.
 *
 * Registered as the `lp_node_type` filter. Reads the `lp_node_type` key as the filter value.
 */
object FilterLpNodeType : Filter<NoCompileData, Collection<String>>("lp_node_type") {
    override val description = "Matches when the LuckPerms node in the trigger is one of the given types."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Valid types are PERMISSION, REGEX_PERMISSION, INHERITANCE, PREFIX, SUFFIX, META, WEIGHT and DISPLAY_NAME.",
        "Fails when the trigger has no LuckPerms node attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val node = event.mutatedNode ?: return false

        return value.containsIgnoreCase(node.type.name())
    }
}
