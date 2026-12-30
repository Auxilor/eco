package wiki.ecohub.game.particle

import org.bukkit.Particle
import org.bukkit.Registry
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.ui.text.StringUtils
import java.util.concurrent.ConcurrentHashMap

/**
 * The namespaced key of this particle, such as `minecraft:flame`.
 */
val Particle.keyString: String
    get() = if (Platform.current.isPaper) {
        Registry.PARTICLE_TYPE.getKeyOrThrow(this).toString()
    } else {
        key.toString()
    }

/**
 * The key without its namespace, such as `flame`.
 */
val Particle.keyPath: String
    get() = keyString.substringAfter(':')

/**
 * Class to manage particles.
 */
object Particles {
    /**
     * All factories.
     */
    private val FACTORIES: MutableMap<String, ParticleFactory> = ConcurrentHashMap()

    /**
     * Register a new particle factory under each of its names.
     *
     * Names are stored lowercased, and registering a name that is already taken replaces
     * the existing factory for that name.
     *
     * @param factory The factory.
     */
    @JvmStatic
    fun registerParticleFactory(factory: ParticleFactory) {
        for (name in factory.getNames()) {
            FACTORIES[name.lowercase()] = factory
        }
    }

    /**
     * Lookup a particle from a string.
     *
     * A particle string should look like `magic` or `rgb:00ff00`, i.e. either the
     * name of a bukkit [Particle], or a registered factory name and a key separated by
     * a colon.
     *
     * Only the first colon separates the factory name from the key, so a factory is free to
     * use colons within its own key, e.g. `dust:00ff00:2`.
     *
     * @param key The key.
     * @return The particle, or an [EmptyParticle] if invalid.
     */
    @JvmStatic
    fun lookup(key: String): SpawnableParticle {
        val args = StringUtils.parseTokens(key.lowercase())

        if (args.isEmpty()) {
            return EmptyParticle()
        }

        val split = args[0].split(":", limit = 2)

        val spawnableParticle = if (split.size == 1) {
            particleOrNull(args[0])?.let { SimpleParticle(it) } ?: EmptyParticle()
        } else {
            val name = split[0]
            val factoryKey = split[1]

            FACTORIES[name]?.create(factoryKey) ?: EmptyParticle()
        }

        if (spawnableParticle is EmptyParticle) {
            return EmptyParticle()
        }

        return spawnableParticle
    }
}
