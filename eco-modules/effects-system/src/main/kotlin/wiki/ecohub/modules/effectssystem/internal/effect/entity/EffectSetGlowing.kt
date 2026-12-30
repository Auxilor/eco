package wiki.ecohub.modules.effectssystem.internal.effect.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Makes the target entity glow, optionally reverting after a duration.
 *
 * Reads `glowing` and `duration`.
 */
object EffectSetGlowing : Effect<NoCompileData>("set_glowing") {
    override val description = "Makes the target entity glow, optionally reverting after a duration."
    override val categories = setOf("visual")

    override val arguments = arguments {
        optional(
            "glowing",
            description = "Whether to enable or disable the glowing effect.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "duration",
            description = "How long to apply the glow, in ticks. Reverts when expired. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }
    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val glowing = config.getBoolOrNull("glowing") != false
        val duration = config.getOrNull("duration") { getIntFromExpression(it, data) }

        victim.isGlowing = glowing

        if (duration != null && duration > 0) {
            plugin.scheduler.onEntity(victim).runLater(duration.toLong()) {
                victim.isGlowing = !glowing
            }
        }

        return true
    }
}
