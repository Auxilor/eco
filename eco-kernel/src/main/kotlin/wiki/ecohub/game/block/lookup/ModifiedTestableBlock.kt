package wiki.ecohub.game.block.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.CustomEntity
import java.util.function.Function
import java.util.function.Predicate

/**
 * Existing testable block with an extra function.
 *
 * @param block    The base block.
 * @param test     The test.
 * @param provider The provider to place a block.
 * @see CustomEntity
 */
open class ModifiedTestableBlock(
    block: TestableBlock,
    /**
     * The extra test applied on top of the handle.
     */
    private val test: Predicate<Block>,
    /**
     * The provider to place a block.
     */
    private val provider: Function<Location, Block>
) : TestableBlock {
    /**
     * The base block being modified.
     */
    private val handle: TestableBlock = block

    override fun matches(other: Block?): Boolean = other != null && handle.matches(other) && test.test(other)

    override fun place(location: Location): Block {
        Preconditions.checkNotNull(location.world)

        return provider.apply(location)
    }

    override fun hardness(): Float = handle.hardness()

    override fun getDrops(
        block: Block,
        tool: ItemStack?
    ): List<ItemStack>? = handle.getDrops(block, tool)

    /**
     * Get the handle.
     *
     * @return The handle.
     */
    fun getHandle(): TestableBlock = this.handle
}
