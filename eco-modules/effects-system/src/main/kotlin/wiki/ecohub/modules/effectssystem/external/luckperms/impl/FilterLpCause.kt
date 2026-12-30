package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import net.luckperms.api.event.group.GroupCreateEvent
import net.luckperms.api.event.group.GroupDeleteEvent
import net.luckperms.api.event.track.TrackCreateEvent
import net.luckperms.api.event.track.TrackDeleteEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when a LuckPerms creation or deletion was caused in one of the given ways.
 *
 * Registered as the `lp_cause` filter. Reads the `lp_cause` key as the filter value.
 */
object FilterLpCause : Filter<NoCompileData, Collection<String>>("lp_cause") {
    override val description = "Matches when a LuckPerms creation or deletion was caused in one of the given ways."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Valid causes are COMMAND, WEB_EDITOR, API and INTERNAL.",
        "Fails when the trigger is not a creation or deletion."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false

        val cause = when (event) {
            is GroupCreateEvent -> event.cause.name
            is GroupDeleteEvent -> event.cause.name
            is TrackCreateEvent -> event.cause.name
            is TrackDeleteEvent -> event.cause.name
            else -> return false
        }

        return value.containsIgnoreCase(cause)
    }
}
