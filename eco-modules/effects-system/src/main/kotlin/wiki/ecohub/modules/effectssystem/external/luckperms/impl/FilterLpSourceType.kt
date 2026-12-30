package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import net.luckperms.api.event.type.Sourced
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the LuckPerms change came from one of the given sources.
 *
 * Registered as the `lp_source_type` filter. Reads the `lp_source_type` key as the filter value.
 */
object FilterLpSourceType : Filter<NoCompileData, Collection<String>>("lp_source_type") {
    override val description = "Matches when the LuckPerms change came from one of the given sources."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Valid sources are ENTITY, meaning a player or the console ran the change, and UNKNOWN, meaning the API did.",
        "Filtering for ENTITY stops effects from reacting to changes they made themselves.",
        "Fails when the trigger has no source attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val source = sourceTypeName(event) ?: return false

        return value.containsIgnoreCase(source)
    }

    private fun sourceTypeName(event: LuckPermsEvent): String? = (event as? Sourced)?.run { source.type.name }
}
