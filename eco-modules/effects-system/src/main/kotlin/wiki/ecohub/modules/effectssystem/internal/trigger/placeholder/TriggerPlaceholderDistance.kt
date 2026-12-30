package wiki.ecohub.modules.effectssystem.internal.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder

/**
 * Placeholder `%distance%`: the distance between the player and the victim.
 */
object TriggerPlaceholderDistance : TriggerPlaceholder("distance") {
    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        val victim = data.victim ?: return emptyList()
        val player = data.player ?: return emptyList()

        return listOf(
            NamedValue(
                "distance",
                player.location.toVector().distance(victim.location.toVector())
            )
        )
    }
}
