package wiki.ecohub.modules.particles.animation

import wiki.ecohub.config.Config

/**
 * One plugin's set of particle animations, each configured from the subsection of [config] named
 * after its ID, such as `spiral` or `twirl`.
 *
 * The animations are read on creation and again on each [reload]; anything holding one sees the
 * new settings without being rebuilt.
 *
 * @param config Gives the section holding every animation's settings.
 */
class ParticleAnimations(private val config: () -> Config) {
    /**
     * The `spiral` animation.
     */
    val spiral: ParticleAnimation = SpiralParticleAnimation()

    /**
     * The `double_spiral` animation.
     */
    val doubleSpiral: ParticleAnimation = DoubleSpiralParticleAnimation()

    /**
     * The `circle` animation.
     */
    val circle: ParticleAnimation = CircleParticleAnimation()

    /**
     * The `twirl` animation.
     */
    val twirl: ParticleAnimation = TwirlParticleAnimation()

    /**
     * The `tilted_rings` animation.
     */
    val tiltedRings: ParticleAnimation = TiltedRingsParticleAnimation()

    private val animations = listOf(spiral, doubleSpiral, circle, twirl, tiltedRings)

    init {
        reload()
    }

    /**
     * Get an animation by ID.
     *
     * @param id The ID.
     * @return The animation, or null if there is none with that ID.
     */
    operator fun get(id: String?): ParticleAnimation? = animations.firstOrNull { it.id == id }

    /**
     * Get every animation.
     *
     * @return The animations.
     */
    fun values(): List<ParticleAnimation> = animations

    /**
     * Read every animation's settings again.
     */
    fun reload() {
        val section = config()

        for (animation in animations) {
            animation.reload(section.getSubsection(animation.id))
        }
    }
}
