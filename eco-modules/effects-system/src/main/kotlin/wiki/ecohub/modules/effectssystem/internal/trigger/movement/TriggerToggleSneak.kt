package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerToggleSneakEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `toggle_sneak`, which fires when the player toggles sneaking.
 */
object TriggerToggleSneak : Trigger("toggle_sneak") {
    override val description = "Fires when the player toggles sneaking."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VELOCITY to "The player's velocity at the time of the toggle."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VELOCITY
    )

    /**
     * Dispatches this trigger from [PlayerToggleSneakEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerToggleSneakEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                velocity = player.velocity
            )
        )
    }
}
