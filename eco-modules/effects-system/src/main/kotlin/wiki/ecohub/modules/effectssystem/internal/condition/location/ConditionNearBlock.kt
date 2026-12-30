package wiki.ecohub.modules.effectssystem.internal.condition.location

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.materialOrNull
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

private const val CHUNK_SHIFT = 4

/**
 * Passes when a block of the specified type is found within a cubic radius of the entity.
 *
 * Registered as the `near_block` condition. Reads `block` and `radius`.
 */
object ConditionNearBlock : Condition<NoCompileData>("near_block") {
    override val description = "Passes when a block of the specified type is found within a cubic radius of the entity."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block type!",
            description = "The block type to search for.",
            type = ArgType.BLOCK
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius of the cube around the entity to search within.",
            type = ArgType.INT
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.get<LivingEntity>()?.location ?: return false
        val world = location.world ?: return false
        val radius = config.getInt("radius")
        val targetMaterial = materialOrNull(config.getString("block").uppercase()) ?: return false
        val minY = (location.blockY - radius).coerceAtLeast(world.minHeight)
        val maxY = (location.blockY + radius).coerceAtMost(world.maxHeight - 1)
        val areaReachable = location.isReachable(radius.toDouble())
        val reachableChunks = HashMap<Pair<Int, Int>, Boolean>()

        for (y in minY..maxY) {
            for (x in location.blockX - radius..location.blockX + radius) {
                for (z in location.blockZ - radius..location.blockZ + radius) {
                    val reachable = areaReachable || reachableChunks.getOrPut(chunkOf(x, z)) {
                        blockLocation(world, x, y, z).isReachable()
                    }

                    if (reachable && world.getType(x, y, z) == targetMaterial) {
                        return true
                    }
                }
            }
        }

        return false
    }

    private fun blockLocation(world: World, x: Int, y: Int, z: Int) =
        Location(world, x.toDouble(), y.toDouble(), z.toDouble())

    private fun chunkOf(x: Int, z: Int) = Pair(first = x shr CHUNK_SHIFT, second = z shr CHUNK_SHIFT)
}
