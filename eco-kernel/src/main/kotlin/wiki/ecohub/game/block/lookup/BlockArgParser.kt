package wiki.ecohub.game.block.lookup

import org.bukkit.block.data.BlockData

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
}
