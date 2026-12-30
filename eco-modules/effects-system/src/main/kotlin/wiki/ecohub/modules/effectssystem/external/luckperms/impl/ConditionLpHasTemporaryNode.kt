package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has a temporary LuckPerms node with the specified key.
 *
 * Registered as the `lp_has_temporary_node` condition. Reads `key`.
 */
object ConditionLpHasTemporaryNode : Condition<NoCompileData>("lp_has_temporary_node") {
    override val description = "Passes when the player has a temporary LuckPerms node with the specified key."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Node keys are the raw keys, so a group node is group.vip rather than vip.",
        "Only checks nodes set directly on the player, not inherited ones."
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the node key!",
            description = "The raw node key to look for, for example group.vip.",
            type = ArgType.STRING,
            example = "group.vip"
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
        val key = config.getString("key")

        return user.nodes.any { it.key.equals(key, ignoreCase = true) && it.hasExpiry() && !it.hasExpired() }
    }
}
