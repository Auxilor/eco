package wiki.ecohub.modules.effectssystem.internal.effect.animation

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Plays a named animation at the trigger location.
 *
 * Reads `animation`.
 */
object EffectAnimation : Effect<AnimationBlock<*, *>?>("animation") {
    override val description = "Plays a named animation at the trigger location."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(name = "animation", message = "You must specify a valid animation!", getter = Config::getString) {
            Animations[it] != null
        }
        describe(
            "animation",
            description = "The animation to play.",
            type = ArgType.STRING,
            choices = listOf("spin_item")
        )

        inherit("animation_args") { Animations[it.getString("animation")] }
        describeInherit(subsection = "animation_args", description = "Configuration for the selected animation type.")
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: AnimationBlock<*, *>?): Boolean {
        val location = data.location?.clone() ?: return false
        compileData ?: return false

        var tick = 0

        fun <T, T2> playAnimation(animationBlock: AnimationBlock<T, T2>) {
            val animationData = animationBlock.setUp(
                location,
                location.direction.toFloat3(),
                data
            )

            plugin.scheduler.atLocation(location).runTimer(runnable = { task ->
                if (
                    animationBlock.play(
                        tick,
                        location,
                        location.direction.toFloat3(),
                        data,
                        animationData
                    )
                ) {
                    animationBlock.finish(
                        location,
                        location.direction.toFloat3(),
                        data,
                        animationData
                    )
                    task.cancel()
                }

                tick++
            }, delay = 0, repeat = 1)
        }

        playAnimation(compileData)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): AnimationBlock<*, *>? {
        return Animations.compile(
            config,
            context
        )
    }
}
