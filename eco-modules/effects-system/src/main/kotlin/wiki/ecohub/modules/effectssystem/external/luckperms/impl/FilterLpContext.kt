package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.modules.effectssystem.external.luckperms.mutatedNode
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the LuckPerms node in the trigger was set in one of the given contexts.
 *
 * Registered as the `lp_context` filter. Reads the `lp_context` key as the filter value.
 */
object FilterLpContext : Filter<NoCompileData, Collection<String>>("lp_context") {
    override val description = "Matches when the LuckPerms node in the trigger was set in one of the given contexts."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Contexts are written as key=value entries, for example server=survival.",
        "Fails when the trigger has no LuckPerms node attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val contexts = event.mutatedNode?.contexts ?: return false

        return value.any { element ->
            val split = element.split("=", limit = 2)

            if (split.size != 2) {
                false
            } else {
                contexts.contains(split[0].trim(), split[1].trim())
            }
        }
    }
}
