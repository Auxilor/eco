package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.vehicle.VehicleExitEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `exit_vehicle`, which fires when the player exits a vehicle.
 */
object TriggerExitVehicle : Trigger("exit_vehicle") {
    override val description = "Fires when the player exits a vehicle."

    override val categories = setOf("interaction", "movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [VehicleExitEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: VehicleExitEvent) {
        val player = event.exited as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event
            )
        )
    }
}
