package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerAdvancementDoneEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `complete_advancement`, which fires when the player completes an advancement.
 */
object TriggerCompleteAdvancement : Trigger("complete_advancement") {
    override val description = "Fires when the player completes an advancement."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Does not fire for recipe unlocks."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location when the advancement was completed.",
        TriggerParameter.TEXT to "The namespaced key of the completed advancement."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerAdvancementDoneEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerAdvancementDoneEvent) {
        if (event.advancement.key.key.startsWith("recipes/")) {
            return
        }

        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.player.location,
                event = event,
                text = event.advancement.key.key
            )
        )
    }
}
