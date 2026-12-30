package wiki.ecohub.core.nms.block

import org.bukkit.Location
import org.bukkit.block.data.BlockData
import org.bukkit.inventory.ItemStack

/**
 * Proxy for rolling block loot tables.
 */
interface BlockDropsProxy {
    /**
     * What a block of [blockData] at [location] drops when broken with no tool, rolled from its
     * loot table without changing the world.
     */
    fun getDrops(blockData: BlockData, location: Location): List<ItemStack>
}
