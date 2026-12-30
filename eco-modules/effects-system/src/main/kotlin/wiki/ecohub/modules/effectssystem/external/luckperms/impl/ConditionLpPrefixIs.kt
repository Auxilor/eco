package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpMetaData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the active LuckPerms prefix of the player matches.
 *
 * Registered as the `lp_prefix_is` condition. Reads `prefix`.
 */
object ConditionLpPrefixIs : Condition<NoCompileData>("lp_prefix_is") {
    override val description = "Passes when the active LuckPerms prefix of the player matches."
    override val categories = setOf("permission", "chat")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Compares against the highest priority prefix, after meta stacking."
    )

    override val arguments = arguments {
        require(
            name = "prefix",
            message = "You must specify the prefix!",
            description = "The prefix the player must have.",
            type = ArgType.STRING,
            example = "&6[VIP] "
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val prefix = player.lpMetaData?.prefix ?: return false

        return prefix == config.getString("prefix")
    }
}
