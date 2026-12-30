package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Launches the victim away from the player with a specified velocity.
 *
 * Reads `velocity`.
 */
object EffectKnockAway : Effect<NoCompileData>("knock_away") {
    override val description = "Launches the victim away from the player with a specified velocity."
    override val categories = setOf("combat", "movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "velocity",
            message = "You must specify the movement velocity!",
            description = "The speed at which the victim is knocked away from the player. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val victim = data.victim ?: return false

        val diff = victim.location.toVector().clone().subtract(player.location.toVector())
        val direction = if (diff.lengthSquared() < 1e-6) {
            Vector(0.0, 0.0, 0.0)
        } else {
            diff.normalize()
        }
        val vector = direction.multiply(config.getDoubleFromExpression("velocity", data))

        victim.velocity = vector

        return true
    }
}
