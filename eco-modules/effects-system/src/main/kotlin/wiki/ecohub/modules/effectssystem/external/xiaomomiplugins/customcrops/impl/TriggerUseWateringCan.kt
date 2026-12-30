package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.WateringCanWaterPotEvent
import net.momirealms.customcrops.api.event.WateringCanWaterSprinklerEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `use_watering_can`.
 *
 * Fires when the player uses a CustomCrops watering can.
 */
object TriggerUseWateringCan : Trigger("use_watering_can") {
    override val description = "Fires when the player uses a CustomCrops watering can."

    override val categories = setOf("world", "interaction")

    override val additionalInfo = listOf("Requires CustomCrops (xiaomomi) to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location that was watered."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [WateringCanWaterSprinklerEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: WateringCanWaterSprinklerEvent) {
        val player = event.player
        val location = event.location()

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location
            )
        )
    }

    /**
     * Dispatches this trigger from [WateringCanWaterPotEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: WateringCanWaterPotEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
            )
        )
    }
}
