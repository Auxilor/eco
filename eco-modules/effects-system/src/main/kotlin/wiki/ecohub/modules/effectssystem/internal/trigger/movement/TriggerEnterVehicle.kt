package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.vehicle.VehicleEnterEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `enter_vehicle`, which fires when the player enters a vehicle.
 */
object TriggerEnterVehicle : Trigger("enter_vehicle") {
    override val description = "Fires when the player enters a vehicle."

    override val categories = setOf("interaction", "movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The vehicle, if it is a living entity.",
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [VehicleEnterEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: VehicleEnterEvent) {
        val player = event.entered as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = event.vehicle as? LivingEntity,
                location = player.location,
                event = event
            )
        )
    }
}
