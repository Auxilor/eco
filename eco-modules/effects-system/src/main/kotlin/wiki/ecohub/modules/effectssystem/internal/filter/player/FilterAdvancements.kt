package wiki.ecohub.modules.effectssystem.internal.filter.player

import org.bukkit.event.player.PlayerAdvancementDoneEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the advancement completed matches one of the given advancement keys.
 *
 * Registered as the `advancements` filter; its value is read from the `advancements` key.
 */
object FilterAdvancements : Filter<NoCompileData, Collection<String>>("advancements") {
    override val description = "Matches when the advancement completed matches one of the given advancement keys."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not an advancement event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? PlayerAdvancementDoneEvent ?: return true

        return value.containsIgnoreCase(event.advancement.key.toString())
    }
}
