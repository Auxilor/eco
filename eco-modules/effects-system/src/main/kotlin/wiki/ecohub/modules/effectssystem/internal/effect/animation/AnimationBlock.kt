package wiki.ecohub.modules.effectssystem.internal.effect.animation

import dev.romainguy.kotlin.math.Float3
import org.bukkit.Location
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A single animation config block.
 *
 * @param T The type of the compile data.
 * @param T2 The type of the per-play state.
 * @property animation The animation this block plays.
 * @property config The config of the block.
 * @property compileData The data compiled from the config.
 */
class AnimationBlock<T, T2>(
    val animation: Animation<T, T2>,
    override val config: Config,
    override val compileData: T
) : Compiled<T> {
    /**
     * Set up the animation with this block's config.
     *
     * @param sourceLocation The location the animation plays at.
     * @param direction The direction the animation faces.
     * @param data The trigger data.
     * @return The per-play state.
     */
    fun setUp(
        sourceLocation: Location,
        direction: Float3,
        data: TriggerData
    ) = animation.setUp(sourceLocation, direction, config, data, compileData)

    /**
     * Play one tick of the animation with this block's config.
     *
     * @param tick The current tick.
     * @param sourceLocation The location the animation plays at.
     * @param direction The direction the animation faces.
     * @param triggerData The trigger data.
     * @param data The per-play state from [setUp].
     * @return True if the animation is complete.
     */
    fun play(
        tick: Int,
        sourceLocation: Location,
        direction: Float3,
        triggerData: TriggerData,
        data: T2
    ) = animation.play(tick, sourceLocation, direction, config, triggerData, compileData, data)

    /**
     * Finish the animation with this block's config.
     *
     * @param sourceLocation The location the animation plays at.
     * @param direction The direction the animation faces.
     * @param triggerData The trigger data.
     * @param data The per-play state from [setUp].
     */
    fun finish(
        sourceLocation: Location,
        direction: Float3,
        triggerData: TriggerData,
        data: T2
    ) {
        animation.finish(sourceLocation, direction, config, triggerData, compileData, data)
    }
}
