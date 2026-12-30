package wiki.ecohub.game.block

import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.lookup.LookupProvider

/**
 * A provider of blocks for one namespace, registered with [Blocks.registerProvider].
 *
 * @see LookupProvider
 */
typealias BlockProvider = LookupProvider<TestableBlock>
