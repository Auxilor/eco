package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.impl

import net.momirealms.customfishing.api.event.FishingResultEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `catch_fish_fail`.
 *
 * Fires when the player fails a fishing attempt in CustomFishing.
 */
object TriggerCatchFishFail : Trigger("catch_fish_fail") {
    override val description = "Fires when the player fails a fishing attempt in CustomFishing."

    override val categories = setOf("fishing")

    override val additionalInfo = listOf("Requires CustomFishing (xiaomomi) to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The result type of the failed fishing attempt."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [FishingResultEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FishingResultEvent) {
        val player = event.player
        val result = event.result ?: return

        if (result != FishingResultEvent.Result.FAILURE) return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = result.name
            )
        )
    }
}
