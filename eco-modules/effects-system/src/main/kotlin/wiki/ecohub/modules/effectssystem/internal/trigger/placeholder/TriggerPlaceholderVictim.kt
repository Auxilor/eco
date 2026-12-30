package wiki.ecohub.modules.effectssystem.internal.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder

/**
 * Placeholders `%victim_health%` and `%victim_max_health%`: the victim's health and maximum health.
 */
object TriggerPlaceholderVictim : TriggerPlaceholder("victim") {
    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        val victim = data.victim ?: return emptyList()

        return listOf(
            NamedValue(
                "victim_health",
                victim.health
            ),
            NamedValue(
                "victim_max_health",
                victim.getAttributeValue("minecraft:max_health") ?: 0.0
            )
        )
    }
}
