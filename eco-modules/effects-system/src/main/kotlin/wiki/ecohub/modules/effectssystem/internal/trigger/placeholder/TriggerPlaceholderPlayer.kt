package wiki.ecohub.modules.effectssystem.internal.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder

/**
 * Placeholders `%player%` and `%player_uuid%`: the player's name and UUID.
 */
object TriggerPlaceholderPlayer : TriggerPlaceholder("player") {
    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        val player = data.player ?: return emptyList()

        return listOf(
            NamedValue(
                identifier = "player",
                value = player.name
            ),
            NamedValue(
                "player_uuid",
                player.uniqueId
            )
        )
    }
}
