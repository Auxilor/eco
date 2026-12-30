package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Mob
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
 * Temporarily removes the AI from the victim entity, stopping it from acting.
 *
 * Reads `duration`.
 */
object EffectStripAI : Effect<NoCompileData>("strip_ai") {
    override val description = "Temporarily removes the AI from the victim entity, stopping it from acting."
    override val categories = setOf("entity")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "duration",
            message = "You must specify the duration to disable AI for!",
            description = "How long to disable the entity's AI, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim as? Mob ?: return false

        val duration = config.getIntFromExpression("duration", data)

        val aiBefore = victim.hasAI()

        if (!aiBefore) {
            return false
        }

        victim.setAI(false)

        plugin.scheduler.onEntity(victim).runLater(duration.toLong()) {
            victim.setAI(true)
        }

        return true
    }
}
