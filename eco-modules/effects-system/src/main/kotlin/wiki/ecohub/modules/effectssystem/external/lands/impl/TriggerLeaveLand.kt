package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.PlayerLeaveLandEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player leaves a Lands land membership.
 *
 * Registered as the `leave_land` trigger.
 */
object TriggerLeaveLand : Trigger("leave_land") {
    override val description = "Fires when the player leaves a Lands land membership."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The name of the land."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PlayerLeaveLandEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerLeaveLandEvent) {
        val leavingPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(leavingPlayer.uid) ?: return
        val location = player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location,
                text = event.land.name
            )
        )
    }
}
