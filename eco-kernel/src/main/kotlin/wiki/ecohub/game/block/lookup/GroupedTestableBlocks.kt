package wiki.ecohub.game.block.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import wiki.ecohub.math.NumberUtils

/**
 * A group of testable blocks.
 *
 * @param children The children.
 */
open class GroupedTestableBlocks(
    /**
     * The children.
     */
    private val children: Collection<TestableBlock>
) : TestableBlock {
    init {
        Preconditions.checkArgument(children.isNotEmpty(), "Group must have at least one child!")
    }

    override fun matches(other: Block?): Boolean {
        for (child in children) {
            if (child.matches(other)) {
                return true
            }
        }

        return false
    }

    override fun place(location: Location): Block {
        return ArrayList(children)[NumberUtils.randInt(min = 0, max = children.size - 1)]
            .place(location)
    }

    override fun getDrops(
        block: Block,
        tool: ItemStack?
    ): List<ItemStack>? {
        for (child in children) {
            if (child.matches(block)) {
                return child.getDrops(block, tool)
            }
        }

        return null
    }

    /**
     * Get the children.
     *
     * @return The children.
     */
    fun getChildren(): Collection<TestableBlock> = ArrayList(children)
}
