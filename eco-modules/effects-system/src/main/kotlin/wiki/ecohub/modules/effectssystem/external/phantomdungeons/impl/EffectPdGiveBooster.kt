package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.boostersApi
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.logFailure
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `pd_give_booster`.
 *
 * Gives the player a temporary PhantomDungeons booster.
 * Reads `booster`, `multiplier` and `duration`.
 */
object EffectPdGiveBooster : Effect<NoCompileData>("pd_give_booster") {
    override val description = "Gives the player a temporary PhantomDungeons booster."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "booster",
            message = "You must specify the booster type!",
            description = "The PhantomDungeons booster type, such as a currency ID or damage.",
            type = ArgType.STRING,
            example = "money"
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The booster multiplier.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "The booster duration, in seconds.",
            type = ArgType.EXPRESSION,
            example = "300"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = boostersApi ?: return false
        val multiplier = config.getDoubleFromExpression("multiplier", data)
        val duration = config.getIntFromExpression("duration", data)

        if (multiplier <= 0 || duration <= 0) {
            return false
        }

        api.giveBooster(player, config.getString("booster"), multiplier, duration).logFailure(id)

        return true
    }
}
