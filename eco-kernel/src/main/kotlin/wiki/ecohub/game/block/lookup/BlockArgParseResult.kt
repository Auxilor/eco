package wiki.ecohub.game.block.lookup

import org.bukkit.block.Block
import wiki.ecohub.game.entity.lookup.EntityArgParser
import java.util.function.Consumer
import java.util.function.Predicate

/**
 * The result of parsing block lookup arguments.
 *
 * @property test     The test for the block.
 * @property modifier The modifier to apply to the block.
 * @see EntityArgParser
 */
data class BlockArgParseResult(
    val test: Predicate<Block>,
    val modifier: Consumer<Block>
)
