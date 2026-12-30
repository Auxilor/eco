package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIAfkLeaveEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player stops being AFK.
 *
 * Registered as the `cmi_afk_leave` trigger.
 */
object TriggerCmiAfkLeave : Trigger("cmi_afk_leave") {
    override val description = "Fires when the player stops being AFK."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "The value is the number of seconds the player was AFK for."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The number of seconds the player was AFK for.",
        TriggerParameter.TEXT to "The reason the player stopped being AFK."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIAfkLeaveEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: CMIAfkLeaveEvent) {
        val player = event.player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                value = event.time / 1000.0,
                text = event.reason
            )
        )
    }
}
