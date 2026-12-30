package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.CropPlantEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `plant_custom_crop`.
 *
 * Fires when the player plants a CustomCrops crop.
 */
object TriggerPlantCustomCrop : Trigger("plant_custom_crop") {
    override val description = "Fires when the player plants a CustomCrops crop."

    override val categories = setOf("world")

    override val additionalInfo = listOf("Requires CustomCrops (xiaomomi) to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location where the crop was planted.",
        TriggerParameter.TEXT to "The ID of the planted crop."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [CropPlantEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CropPlantEvent) {
        val player = event.player
        val location = event.location()
        val crop = event.cropConfig().id() ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = crop,
                location = location
            )
        )
    }
}
