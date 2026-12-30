package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import wiki.ecohub.game.item.materialOf

/**
 * Blocks that break along with a broken block, such as the rest of a sugar
 * cane, bamboo, kelp, vine or chorus plant.
 */
internal object BlockCascades {
    private sealed interface CascadeStrategy {
        val direction: BlockFace

        fun collect(source: Block): List<Block>
    }

    private class ColumnCascade(
        private val materials: Set<Material>,
        override val direction: BlockFace
    ) : CascadeStrategy {
        override fun collect(source: Block): List<Block> {
            val out = mutableListOf(source)
            var current = source.getRelative(direction)
            while (current.type in materials) {
                out.add(current)
                current = current.getRelative(direction)
            }
            return out
        }
    }

    private class ConnectedCascade(
        private val materials: Set<Material>
    ) : CascadeStrategy {
        override val direction = BlockFace.UP

        private val faces = arrayOf(
            BlockFace.UP, BlockFace.DOWN,
            BlockFace.NORTH, BlockFace.SOUTH,
            BlockFace.EAST, BlockFace.WEST
        )

        override fun collect(source: Block): List<Block> {
            val out = mutableListOf<Block>()
            val visited = HashSet<Block>()
            val queue = ArrayDeque<Block>()
            queue.add(source)
            visited.add(source)
            while (queue.isNotEmpty()) {
                val block = queue.removeFirst()
                out.add(block)
                for (face in faces) {
                    val neighbour = block.getRelative(face)
                    if (neighbour.type in materials && visited.add(neighbour)) {
                        queue.add(neighbour)
                    }
                }
            }
            return out
        }
    }

    private val strategyByMaterial: Map<Material, CascadeStrategy> = buildMap {
        val sugarCane = ColumnCascade(setOf(materialOf("minecraft:sugar_cane")), BlockFace.UP)
        put(materialOf("minecraft:sugar_cane"), sugarCane)

        val bamboo = ColumnCascade(
            setOf(materialOf("minecraft:bamboo"), materialOf("minecraft:bamboo_sapling")),
            BlockFace.UP
        )
        put(materialOf("minecraft:bamboo"), bamboo)
        put(materialOf("minecraft:bamboo_sapling"), bamboo)

        val cactus = ColumnCascade(setOf(materialOf("minecraft:cactus")), BlockFace.UP)
        put(materialOf("minecraft:cactus"), cactus)

        val kelp = ColumnCascade(
            setOf(materialOf("minecraft:kelp"), materialOf("minecraft:kelp_plant")),
            BlockFace.UP
        )
        put(materialOf("minecraft:kelp"), kelp)
        put(materialOf("minecraft:kelp_plant"), kelp)

        val twistingVines = ColumnCascade(
            setOf(materialOf("minecraft:twisting_vines"), materialOf("minecraft:twisting_vines_plant")),
            BlockFace.UP
        )
        put(materialOf("minecraft:twisting_vines"), twistingVines)
        put(materialOf("minecraft:twisting_vines_plant"), twistingVines)

        val weepingVines = ColumnCascade(
            setOf(materialOf("minecraft:weeping_vines"), materialOf("minecraft:weeping_vines_plant")),
            BlockFace.DOWN
        )
        put(materialOf("minecraft:weeping_vines"), weepingVines)
        put(materialOf("minecraft:weeping_vines_plant"), weepingVines)

        val caveVines = ColumnCascade(
            setOf(materialOf("minecraft:cave_vines"), materialOf("minecraft:cave_vines_plant")),
            BlockFace.DOWN
        )
        put(materialOf("minecraft:cave_vines"), caveVines)
        put(materialOf("minecraft:cave_vines_plant"), caveVines)

        val chorus = ConnectedCascade(
            setOf(materialOf("minecraft:chorus_plant"), materialOf("minecraft:chorus_flower"))
        )
        put(materialOf("minecraft:chorus_plant"), chorus)
        put(materialOf("minecraft:chorus_flower"), chorus)
    }

    /**
     * The cascade started by breaking [source], [source] first, or an empty
     * list when [source] is not a cascading block.
     */
    fun collect(source: Block): List<Block> =
        strategyByMaterial[source.type]?.collect(source).orEmpty()

    /**
     * The blocks that break because [broken] broke, without [broken] itself:
     * the rest of its cascade, or the plant resting on or hanging from it.
     */
    fun dependents(broken: Block): List<Block> {
        if (broken.type in strategyByMaterial) {
            return collect(broken).drop(1)
        }

        return listOf(BlockFace.UP, BlockFace.DOWN).flatMap { face ->
            val neighbour = broken.getRelative(face)
            strategyByMaterial[neighbour.type]
                ?.takeIf { it.direction == face }
                ?.collect(neighbour)
                .orEmpty()
        }
    }
}
