package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.context.ImmutableContextSet
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the specified LuckPerms context is active for the player.
 *
 * Registered as the `lp_has_context` condition. Reads `key` and `value`.
 */
object ConditionLpHasContext : Condition<NoCompileData>("lp_has_context") {
    override val description = "Passes when the specified LuckPerms context is active for the player."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Specify the value to require a specific context value, or omit it to require the key to be present."
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the context key!",
            description = "The LuckPerms context key, for example server, world, or gamemode.",
            type = ArgType.STRING,
            example = "world"
        )
        optional(
            "value",
            description = "The value the context must have. If not specified, any value passes.",
            type = ArgType.STRING,
            example = "world_nether"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val contexts = lpContexts(player)
        val key = config.getString("key")
        val value = config.getStringOrNull("value") ?: return contexts.containsKey(key)

        return contexts.contains(key, value)
    }

    private fun lpContexts(player: Player): ImmutableContextSet =
        LuckPermsManager.playerAdapter?.getContext(player) ?: ImmutableContextSet.empty()
}
