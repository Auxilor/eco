package wiki.ecohub.modules.effectssystem.internal.effect.movement

import dev.romainguy.kotlin.math.Float3
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.normalize
import wiki.ecohub.math.toVector
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Pulls the player toward the trigger location with a specified velocity.
 *
 * Reads `velocity` and `jump`.
 */
object EffectPullToLocation : Effect<NoCompileData>("pull_to_location") {
    override val description = "Pulls the player toward the trigger location with a specified velocity."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "velocity",
            message = "You must specify the movement velocity!",
            description = "The strength of the pull force applied to the player. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
        optional(
            "jump",
            description = "An upward boost added to the pull vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = data.location ?: return false

        if (player.world != location.world) {
            return false
        }

        val vector = location.toFloat3()
            .minus(player.location.toFloat3())
            .normalize()
            .plus(Float3(x = 0f, y = config.getDoubleFromExpression("jump", data).toFloat(), z = 0f))
            .times(config.getDoubleFromExpression("velocity", data).toFloat())
            .toVector()

        player.velocity = vector

        return true
    }
}
