package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.PermissionCache
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has the specified permission node.
 *
 * Registered as the `has_permission` condition. Reads `permission`.
 */
object ConditionHasPermission : Condition<NoCompileData>("has_permission") {
    override val description = "Passes when the player has the specified permission node."
    override val categories = setOf("permission")

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to check.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return PermissionCache.has(player, config.getString("permission"))
    }
}
