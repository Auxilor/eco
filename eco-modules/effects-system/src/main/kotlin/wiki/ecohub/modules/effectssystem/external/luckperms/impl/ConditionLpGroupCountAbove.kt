package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpQueryOptions
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is in at least the specified number of LuckPerms groups.
 *
 * Registered as the `lp_group_count_above` condition. Reads `count`.
 */
object ConditionLpGroupCountAbove : Condition<NoCompileData>("lp_group_count_above") {
    override val description = "Passes when the player is in at least the specified number of LuckPerms groups."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Counts inherited groups."
    )

    override val arguments = arguments {
        require(
            name = "count",
            message = "You must specify the group count!",
            description = "The minimum number of groups the player must be in.",
            type = ArgType.EXPRESSION,
            example = "3"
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

        return user.getInheritedGroups(player.lpQueryOptions).size >= config.getIntFromExpression("count", player)
    }
}
