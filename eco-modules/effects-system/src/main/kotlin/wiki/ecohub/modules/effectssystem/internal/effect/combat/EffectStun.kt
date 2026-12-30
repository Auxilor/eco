package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.util.Vector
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
 * Prevents the victim entity from moving for a duration.
 *
 * Reads `ticks`.
 */
object EffectStun : Effect<NoCompileData>("stun") {
    override val description = "Prevents the victim entity from moving for a duration."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "ticks",
            message = "You must specify the stun duration in ticks!",
            description = "How many ticks to stun the victim for. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val ticks = config.getIntFromExpression("ticks", data)

        var current = 0
        plugin.scheduler.onEntity(victim).runTimer(runnable = { task ->
            current++
            victim.velocity = Vector(0.0, 0.0, 0.0)
            if (current >= ticks || victim.isDead || !victim.isValid) task.cancel()
        }, delay = 0L, repeat = 1L)

        return true
    }
}
