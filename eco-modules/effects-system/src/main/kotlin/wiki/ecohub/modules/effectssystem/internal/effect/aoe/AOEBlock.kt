package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import dev.romainguy.kotlin.math.Float3
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A single AOE config block: the shape to select entities with and the effects config to run on them.
 *
 * @param T The type of the compile data.
 * @property shape The shape this block selects with.
 * @property config The config of the block.
 * @property compileData The data compiled from the config.
 */
class AOEBlock<T>(
    val shape: AOEShape<T>,
    override val config: Config,
    override val compileData: T
) : Compiled<T> {
    /**
     * Get the living entities inside the shape with this block's config.
     *
     * @param location The origin of the shape.
     * @param direction The direction the shape faces.
     * @param world The world.
     * @param data The trigger data.
     * @return The entities.
     */
    fun getEntities(
        location: Float3,
        direction: Float3,
        world: World,
        data: TriggerData
    ): Collection<LivingEntity> = shape.getEntities(location, direction, world, config, data, compileData)

    /**
     * Get the blocks inside the shape with this block's config.
     *
     * @param location The origin of the shape.
     * @param direction The direction the shape faces.
     * @param world The world.
     * @param data The trigger data.
     * @return The blocks.
     */
    fun getBlocks(
        location: Float3,
        direction: Float3,
        world: World,
        data: TriggerData
    ): Collection<Block> = shape.getBlocks(location, direction, world, config, data, compileData)
}
