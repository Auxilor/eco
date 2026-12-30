package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIUserHomeCreateEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player sets a home.
 *
 * Registered as the `cmi_home_create` trigger.
 */
object TriggerCmiHomeCreate : Trigger("cmi_home_create") {
    override val description = "Fires when the player sets a home."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the home.",
        TriggerParameter.TEXT to "The name of the home."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIUserHomeCreateEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIUserHomeCreateEvent) {
        val player = event.user?.player ?: return
        val home = event.home ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = home.loc?.bukkitLoc,
                text = home.name
            )
        )
    }
}
