package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.enchantApi
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.logFailure
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `pd_set_enchant_level`.
 *
 * Sets the level of one of the player's PhantomDungeons enchants.
 * Reads `enchant` and `level`.
 */
object EffectPdSetEnchantLevel : Effect<NoCompileData>("pd_set_enchant_level") {
    override val description = "Sets the level of one of the player's PhantomDungeons enchants."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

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
            description = "The new enchant level.",
            type = ArgType.EXPRESSION,
            example = "10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = enchantApi ?: return false
        val enchant = config.getString("enchant")
        val level = config.getIntFromExpression("level", data)

        if (level < 0 || !api.hasEnchant(enchant)) {
            return false
        }

        api.setEnchantLevel(player, enchant, level).logFailure(id)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "enchant", id = config.getString("enchant"), validIds = enchantApi?.enchantIds)
        return NoCompileData
    }
}
