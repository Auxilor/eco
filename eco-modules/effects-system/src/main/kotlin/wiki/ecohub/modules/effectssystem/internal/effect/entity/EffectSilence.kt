package wiki.ecohub.modules.effectssystem.internal.effect.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Silences the victim entity for a duration, preventing it from making sounds.
 *
 * Reads `ticks`.
 */
object EffectSilence : Effect<NoCompileData>("silence") {
    override val description = "Silences the victim entity for a duration, preventing it from making sounds."
    override val categories = setOf("entity")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "ticks",
            message = "You must specify the silence duration in ticks!",
            description = "How long to silence the entity, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val ticks = config.getIntFromExpression("ticks", data)

        victim.isSilent = true
        plugin.scheduler.onEntity(victim).runLater(ticks.toLong()) {
            victim.isSilent = false
        }

        return true
    }
}
