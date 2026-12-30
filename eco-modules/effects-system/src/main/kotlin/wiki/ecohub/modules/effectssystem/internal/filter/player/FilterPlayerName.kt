package wiki.ecohub.modules.effectssystem.internal.filter.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the player's name is in the given list.
 *
 * Registered as the `player_name` filter; its value is read from the `player_name` key.
 */
object FilterPlayerName : Filter<NoCompileData, Collection<String>>("player_name") {
    override val description = "Matches when the player's name is in the given list."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when no player is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val player = data.player ?: return true
        return value.containsIgnoreCase(player.name)
    }
}
