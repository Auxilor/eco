package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when a LuckPerms prefix node is added to or removed from the player.
 *
 * Registered as the `lp_prefix_change` trigger.
 */
object TriggerLpPrefixChange : Trigger("lp_prefix_change") {
    override val description = "Fires when a LuckPerms prefix node is added to or removed from the player."

    override val categories = setOf("permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Only fires for players who are online on this server.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The prefix that changed.",
        TriggerParameter.VALUE to "The priority of the prefix."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.VALUE,
        TriggerParameter.EVENT
    )
}
