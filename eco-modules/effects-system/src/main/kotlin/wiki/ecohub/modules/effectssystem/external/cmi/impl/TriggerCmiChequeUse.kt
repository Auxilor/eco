package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIChequeUsageEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player redeems a CMI cheque.
 *
 * Registered as the `cmi_cheque_use` trigger.
 */
object TriggerCmiChequeUse : Trigger("cmi_cheque_use") {
    override val description = "Fires when the player redeems a CMI cheque."

    override val categories = setOf("economy", "player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The value written on the cheque.",
        TriggerParameter.ITEM to "The cheque item."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ITEM
    )

    /**
     * Handles `CMIChequeUsageEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIChequeUsageEvent) {
        val player = event.player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                value = event.price,
                item = event.cheque
            )
        )
    }
}
