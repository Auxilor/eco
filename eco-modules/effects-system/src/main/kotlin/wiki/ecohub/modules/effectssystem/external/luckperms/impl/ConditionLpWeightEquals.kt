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
 * Passes when the LuckPerms weight of the player is exactly the specified value.
 *
 * Registered as the `lp_weight_equals` condition. Reads `weight`.
 */
object ConditionLpWeightEquals : Condition<NoCompileData>("lp_weight_equals") {
    override val description = "Passes when the LuckPerms weight of the player is exactly the specified value."
    override val categories = setOf("permission")
    override val additionalInfo = listOf("Requires the LuckPerms plugin.")

    override val arguments = arguments {
        require(
            name = "weight",
            message = "You must specify the weight!",
            description = "The weight the player must have.",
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
        val weight = player.lpMetaData?.weight ?: return false

        return weight == config.getIntFromExpression("weight", player)
    }
}
