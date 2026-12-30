package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.model.user.User
import net.luckperms.api.node.NodeType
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
 * Passes when the player is in the specified LuckPerms group.
 *
 * Registered as the `lp_in_group` condition. Reads `group` and `match`.
 */
object ConditionLpInGroup : Condition<NoCompileData>("lp_in_group") {
    override val description = "Passes when the player is in the specified LuckPerms group."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "By default this checks inherited groups, so a player in a group that inherits the specified group passes.",
        "Set match to direct to only check groups the player is a member of, ignoring inheritance.",
        "Set match to primary to only check the primary group of the player."
    )

    private val matches = listOf("inherited", "direct", "primary")

    override val arguments = arguments {
        require(
            name = "group",
            message = "You must specify the group!",
            description = "The name of the LuckPerms group.",
            type = ArgType.STRING,
            example = "vip"
        )
        optional(
            "match",
            description = "How to match the group against the groups of the player.",
            type = ArgType.STRING,
            default = "inherited",
            choices = matches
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
        val group = config.getString("group")

        return when (config.getStringOrNull("match")?.lowercase()) {
            "direct" -> hasDirectGroup(user, group)
            "primary" -> user.primaryGroup.equals(group, ignoreCase = true)
            else -> hasInheritedGroup(user, player, group)
        }
    }

    private fun hasDirectGroup(user: User, group: String) =
        user.getNodes(NodeType.INHERITANCE).any { it.groupName.equals(group, ignoreCase = true) }

    private fun hasInheritedGroup(user: User, player: Player, group: String) =
        user.getInheritedGroups(player.lpQueryOptions).any { it.name.equals(group, ignoreCase = true) }
}
