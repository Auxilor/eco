package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.messaging.CustomMessageReceiveEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when a custom LuckPerms message was sent on one of the given channels.
 *
 * Registered as the `lp_channel` filter. Reads the `lp_channel` key as the filter value.
 */
object FilterLpChannel : Filter<NoCompileData, Collection<String>>("lp_channel") {
    override val description = "Matches when a custom LuckPerms message was sent on one of the given channels."
    override val categories = setOf("permission", "meta")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Only applies to the lp_custom_message trigger.",
        "Fails when the trigger is not a custom message."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<CustomMessageReceiveEvent>() ?: return false

        return value.containsIgnoreCase(event.channelId)
    }
}
