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
 * Passes when the active LuckPerms suffix of the player matches.
 *
 * Registered as the `lp_suffix_is` condition. Reads `suffix`.
 */
object ConditionLpSuffixIs : Condition<NoCompileData>("lp_suffix_is") {
    override val description = "Passes when the active LuckPerms suffix of the player matches."
    override val categories = setOf("permission", "chat")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Compares against the highest priority suffix, after meta stacking."
    )

    override val arguments = arguments {
        require(
            name = "suffix",
            message = "You must specify the suffix!",
            description = "The suffix the player must have.",
            type = ArgType.STRING,
            example = " &7(Veteran)"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val suffix = player.lpMetaData?.suffix ?: return false

        return suffix == config.getString("suffix")
    }
}
