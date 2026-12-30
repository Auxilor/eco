package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.events.experience.McMMOPlayerLevelDownEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `level_down_mcmmo`.
 *
 * Fires when the player loses a level in a McMMO skill.
 */
object TriggerLevelDownMcMMO : Trigger("level_down_mcmmo") {
    override val description = "Fires when the player loses a level in a McMMO skill."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires McMMO to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The new skill level."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [McMMOPlayerLevelDownEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: McMMOPlayerLevelDownEvent) {
        val player = event.player
        val location = event.player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = location,
                event = event,
                value = event.skillLevel.toDouble()
            )
        )
    }
}
