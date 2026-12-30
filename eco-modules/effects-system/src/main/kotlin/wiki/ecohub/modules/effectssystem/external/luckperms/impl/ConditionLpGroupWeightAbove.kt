package wiki.ecohub.modules.effectssystem.external.luckperms.impl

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
 * Passes when the weight of the specified LuckPerms group is at or above the minimum.
 *
 * Registered as the `lp_group_weight_above` condition. Reads `group` and `weight`.
 */
object ConditionLpGroupWeightAbove : Condition<NoCompileData>("lp_group_weight_above") {
    override val description = "Passes when the weight of the specified LuckPerms group is at or above the minimum."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Fails if the group is not loaded or has no weight set."
    )

    override val arguments = arguments {
        require(
            name = "group",
            message = "You must specify the group!",
            description = "The name of the LuckPerms group.",
            type = ArgType.STRING,
            example = "vip"
        )
        require(
            name = "weight",
            message = "You must specify the minimum weight!",
            description = "The minimum weight the group must have.",
            type = ArgType.EXPRESSION,
            example = "100"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val group = LuckPermsManager.luckPerms?.run { groupManager.getGroup(config.getString("group")) } ?: return false
        val weight = group.weight

        if (!weight.isPresent) {
            return false
        }

        return weight.asInt >= config.getIntFromExpression("weight", player)
    }
}
