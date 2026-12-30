package wiki.ecohub.modules.effectssystem.internal.effect.world

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Spawns particles at the trigger location.
 *
 * Reads `particle` and `amount`.
 */
object EffectSpawnParticle : Effect<NoCompileData>(
    "spawn_particle"
) {
    override val description = "Spawns particles at the trigger location."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "particle",
            message = "You must specify the particle!",
            description = "The particle to spawn, as an eco particle string.",
            type = ArgType.STRING,
            example = "flame"
        )
        optional(
            "amount",
            description = "The number of particles to spawn. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val particle = Particles.lookup(config.getFormattedString("particle", data))
        val amount = config.getOrElse("amount", 1) { getIntFromExpression(it, data) }

        val context = if (Platform.current.isFolia) plugin.scheduler.atLocation(location) else plugin.scheduler.async()

        context.run {
            particle.spawn(location, amount)
        }

        return true
    }
}
