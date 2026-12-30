package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires after LuckPerms has finished syncing data from storage.
 *
 * Registered as the `lp_post_sync` trigger.
 */
object TriggerLpPostSync : Trigger("lp_post_sync") {
    override val description = "Fires after LuckPerms has finished syncing data from storage."

    override val categories = setOf("permission", "meta")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Is not tied to a player, so it cannot be used with effects that require one.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameters = setOf(
        TriggerParameter.EVENT
    )
}
