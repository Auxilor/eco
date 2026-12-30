package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sends a custom message over the LuckPerms messaging service.
 *
 * Registered as the `lp_send_custom_message` effect. Reads `channel` and `payload`.
 */
object EffectLpSendCustomMessage : Effect<NoCompileData>("lp_send_custom_message") {
    override val description = "Sends a custom message over the LuckPerms messaging service."
    override val categories = setOf("permission", "meta")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Requires a LuckPerms messaging service to be configured, otherwise this does nothing.",
        "Pairs with the lp_custom_message trigger to run effects on other servers on the network.",
        "The message is not received by the server that sent it."
    )

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "channel",
            message = "You must specify the channel!",
            description = "The channel to send the message on. Receiving servers filter on this.",
            type = ArgType.STRING,
            example = "myserver:rewards"
        )
        require(
            name = "payload",
            message = "You must specify the payload!",
            description = "The message payload, supporting placeholders.",
            type = ArgType.STRING,
            example = "%player_name% won the event"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val messagingService = LuckPermsManager.luckPerms?.run { messagingService.orElse(null) } ?: return false

        messagingService.sendCustomMessage(
            config.getString("channel"),
            config.getFormattedString("payload", data)
        )

        return true
    }
}
