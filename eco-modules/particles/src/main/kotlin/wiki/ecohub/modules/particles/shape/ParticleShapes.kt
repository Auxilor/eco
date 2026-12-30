package wiki.ecohub.modules.particles.shape

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.Registry

/**
 * The particle shapes an effect can draw over time, by ID, each with its own `particle_args`.
 */
@Suppress("UNUSED")
object ParticleShapes : Registry<ParticleShape<*>>() {
    /**
     * Compile a [config] into a [ParticleShapeBlock] in a given [context].
     */
    fun compile(config: Config, context: ViolationContext): ParticleShapeBlock<*>? {
        val animationID = config.getString("animation")
        val animation = get(animationID)

        if (animation == null) {
            context.log(ConfigViolation(param = "animation", message = "Invalid animation specified: ${animationID}!"))
            return null
        }

        return makeBlock(animation, config.getSubsection("particle_args"), context.with("shape args"))
    }

    private fun <T> makeBlock(
        animation: ParticleShape<T>,
        config: Config,
        context: ViolationContext
    ): ParticleShapeBlock<T>? {
        if (!animation.checkConfig(config, context)) {
            return null
        }

        val compileData = animation.makeCompileData(config, context)

        return ParticleShapeBlock(
            animation,
            config,
            compileData,
        )
    }

    init {
        register(CircleParticleShape)
        register(DoubleHelixParticleShape)
        register(GroundSpiralParticleShape)
        register(HelixParticleShape)
        register(TraceParticleShape)
        register(TwirlParticleShape)
        register(WingTipsParticleShape)
        register(ProjectileTrailParticleShape)
    }
}
