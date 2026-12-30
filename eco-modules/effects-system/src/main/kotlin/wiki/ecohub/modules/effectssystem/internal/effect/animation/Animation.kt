package wiki.ecohub.modules.effectssystem.internal.effect.animation

import dev.romainguy.kotlin.math.Float3
import org.bukkit.Location
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.rules.trigger.TriggerData
import java.util.Objects

/**
 * An animation that plays over several ticks at a location, such as spinning items.
 *
 * @param T The compile data type.
 * @param T2 The per-play state type returned by [setUp].
 * @property id The animation ID used in config.
 */
abstract class Animation<T, T2>(
    override val id: String
) : Compilable<T>() {
    /**
     * Set up the animation.
     */
    @Suppress("UNCHECKED_CAST")
    open fun setUp(
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        data: TriggerData,
        compileData: T
    ): T2 = Unit as T2

    /**
     * Play the animation, returning true if the animation is complete.
     */
    abstract fun play(
        tick: Int,
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        triggerData: TriggerData,
        compileData: T,
        data: T2
    ): Boolean

    /**
     * Finish the animation.
     */
    open fun finish(
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        triggerData: TriggerData,
        compileData: T,
        data: T2
    ) {

    }

    override fun equals(other: Any?): Boolean {
        if (other !is Animation<*, *>) {
            return false
        }

        return this.id == other.id
    }

    override fun hashCode(): Int = Objects.hash(this.id)
}
