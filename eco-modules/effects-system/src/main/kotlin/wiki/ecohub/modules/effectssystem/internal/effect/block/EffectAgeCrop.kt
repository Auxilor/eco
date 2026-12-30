package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.age
import wiki.ecohub.game.block.maximumAge
import wiki.ecohub.game.block.setAge
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Advances a crop's growth by a number of stages.
 *
 * Reads `age`.
 */
object EffectAgeCrop : Effect<NoCompileData>("age_crop") {
    override val description = "Advances a crop's growth by a number of stages."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        optional(
            "age",
            description = "The number of growth stages to advance. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1",
            example = "1 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val crop = data.block ?: data.location?.block ?: return false
        val state = crop.blockData
        val currentAge = state.age ?: return false
        val maximumAge = state.maximumAge ?: return false
        if (currentAge == maximumAge) {
            return false
        }

        val age = config.getOrElse("age", 1) { getIntFromExpression(it, data) }

        val newAge = (currentAge + age).coerceAtMost(maximumAge)
        state.setAge(newAge)
        crop.setBlockData(state)

        return true
    }
}
