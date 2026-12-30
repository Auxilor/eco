package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when a group is removed from a LuckPerms track.
 *
 * Registered as the `lp_track_remove_group` trigger.
 */
object TriggerLpTrackRemoveGroup : Trigger("lp_track_remove_group") {
    override val description = "Fires when a group is removed from a LuckPerms track."

    override val categories = setOf("permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Is not tied to a player, so it cannot be used with effects that require one.",
        "LuckPerms fires this event asynchronously, so it is passed to the main thread before being dispatched."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The name of the group that was removed."
    )

    override val parameters = setOf(
        TriggerParameter.TEXT,
        TriggerParameter.EVENT
    )
}
