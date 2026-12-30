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
 * Matches when the LuckPerms node in the trigger is negated.
 *
 * Registered as the `lp_is_negated` filter. Reads the `lp_is_negated` key as the filter value.
 */
object FilterLpIsNegated : Filter<NoCompileData, Boolean>("lp_is_negated") {
    override val description = "Matches when the LuckPerms node in the trigger is negated."
    override val categories = setOf("permission")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "A negated node is one set to false, explicitly denying a permission.",
        "Fails when the trigger has no LuckPerms node attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val node = event.mutatedNode ?: return false

        return node.isNegated == value
    }
}
