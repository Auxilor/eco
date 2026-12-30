package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.getContexts
import wiki.ecohub.modules.effectssystem.external.luckperms.lpQueryOptions
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has the specified permission node in LuckPerms.
 *
 * Registered as the `lp_has_permission` condition. Reads `permission` and `contexts`.
 */
object ConditionLpHasPermission : Condition<NoCompileData>("lp_has_permission") {
    override val description = "Passes when the player has the specified permission node in LuckPerms."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Unlike has_permission, this can check the permission in specific LuckPerms contexts.",
        "Uses the active LuckPerms contexts of the player if no contexts are specified."
    )

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to check.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
        optional(
            "contexts",
            description = "The LuckPerms contexts to check the permission in, as a list of key=value entries.",
            type = ArgType.STRING_LIST,
            default = "[]",
            example = listOf("server=survival")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = player.lpUser ?: return false
        val contexts = config.getContexts("contexts")

        val queryOptions = if (contexts.isEmpty) {
            player.lpQueryOptions
        } else {
            player.lpQueryOptions.toBuilder().context(contexts).build()
        }

        return user.cachedData.getPermissionData(queryOptions)
            .checkPermission(config.getString("permission"))
            .asBoolean()
    }
}
