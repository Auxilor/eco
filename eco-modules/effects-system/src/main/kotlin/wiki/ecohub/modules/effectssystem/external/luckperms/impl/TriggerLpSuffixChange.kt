package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when a LuckPerms suffix node is added to or removed from the player.
 *
 * Registered as the `lp_suffix_change` trigger.
 */
object TriggerLpSuffixChange : Trigger("lp_suffix_change") {
    override val description = "Fires when a LuckPerms suffix node is added to or removed from the player."

    override val categories = setOf("permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Only fires for players who are online on this server.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The suffix that changed.",
        TriggerParameter.VALUE to "The priority of the suffix."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.VALUE,
        TriggerParameter.EVENT
    )
}
