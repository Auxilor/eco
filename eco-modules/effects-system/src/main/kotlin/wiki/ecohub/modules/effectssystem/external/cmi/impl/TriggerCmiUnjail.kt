package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerUnjailEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player is released from jail.
 *
 * Registered as the `cmi_unjail` trigger.
 */
object TriggerCmiUnjail : Trigger("cmi_unjail") {
    override val description = "Fires when the player is released from jail."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The name of the jail the player was released from."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIPlayerUnjailEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: CMIPlayerUnjailEvent) {
        val player = event.user?.player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                text = event.cell?.jail?.name
            )
        )
    }
}
