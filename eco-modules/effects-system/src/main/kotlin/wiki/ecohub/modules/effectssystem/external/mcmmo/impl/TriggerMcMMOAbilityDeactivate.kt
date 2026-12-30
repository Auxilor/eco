package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.events.skills.abilities.McMMOPlayerAbilityDeactivateEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `mcmmo_ability_deactivate`.
 *
 * Fires when the player deactivates a McMMO ability.
 */
object TriggerMcMMOAbilityDeactivate : Trigger("mcmmo_ability_deactivate") {
    override val description = "Fires when the player deactivates a McMMO ability."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires McMMO to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [McMMOPlayerAbilityDeactivateEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: McMMOPlayerAbilityDeactivateEvent) {
        val player = event.player
        val location = event.player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = location,
                event = event
            )
        )

    }
}
