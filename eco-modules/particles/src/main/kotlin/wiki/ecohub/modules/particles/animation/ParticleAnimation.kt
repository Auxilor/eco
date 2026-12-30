package wiki.ecohub.modules.particles.animation

import org.bukkit.Location
import org.bukkit.util.Vector
import wiki.ecohub.config.Config
import wiki.ecohub.game.particle.SpawnableParticle

/**
 * A looping particle animation around a fixed point, read from its own config section.
 *
 * Each tick draws `count` particles (from the config) along the path from this tick's offset to the next.
 *
 * @property id The ID, which is also the key of its config section.
 */
abstract class ParticleAnimation(val id: String) {
    private var count: Int = 1

    /**
     * Spawn this tick's particles around [center].
     *
     * @param center The point the animation plays around.
     * @param tick The tick of the animation.
     * @param particle The particle.
     */
    fun spawnParticle(center: Location, tick: Int, particle: SpawnableParticle) {
        val from = getOffset(tick)
        val to = getOffset(tick + 1)

        for (index in 0 until count) {
            val progress = if (count == 1) 0.0 else index.toDouble() / (count - 1)
            val offset = from.clone().add(to.clone().subtract(from).multiply(progress))
            particle.spawn(center.clone().add(offset))
        }
    }

    /**
     * Read the settings from [config].
     *
     * @param config The animation's config section.
     */
    fun reload(config: Config) {
        count = config.getInt("count", 1)
        reloadAnimation(config)
    }

    /**
     * Get the offset from the center at [tick].
     *
     * @param tick The tick.
     * @return The offset.
     */
    protected abstract fun getOffset(tick: Int): Vector

    /**
     * Read the settings of this kind of animation from [config].
     *
     * @param config The animation's config section.
     */
    protected abstract fun reloadAnimation(config: Config)
}

/**
 * A particle and the animation it plays.
 *
 * @property particle The particle.
 * @property animation The animation.
 */
data class ParticleData(
    val particle: SpawnableParticle,
    val animation: ParticleAnimation
)
