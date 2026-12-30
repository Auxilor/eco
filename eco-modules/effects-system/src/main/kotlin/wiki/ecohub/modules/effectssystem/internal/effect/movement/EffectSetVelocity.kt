package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the player's velocity to the specified x, y, z components.
 *
 * Reads `x`, `y` and `z`.
 */
object EffectSetVelocity : Effect<NoCompileData>("set_velocity") {
    override val description = "Sets the player's velocity to the specified x, y, z components."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "x",
            message = "You must specify the velocity x component!",
            description = "The X component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
        require(
            name = "y",
            message = "You must specify the velocity y component!",
            description = "The Y component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
        require(
            name = "z",
            message = "You must specify the velocity z component!",
            description = "The Z component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        plugin.scheduler.onEntity(player).runLater(1) {
            player.velocity = Vector(
                config.getDoubleFromExpression("x", data),
                config.getDoubleFromExpression("y", data),
                config.getDoubleFromExpression("z", data)
            )
        }

        return true
    }
}
