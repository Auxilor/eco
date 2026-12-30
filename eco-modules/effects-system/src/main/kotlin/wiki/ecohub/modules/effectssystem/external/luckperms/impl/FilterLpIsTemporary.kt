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
 * Matches when the LuckPerms node in the trigger is temporary.
 *
 * Registered as the `lp_is_temporary` filter. Reads the `lp_is_temporary` key as the filter value.
 */
object FilterLpIsTemporary : Filter<NoCompileData, Boolean>("lp_is_temporary") {
    override val description = "Matches when the LuckPerms node in the trigger is temporary."
    override val categories = setOf("permission")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Fails when the trigger has no LuckPerms node attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val node = event.mutatedNode ?: return false

        return node.hasExpiry() == value
    }
}
