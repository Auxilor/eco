package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.node.NodeType
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.dataFor
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Unsets a permission from the player in LuckPerms.
 *
 * Registered as the `lp_remove_permission` effect. Reads `permission` and `transient`.
 */
object EffectLpRemovePermission : Effect<NoCompileData>("lp_remove_permission") {
    override val description = "Unsets a permission from the player in LuckPerms."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Saves asynchronously, so the change is not visible immediately.",
        "Removes the permission in every context it was set in."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to unset.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
        optional(
            "transient",
            description = "If the permission should be removed from transient data instead of normal data.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player: Player = data.player ?: return false
        val permission = config.getString("permission")

        return modifyUser(player) { user ->
            user.dataFor(config).clear { node ->
                NodeType.PERMISSION.matches(node) && node.key.equals(permission, ignoreCase = true)
            }
        }
    }
}
