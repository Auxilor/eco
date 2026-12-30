package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import dev.romainguy.kotlin.math.Float3
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A shape that selects entities or blocks around a location for AOE effects.
 *
 * @param T The compile data type.
 * @property id The shape ID used in config.
 */
abstract class AOEShape<T>(
    override val id: String
) : Compilable<T>() {
    /**
     * Get the living entities inside the shape, excluding the player.
     *
     * @param location The origin of the shape.
     * @param direction The direction the shape faces.
     * @param world The world.
     * @param config The shape config.
     * @param data The trigger data.
     * @param compileData The compile data.
     * @return The entities.
     */
    abstract fun getEntities(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: T
    ): Collection<LivingEntity>

    /**
     * Get the blocks inside the shape.
     *
     * @param location The origin of the shape.
     * @param direction The direction the shape faces.
     * @param world The world.
     * @param config The shape config.
     * @param data The trigger data.
     * @param compileData The compile data.
     * @return The blocks.
     */
    abstract fun getBlocks(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: T
    ): Collection<Block>
}
