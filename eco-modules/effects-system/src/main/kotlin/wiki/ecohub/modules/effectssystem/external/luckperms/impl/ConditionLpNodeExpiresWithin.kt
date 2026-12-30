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
 * Passes when the player has a temporary LuckPerms node that expires within the specified time.
 *
 * Registered as the `lp_node_expires_within` condition. Reads `key` and `duration`.
 */
object ConditionLpNodeExpiresWithin : Condition<NoCompileData>("lp_node_expires_within") {
    override val description =
        "Passes when the player has a temporary LuckPerms node that expires within the specified time."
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
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "The maximum time until expiry, in seconds.",
            type = ArgType.EXPRESSION,
            example = "3600"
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
        val seconds = config.getIntFromExpression("duration", player).toLong()

        return user.nodes.any { node ->
            node.key.equals(key, ignoreCase = true) &&
                    node.hasExpiry() &&
                    !node.hasExpired() &&
                    node.expiryDuration?.seconds ?: Long.MAX_VALUE <= seconds
        }
    }
}
