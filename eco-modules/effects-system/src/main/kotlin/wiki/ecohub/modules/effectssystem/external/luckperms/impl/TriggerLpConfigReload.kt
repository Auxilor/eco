package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the LuckPerms config is reloaded.
 *
 * Registered as the `lp_config_reload` trigger.
 */
object TriggerLpConfigReload : Trigger("lp_config_reload") {
    override val description = "Fires when the LuckPerms config is reloaded."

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
