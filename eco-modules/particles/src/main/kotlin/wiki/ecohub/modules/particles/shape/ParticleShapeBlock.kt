package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compiled

/**
 * A single animation config block.
 */
class ParticleShapeBlock<T>(
    /**
     * The shape.
     */
    val animation: ParticleShape<T>,
    override val config: Config,
    override val compileData: T
) : Compiled<T> {
    /**
     * Get the particle locations at a tick, from both the 2D and 3D direction forms of the shape.
     *
     * @param tick The tick of the shape.
     * @param entityLocation The location of the entity.
     * @param entityDirection The entity's 2D direction.
     * @param location The anchor location.
     * @param player The player.
     * @param entityDirectionFloat3 The entity's 3D direction.
     * @return The locations.
     */
    fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        player: Player,
        entityDirectionFloat3: Float3
    ): Collection<Float3> =
        animation.getParticleLocations(
            tick,
            entityLocation,
            entityDirection,
            location,
            config,
            player,
            compileData,
        ) + animation.getParticleLocations(
            tick,
            entityLocation,
            entityDirectionFloat3,
            location,
            config,
            player,
            compileData,
        )

    /**
     * Whether to stop drawing, if either form of the shape says so.
     *
     * @param tick The tick of the shape.
     * @param entityLocation The location of the entity.
     * @param entityDirection The entity's 2D direction.
     * @param location The anchor location.
     * @param lastLocation A particle location drawn this tick.
     * @param player The player.
     * @param entity The entity the shape plays on.
     * @return If the shape should stop.
     */
    fun shouldStopTicking(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        lastLocation: Float3,
        player: Player,
        entity: Entity
    ): Boolean = animation.shouldStopTicking(
        tick,
        entityLocation,
        entityDirection,
        location,
        lastLocation,
        config,
        player,
        compileData
    ) || animation.shouldStopTicking(
        tick,
        entityLocation,
        entityDirection,
        location,
        lastLocation,
        config,
        player,
        entity,
        compileData
    )
}
