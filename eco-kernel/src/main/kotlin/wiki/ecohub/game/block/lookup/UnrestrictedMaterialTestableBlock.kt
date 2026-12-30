package wiki.ecohub.game.block.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block

/**
 * Same as [MaterialTestableBlock], but doesn't filter out custom blocks.
 *
 * @param material The material.
 */
open class UnrestrictedMaterialTestableBlock(
    material: Material
) : MaterialTestableBlock(material) {
    override fun matches(other: Block?): Boolean = other != null && other.type == material

    override fun place(location: Location): Block {
        Preconditions.checkNotNull(location.world)

        val block = location.world.getBlockAt(location)
        block.setType(material)

        return block
    }
}
