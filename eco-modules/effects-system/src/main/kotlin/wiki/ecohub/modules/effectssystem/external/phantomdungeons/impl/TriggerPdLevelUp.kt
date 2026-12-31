package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import me.fergs.phantomdungeons.events.PlayerLevelUpEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.dispatchFor
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `pd_level_up`.
 *
 * Fires when the player levels up in a PhantomDungeons progression.
 */
object TriggerPdLevelUp : Trigger("pd_level_up") {
    override val description = "Fires when the player levels up in a PhantomDungeons progression."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The new level.",
        TriggerParameter.ALT_VALUE to "The amount of levels gained.",
        TriggerParameter.TEXT to "The ID of the progression."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerLevelUpEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerLevelUpEvent) {
        dispatchFor(
            player = event.player,
            value = event.newLevel.toDouble(),
            altValue = event.levelsGained.toDouble(),
            text = event.progressionId
        )
    }
}
