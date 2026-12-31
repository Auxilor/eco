package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.levelingApi
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `pd_level_above`.
 *
 * Passes when the player's level in a PhantomDungeons progression is at least the specified level.
 * Reads `progression` and `level`.
 */
object ConditionPdLevelAbove : Condition<NoCompileData>("pd_level_above") {
    override val description = "Passes when the player's level in a PhantomDungeons progression is at least the specified level."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val arguments = arguments {
        require(
            name = "progression",
            message = "You must specify the progression!",
            description = "The PhantomDungeons progression ID.",
            type = ArgType.STRING,
            example = "sword-level"
        )
        require(
            name = "level",
            message = "You must specify the level!",
            description = "The minimum level.",
            type = ArgType.EXPRESSION,
            example = "10"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val api = levelingApi ?: return false

        return api.getLevel(player, config.getString("progression")) >= config.getDoubleFromExpression("level", player)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "progression", id = config.getString("progression"), validIds = levelingApi?.allProgressions)
        return NoCompileData
    }
}
