package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.enchantApi
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `pd_has_enchant_level`.
 *
 * Passes when one of the player's PhantomDungeons enchants is at least the specified level.
 * Reads `enchant` and `level`.
 */
object ConditionPdHasEnchantLevel : Condition<NoCompileData>("pd_has_enchant_level") {
    override val description = "Passes when one of the player's PhantomDungeons enchants is at least the specified level."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val arguments = arguments {
        require(
            name = "enchant",
            message = "You must specify the enchant!",
            description = "The PhantomDungeons enchant ID.",
            type = ArgType.STRING,
            example = "critical"
        )
        require(
            name = "level",
            message = "You must specify the level!",
            description = "The minimum enchant level.",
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
        val api = enchantApi ?: return false

        return api.getEnchantLevel(player, config.getString("enchant")) >= config.getDoubleFromExpression("level", player)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "enchant", id = config.getString("enchant"), validIds = enchantApi?.enchantIds)
        return NoCompileData
    }
}
