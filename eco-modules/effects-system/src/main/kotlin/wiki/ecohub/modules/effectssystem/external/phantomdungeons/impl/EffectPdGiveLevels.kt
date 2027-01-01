package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.levelingApi
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.logFailure
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `pd_give_levels`.
 *
 * Gives the player levels in a PhantomDungeons progression.
 * Reads `progression` and `levels`.
 */
object EffectPdGiveLevels : Effect<NoCompileData>("pd_give_levels") {
    override val description = "Gives the player levels in a PhantomDungeons progression."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "progression",
            message = "You must specify the progression!",
            description = "The PhantomDungeons progression ID.",
            type = ArgType.STRING,
            example = "sword-level"
        )
        require(
            name = "levels",
            message = "You must specify the amount of levels to give!",
            description = "The amount of levels to give.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = levelingApi ?: return false
        val progression = config.getString("progression")
        val levels = config.getIntFromExpression("levels", data)

        if (levels <= 0 || !api.progressionExists(progression)) {
            return false
        }

        api.addLevels(player, progression, levels).logFailure(id)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "progression", id = config.getString("progression"), validIds = levelingApi?.allProgressions)
        return NoCompileData
    }
}
