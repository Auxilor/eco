package wiki.ecohub.game.block.lookup

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.lookup.Testable

/**
 * A block with a test.
 */
interface TestableBlock : Testable<Block> {
    /**
     * If a Block matches the test.
     *
     * @param other The other block.
     * @return If the block matches.
     */
    override fun matches(other: Block?): Boolean

    /**
     * Place the block.
     *
     * @param location The location.
     * @return The block.
     */
    fun place(location: Location): Block

    /**
     * If a block matching this test should be marked as a custom block.
     *
     * This is true by default for backwards compatibility reasons.
     *
     * @return If the block should be marked as custom.
     */
    fun shouldMarkAsCustom(): Boolean = true

    /**
     * The hardness of this block as defined by the custom block plugin, or -1 if unknown.
     *
     * A return value of -1 means fall back to [Block.getType]'s
     * [Material.getHardness] for hardness comparisons.
     *
     * @return The hardness, or -1 if not provided.
     */
    fun hardness(): Float = -1f

    /**
     * The items this block drops when broken with a tool, as the custom block plugin rolls them.
     *
     * Custom block plugins hand out their own drops when a player breaks a block, so anything
     * that breaks blocks without a player, like a minion, asks here instead of using
     * [Block.getDrops].
     *
     * @param block The block in the world, which must match this test.
     * @param tool  The tool used, or null for none.
     * @return The drops, or null if the block uses its vanilla drops.
     */
    fun getDrops(
        block: Block,
        tool: ItemStack?
    ): List<ItemStack>? = null
}
