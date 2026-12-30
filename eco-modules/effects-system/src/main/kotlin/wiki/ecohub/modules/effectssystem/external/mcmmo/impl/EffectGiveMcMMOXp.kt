package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.api.ExperienceAPI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `give_mcmmo_xp`.
 *
 * Gives the player raw XP in a specified McMMO skill.
 * Reads `amount` and `skill`.
 */
object EffectGiveMcMMOXp : Effect<NoCompileData>("give_mcmmo_xp") {
    override val description = "Gives the player raw XP in a specified McMMO skill."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of xp to give!",
            description = "The amount of raw XP to give. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "skill",
            message = "You must specify the skill to give xp for!",
            description = "The McMMO skill name to give XP for, e.g. mining.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        ExperienceAPI.addRawXP(
            player,
            config.getString("skill"),
            config.getDoubleFromExpression("amount", player).toFloat(),
            "UNKNOWN"
        )

        return true
    }
}
