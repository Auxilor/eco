package wiki.ecohub.provider.content

import org.bukkit.entity.Player

/**
 * How an animation is played on a model.
 *
 * @property lerpIn   Seconds to blend into the animation.
 * @property lerpOut  Seconds to blend out of the animation when it ends.
 * @property speed    The playback speed, where 1 is normal speed.
 * @property force    If the animation should restart if it is already playing.
 * @property loopMode How the animation repeats.
 * @property viewer   The only player to show the animation to, or null for everyone. Not every
 *                 model plugin supports this.
 */
data class ModelAnimation(
    val lerpIn: Double,
    val lerpOut: Double,
    val speed: Double,
    val force: Boolean,
    val loopMode: LoopMode,
    val viewer: Player?
) {
    /**
     * How an animation repeats.
     */
    enum class LoopMode {
        /**
         * The loop mode the model gives the animation.
         */
        MODEL,

        /**
         * Loop until stopped.
         */
        LOOP,

        /**
         * Play once, then stop.
         */
        ONCE,

        /**
         * Play once, then hold the last frame.
         */
        HOLD
    }

    /**
     * Builds a [ModelAnimation].
     */
    class Builder internal constructor() {
        /**
         * Seconds to blend in.
         */
        private var lerpIn = 0.0

        /**
         * Seconds to blend out.
         */
        private var lerpOut = 0.0

        /**
         * The playback speed.
         */
        private var speed = 1.0

        /**
         * If the animation restarts when already playing.
         */
        private var force = false

        /**
         * How the animation repeats.
         */
        private var loopMode = LoopMode.MODEL

        /**
         * The only player to show the animation to.
         */
        private var viewer: Player? = null

        /**
         * Set the seconds to blend into the animation.
         *
         * @param lerpIn The seconds.
         * @return The builder.
         */
        fun lerpIn(lerpIn: Double): Builder {
            this.lerpIn = lerpIn
            return this
        }

        /**
         * Set the seconds to blend out of the animation.
         *
         * @param lerpOut The seconds.
         * @return The builder.
         */
        fun lerpOut(lerpOut: Double): Builder {
            this.lerpOut = lerpOut
            return this
        }

        /**
         * Set the playback speed.
         *
         * @param speed The speed, where 1 is normal speed.
         * @return The builder.
         */
        fun speed(speed: Double): Builder {
            this.speed = speed
            return this
        }

        /**
         * Set if the animation should restart when it is already playing.
         *
         * @param force If it should restart.
         * @return The builder.
         */
        fun force(force: Boolean): Builder {
            this.force = force
            return this
        }

        /**
         * Set how the animation repeats.
         *
         * @param loopMode The loop mode.
         * @return The builder.
         */
        fun loopMode(loopMode: LoopMode): Builder {
            this.loopMode = loopMode
            return this
        }

        /**
         * Set the only player to show the animation to.
         *
         * @param viewer The player, or null for everyone.
         * @return The builder.
         */
        fun viewer(viewer: Player?): Builder {
            this.viewer = viewer
            return this
        }

        /**
         * Build the animation.
         *
         * @return The animation.
         */
        fun build(): ModelAnimation = ModelAnimation(lerpIn, lerpOut, speed, force, loopMode, viewer)
    }

    /**
     * Static members of [ModelAnimation].
     */
    companion object {
        /**
         * Create a builder.
         *
         * @return The builder.
         */
        @JvmStatic
        fun builder(): Builder = Builder()
    }
}
