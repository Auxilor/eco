package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Pushes an update for the player over the LuckPerms messaging service.
 *
 * Registered as the `lp_push_user_update` effect.
 */
object EffectLpPushUserUpdate : Effect<NoCompileData>("lp_push_user_update") {
    override val description = "Pushes an update for the player over the LuckPerms messaging service."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Requires a LuckPerms messaging service to be configured, otherwise this does nothing.",
        "Tells other servers on the network to reload the data of the player."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = player.lpUser ?: return false
        val messagingService = LuckPermsManager.luckPerms?.run { messagingService.orElse(null) } ?: return false

        messagingService.pushUserUpdate(user)

        return true
    }
}
