package wiki.ecohub.game.block

import org.bukkit.block.Block
import org.bukkit.block.data.BlockData
import java.util.Objects

/**
 * A block, its data when it was hashed, and its hash.
 */
class HashedBlock private constructor(
    /**
     * The block.
     */
    val block: Block,

    private val data: BlockData,

    /**
     * The hash.
     */
    val hash: Int
) {
    override fun hashCode(): Int = this.hash

    override fun equals(other: Any?): Boolean {
        if (other !is HashedBlock) {
            return false
        }

        return other.hash == this.hash
                && other.block.world.name == this.block.world.name
                && other.block.x == this.block.x
                && other.block.y == this.block.y
                && other.block.z == this.block.z
                && other.data == this.data
    }

    /**
     * Factory for hashed blocks.
     */
    companion object {
        /**
         * Hashed block from a block.
         *
         * @param block The block.
         * @return The hashed block.
         */
        @JvmStatic
        fun from(block: Block): HashedBlock {
            val data = block.blockData
            val hash = Objects.hash(block.world.name, block.x, block.y, block.z, data)

            return HashedBlock(block = block, data = data, hash = hash)
        }
    }
}
