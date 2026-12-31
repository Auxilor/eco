package wiki.ecohub.game.block.lookup

import org.bukkit.block.data.BlockData
import wiki.ecohub.game.block.CustomBlock

/**
 * An argument parser that should generate a test for a block, along with a
 * modifier to apply to blocks created by [TestableBlock.place].
 */
interface BlockArgParser {
    /**
     * Parse the arguments.
     *
     * @param args      The arguments.
     * @param blockData The block data of the base block, used to determine whether
     *                  the arguments apply.
     * @return The parse result, or null if none of the arguments applied to this parser.
     */
    fun parseArguments(
        args: Array<out String>,
        blockData: BlockData
    ): BlockArgParseResult?

    /**
     * Parse the arguments of a custom block, such as `ecomobs:zombie_spawner count:6`.
     *
     * Block data says nothing about a custom block, so by default no arguments apply to one.
     *
     * @param args  The arguments.
     * @param block The custom block.
     * @return The parse result, or null if none of the arguments applied to this parser.
     */
    fun parseCustomArguments(
        args: Array<out String>,
        block: CustomBlock
    ): BlockArgParseResult? = null
}
