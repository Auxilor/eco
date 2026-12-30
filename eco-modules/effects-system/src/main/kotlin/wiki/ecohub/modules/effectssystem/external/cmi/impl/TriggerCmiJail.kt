package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerJailEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player is jailed.
 *
 * Registered as the `cmi_jail` trigger.
 */
object TriggerCmiJail : Trigger("cmi_jail") {
    override val description = "Fires when the player is jailed."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The name of the jail the player was sent to."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIPlayerJailEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIPlayerJailEvent) {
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
