package wiki.ecohub.game.block

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.block.lookup.TestableBlock
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Predicate

/**
 * A custom block has 3 components.
 *
 * - The key to identify it
 * - The test to check if any block is this custom block
 * - The supplier to spawn the custom [Block]
 *
 * @param key      The block key.
 * @param test     The test.
 * @param provider The provider to spawn the block.
 * @param hardness The hardness, or -1 if not provided by the plugin.
 * @param drops    Rolls the drops for a block and tool (tool may be null), or null for vanilla drops.
 */
open class CustomBlock @JvmOverloads constructor(
    /**
     * The key.
     */
    private val key: NamespacedKey,

    /**
     * The test for block to pass.
     */
    private val test: Predicate<Block>,

    /**
     * The provider to spawn the block.
     */
    private val provider: Function<Location, Block>,

    /**
     * The hardness as defined by the custom block plugin, or -1 if unknown.
     */
    private val hardness: Float = -1f,

    /**
     * The drops as rolled by the custom block plugin, or null for vanilla drops.
     */
    private val drops: BiFunction<Block, ItemStack?, List<ItemStack>?>? = null
) : TestableBlock {
    override fun matches(other: Block?): Boolean {
        if (other == null) {
            return false
        }

        return test.test(other)
    }

    override fun hardness(): Float = this.hardness

    override fun getDrops(
        block: Block,
        tool: ItemStack?
    ): List<ItemStack>? {
        if (drops == null) {
            return null
        }

        return drops.apply(block, tool)
    }

    override fun place(location: Location): Block {
        Preconditions.checkNotNull(location.world)

        return provider.apply(location)
    }

    /**
     * Register the block.
     */
    fun register() {
        Blocks.registerCustom(this.getKey(), this)
    }

    /**
     * Get the key.
     *
     * @return The key.
     */
    fun getKey(): NamespacedKey = this.key
}
