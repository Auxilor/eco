package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the primary LuckPerms group of the player.
 *
 * Registered as the `lp_set_primary_group` effect. Reads `group`.
 */
object EffectLpSetPrimaryGroup : Effect<NoCompileData>("lp_set_primary_group") {
    override val description = "Sets the primary LuckPerms group of the player."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Saves asynchronously, so the change is not visible immediately.",
        "The player must already be a member of the group for this to have an effect."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "group",
            message = "You must specify the group!",
            description = "The name of the LuckPerms group to set as primary.",
            type = ArgType.STRING,
            example = "vip"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val group = config.getString("group")

        return modifyUser(player) { user ->
            user.setPrimaryGroup(group)
        }
    }
}
