package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compilable
import java.util.Objects
import kotlin.reflect.KClass

/**
 * A particle shape: the locations an effect spawns particles at each tick, configured by `particle_args`.
 *
 * @param T The compile data type.
 * @property id The ID, used as the `animation` config value.
 */
open class ParticleShape<T>(
    override val id: String
) : Compilable<T>() {
    /**
     * A documentation-only DTO describing the keys of the particle_args subsection for this
     * animation, in the same way as ArgumentMeta.Regular.schema. Non-null properties are
     * required keys, nullable properties are optional keys; KDoc `@property` lines supply
     * per-key descriptions.
     *
     * particle_args is a single subsection whose keys depend on the chosen animation, so each
     * animation declares its own schema rather than the effect declaring one for all of them.
     * The wiki parser reads this class from source — it is never instantiated at runtime.
     */
    open val schema: KClass<*>? = null

    /**
     * Get the particle locations with a 2D direction.
     *
     * This method exists for backwards compatibility.
     */
    open fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        config: Config,
        player: Player,
        compileData: T
    ): Collection<Float3> = emptySet()

    /**
     * Get the particle locations with a 3D direction.
     */
    open fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float3,
        location: Float3,
        config: Config,
        player: Player,
        compileData: T
    ): Collection<Float3> = emptySet()

    /**
     * Whether to stop drawing, with a 2D direction.
     *
     * @param tick The tick of the shape.
     * @param entityLocation The location of the entity.
     * @param entityDirection The entity's direction.
     * @param location The anchor location.
     * @param lastLocation A particle location drawn this tick.
     * @param config The `particle_args` config.
     * @param player The player.
     * @param compileData The compile data.
     * @return If the shape should stop.
     */
    open fun shouldStopTicking(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        lastLocation: Float3,
        config: Config,
        player: Player,
        compileData: T
    ): Boolean = false

    /**
     * Whether to stop drawing, given the entity the shape plays on.
     *
     * @param tick The tick of the shape.
     * @param entityLocation The location of the entity.
     * @param entityDirection The entity's direction.
     * @param location The anchor location.
     * @param lastLocation A particle location drawn this tick.
     * @param config The `particle_args` config.
     * @param player The player.
     * @param entity The entity the shape plays on.
     * @param compileData The compile data.
     * @return If the shape should stop.
     */
    open fun shouldStopTicking(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        lastLocation: Float3,
        config: Config,
        player: Player,
        entity: Entity,
        compileData: T
    ): Boolean = false

    override fun equals(other: Any?): Boolean {
        if (other !is ParticleShape<*>) {
            return false
        }

        return this.id == other.id
    }

    override fun hashCode(): Int = Objects.hash(this.id)
}
