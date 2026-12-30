package wiki.ecohub.game.block.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.block.Block

/**
 * Empty block.
 */
open class EmptyTestableBlock : TestableBlock {
    override fun matches(other: Block?): Boolean = false

    override fun place(location: Location): Block {
        Preconditions.checkNotNull(location.world)

        return location.block
    }
}
