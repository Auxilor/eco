package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the LuckPerms nodes of the player are cleared.
 *
 * Registered as the `lp_node_clear` trigger.
 */
object TriggerLpNodeClear : Trigger("lp_node_clear") {
    override val description = "Fires when the LuckPerms nodes of the player are cleared."

    override val categories = setOf("permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Only fires for players who are online on this server.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The number of nodes that were cleared."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.EVENT
    )
}
