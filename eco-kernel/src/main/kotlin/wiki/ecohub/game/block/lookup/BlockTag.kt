package wiki.ecohub.game.block.lookup

import org.bukkit.Location
import org.bukkit.block.Block
import wiki.ecohub.game.lookup.LookupTag

/**
 * A group of blocks that share a common trait.
 */
interface BlockTag : LookupTag<TestableBlock> {
    /**
     * Check if a block matches the tag.
     *
     * @param block The block to check.
     * @return If the block matches the tag.
     */
    fun matches(block: Block): Boolean

    /**
     * Convert this tag to a testable block.
     *
     * @return The testable block.
     */
    override fun toTestable(): TestableBlock {
        return object : TestableBlock {
            override fun matches(other: Block?): Boolean = other != null && this@BlockTag.matches(other)

            override fun place(location: Location): Block = location.block

            override fun toString(): String = "BlockTagTestableBlock{tag=${this@BlockTag.getIdentifier()}}"
        }
    }
}
