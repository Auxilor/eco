package wiki.ecohub.modules.effectssystem.internal.effect.world

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.normalize
import wiki.ecohub.math.toLocation
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.floor

/**
 * Spawns a line of particles between the player's eye and the trigger location.
 *
 * Reads `particle`, `amount` and `spacing`.
 */
object EffectParticleLine : Effect<NoCompileData>("particle_line") {
    override val description = "Spawns a line of particles between the player's eye and the trigger location."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "particle",
            message = "You must specify the particle!",
            description = "The particle type to spawn along the line.",
            type = ArgType.STRING,
            example = "flame"
        )
        require(
            name = "amount",
            message = "You must specify the amount of particles to spawn!",
            description = "The number of particles to spawn at each point along the line. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "spacing",
            message = "You must specify the spacing between particles!",
            description = "The distance between each particle point along the line. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val player = data.player ?: return false

        val world = location.world ?: return false

        val startPos = player.eyeLocation.toVector()
        val endPos = location.toVector()

        val distance = endPos.distance(startPos)
        val spacing = config.getDoubleFromExpression("spacing", data)
        val particles = floor(distance / spacing).toInt()
        val addVector = (endPos.toFloat3() - startPos.toFloat3()).normalize() * spacing.toFloat()

        val particle = Particles.lookup(config.getFormattedString("particle", data))
        val amount = config.getIntFromExpression("amount", data)

        var currentVector = startPos.toFloat3()

        repeat(particles) {
            particle.spawn(currentVector.toLocation(world), amount)
            currentVector += addVector
        }

        return true
    }
}
