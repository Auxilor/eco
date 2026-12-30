package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import org.bukkit.Location
import org.bukkit.block.data.BlockData
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.craftbukkit.block.data.CraftBlockData
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.block.BlockDropsProxy
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack

/**
 * This version's [BlockDropsProxy], reading drops from the block state's loot table.
 */
class BlockDrops : BlockDropsProxy {
    override fun getDrops(blockData: BlockData, location: Location): List<ItemStack> =
        Block.getDrops(
            (blockData as CraftBlockData).state,
            (location.world as CraftWorld).handle,
            BlockPos(location.blockX, location.blockY, location.blockZ),
            null
        ).map { it.asBukkitStack() }
}
