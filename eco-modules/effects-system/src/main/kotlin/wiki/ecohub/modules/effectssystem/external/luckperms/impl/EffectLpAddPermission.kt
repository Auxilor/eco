package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.node.types.PermissionNode
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.dataFor
import wiki.ecohub.modules.effectssystem.external.luckperms.getContexts
import wiki.ecohub.modules.effectssystem.external.luckperms.getNodeExpiry
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets a permission on the player in LuckPerms.
 *
 * Registered as the `lp_add_permission` effect. Reads `permission`, `value`, `duration`, `contexts` and `transient`.
 */
object EffectLpAddPermission : Effect<NoCompileData>("lp_add_permission") {
    override val description = "Sets a permission on the player in LuckPerms."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Saves asynchronously, so the change is not visible immediately."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to set.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
        optional(
            "value",
            description = "The value of the permission. Set to false to explicitly deny it.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "duration",
            description = "How long the permission should last, in seconds. Permanent if not specified.",
            type = ArgType.EXPRESSION,
            example = "86400"
        )
        optional(
            "contexts",
            description = "The LuckPerms contexts to apply the permission in, as a list of key=value entries.",
            type = ArgType.STRING_LIST,
            default = "[]",
            example = listOf("server=survival")
        )
        optional(
            "transient",
            description = "If the permission should be added transiently, meaning it is lost on server restart.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val permission = config.getString("permission")
        val value = config.getBoolOrNull("value") != false
        val expiry = config.getNodeExpiry(data)
        val contexts = config.getContexts("contexts")

        return modifyUser(player) { user ->
            val builder = PermissionNode.builder(permission)
                .value(value)

            if (expiry != null) {
                builder.expiry(expiry)
            }

            if (!contexts.isEmpty) {
                builder.context(contexts)
            }

            user.dataFor(config).add(builder.build())
        }
    }
}
