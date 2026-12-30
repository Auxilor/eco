package wiki.ecohub.game.particle
/**
 * Create particles.
 */
interface ParticleFactory {
    /**
     * Get the names (how the particle looks in lookup strings).
     *
     * For example, for RGB particles this would be 'rgb', 'color', etc.
     *
     * @return The allowed names.
     */
    fun getNames(): List<String>

    /**
     * Create the particle.
     *
     * The key is the part of a lookup string after the colon, e.g. for `rgb:00ff00`
     * the key would be `00ff00`.
     *
     * @param key The key.
     * @return The particle, or null if the key is invalid.
     */
    fun create(key: String): SpawnableParticle?
}
