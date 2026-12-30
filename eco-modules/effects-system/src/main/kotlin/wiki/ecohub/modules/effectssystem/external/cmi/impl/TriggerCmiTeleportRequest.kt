package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerTeleportRequestEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player sends a teleport request to another player.
 *
 * Registered as the `cmi_teleport_request` trigger.
 */
object TriggerCmiTeleportRequest : Trigger("cmi_teleport_request") {
    override val description = "Fires when the player sends a teleport request to another player."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The player who received the request.",
        TriggerParameter.LOCATION to "The requesting player's location.",
        TriggerParameter.TEXT to "The type of request, e.g. tpa, tpahere, tpaall."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIPlayerTeleportRequestEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIPlayerTeleportRequestEvent) {
        val player = event.whoOffers ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = event.whoAccepts,
                location = player.location,
                text = event.action?.name
            )
        )
    }
}
