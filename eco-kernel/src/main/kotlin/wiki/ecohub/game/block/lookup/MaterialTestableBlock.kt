package wiki.ecohub.game.block.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import wiki.ecohub.game.block.Blocks

/**
 * A testable block for vanilla materials.
 *
 * @property material The material.
 */
open class MaterialTestableBlock(
    /**
     * The block type.
     */
    @JvmField
    protected val material: Material
) : TestableBlock {
    override fun matches(other: Block?): Boolean {
        if (other == null || other.type != material) {
            return false
        }

        return !Blocks.isCustomBlock(other)
    }

    override fun place(location: Location): Block {
        Preconditions.checkNotNull(location.world)

        val block = location.block
        block.setType(material)

        return block
    }

    /**
     * Get the material.
     *
     * @return The material.
     */
    fun getMaterial(): Material = this.material

}
