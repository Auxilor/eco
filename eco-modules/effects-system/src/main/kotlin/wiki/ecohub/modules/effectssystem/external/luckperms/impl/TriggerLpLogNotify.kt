package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when a LuckPerms action is logged and broadcast to staff.
 *
 * Registered as the `lp_log_notify` trigger.
 */
object TriggerLpLogNotify : Trigger("lp_log_notify") {
    override val description = "Fires when a LuckPerms action is logged and broadcast to staff."

    override val categories = setOf("permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Is not tied to a player, so it cannot be used with effects that require one.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The description of the logged action."
    )

    override val parameters = setOf(
        TriggerParameter.TEXT,
        TriggerParameter.EVENT
    )
}
