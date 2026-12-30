package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.giveExpAndApplyMending
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Gives the player experience points when triggered, with optional Mending repair support.
 *
 * Reads `amount` and `apply_mending`.
 */
object EffectGiveXp : Effect<NoCompileData>("give_xp") {
    override val description = "Gives the player experience points when triggered, with optional Mending repair support."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of xp to give!",
            description = "The amount of experience points to give the player. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
        optional(
            "apply_mending",
            description = "Whether to apply Mending repair before adding XP to the bar (Paper only). Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val amount = config.getIntFromExpression("amount", data)
        val shouldMend = config.getBoolOrNull("apply_mending") != false

        if (Platform.current.isPaper) {
            player.giveExp(amount, shouldMend)
        } else {
            player.giveExpAndApplyMending(amount, shouldMend)
        }

        return true
    }
}
