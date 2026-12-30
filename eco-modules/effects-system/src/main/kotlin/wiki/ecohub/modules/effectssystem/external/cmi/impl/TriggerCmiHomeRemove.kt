package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIUserHomeRemoveEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player deletes a home.
 *
 * Registered as the `cmi_home_remove` trigger.
 */
object TriggerCmiHomeRemove : Trigger("cmi_home_remove") {
    override val description = "Fires when the player deletes a home."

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
     * Handles `CMIUserHomeRemoveEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIUserHomeRemoveEvent) {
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
