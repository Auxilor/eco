package wiki.ecohub.modules.effectssystem.internal.effect.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim's freeze ticks, controlling how frozen they appear and whether they take freeze
 * damage.
 *
 * Reads `ticks`.
 */
object EffectSetFreezeTicks : Effect<NoCompileData>("set_freeze_ticks") {
    override val description = "Sets the victim's freeze ticks, controlling how frozen they appear and whether they take freeze damage."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "ticks",
            message = "You must specify the freeze ticks!",
            description = "The number of freeze ticks to apply to the victim. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        victim.freezeTicks = config.getIntFromExpression("ticks", data)

        return true
    }
}
