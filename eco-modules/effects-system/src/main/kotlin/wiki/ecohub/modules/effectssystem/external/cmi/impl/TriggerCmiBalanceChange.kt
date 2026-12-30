package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIUserBalanceChangeEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player's CMI balance changes.
 *
 * Registered as the `cmi_balance_change` trigger.
 */
object TriggerCmiBalanceChange : Trigger("cmi_balance_change") {
    override val description = "Fires when the player's CMI balance changes."

    override val categories = setOf("economy", "player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The amount the balance changed by, negative when money was taken.",
        TriggerParameter.ALT_VALUE to "The new balance.",
        TriggerParameter.TEXT to "The action type that caused the change."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIUserBalanceChangeEvent` and dispatches this trigger, on the thread of the player as
     * CMI fires the event from any thread.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: CMIUserBalanceChangeEvent) {
        val player = event.user?.player ?: return

        plugin.scheduler.onEntity(player).run {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    location = player.location,
                    value = event.to - event.from,
                    altValue = event.to,
                    text = event.actionType
                )
            )
        }
    }
}
