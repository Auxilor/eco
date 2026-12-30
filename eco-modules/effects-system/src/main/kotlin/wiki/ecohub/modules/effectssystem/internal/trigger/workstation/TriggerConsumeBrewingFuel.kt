package wiki.ecohub.modules.effectssystem.internal.trigger.workstation

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `consume_brewing_fuel`, which fires when a brewing stand the player last used burns a fuel item.
 */
object TriggerConsumeBrewingFuel : Trigger("consume_brewing_fuel") {
    override val description = "Fires when a brewing stand the player last used burns a fuel item."
    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the brewing stand.",
        TriggerParameter.ITEM to "The fuel item.",
        TriggerParameter.VALUE to "The number of brews the fuel gives."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.BLOCK,
        TriggerParameter.ITEM,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger for the last user of the workstation.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.block.location,
                block = event.block,
                item = event.fuel,
                event = event,
                value = event.fuelPower.toDouble()
            )
        )
    }
}
