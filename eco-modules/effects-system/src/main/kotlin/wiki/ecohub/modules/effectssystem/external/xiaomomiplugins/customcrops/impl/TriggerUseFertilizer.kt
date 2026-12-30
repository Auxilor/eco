package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.FertilizerUseEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `use_fertilizer`.
 *
 * Fires when the player uses a CustomCrops fertilizer on a crop.
 */
object TriggerUseFertilizer : Trigger("use_fertilizer") {
    override val description = "Fires when the player uses a CustomCrops fertilizer on a crop."

    override val categories = setOf("world", "interaction")

    override val additionalInfo = listOf("Requires CustomCrops (xiaomomi) to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the crop.",
        TriggerParameter.TEXT to "The ID of the fertilizer used."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [FertilizerUseEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FertilizerUseEvent) {
        val player = event.player
        val location = event.location()
        val fertilizer = event.fertilizer().id() ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = fertilizer,
                location = location
            )
        )
    }
}
