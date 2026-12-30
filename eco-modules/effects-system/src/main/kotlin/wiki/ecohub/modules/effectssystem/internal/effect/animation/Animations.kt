package wiki.ecohub.modules.effectssystem.internal.effect.animation

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.Registry

/**
 * Registry of all [Animation] types, keyed by ID.
 */
@Suppress("UNUSED")
object Animations : Registry<Animation<*, *>>() {
    /**
     * Compile a [config] into an AnimationBlock in a given [context].
     */
    fun compile(config: Config, context: ViolationContext): AnimationBlock<*, *>? {
        val animationID = config.getString("animation")
        val animation = get(animationID)

        if (animation == null) {
            context.log(ConfigViolation(param = "animation", message = "Invalid animation specified: ${animationID}!"))
            return null
        }

        return makeBlock(animation, config.getSubsection("animation_args"), context.with("animation args"))
    }

    private fun <T, T2> makeBlock(
        animation: Animation<T, T2>,
        config: Config,
        context: ViolationContext
    ): AnimationBlock<T, T2>? {
        if (!animation.checkConfig(config, context)) {
            return null
        }

        val compileData = animation.makeCompileData(config, context)

        return AnimationBlock(
            animation,
            config,
            compileData,
        )
    }

    init {
        register(AnimationSpinItem)
    }
}
