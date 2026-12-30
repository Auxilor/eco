@file:Suppress("DEPRECATION")

package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import org.bukkit.event.player.AsyncPlayerChatEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `send_message`, which fires when the player sends a chat message.
 */
object TriggerSendMessage : Trigger("send_message") {
    override val description = "Fires when the player sends a chat message."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The message that was sent."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [AsyncPlayerChatEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: AsyncPlayerChatEvent) {
        val player = event.player

        plugin.scheduler.onEntity(player).run {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    location = player.location,
                    text = event.message,
                    event = event
                )
            )
        }
    }
}
