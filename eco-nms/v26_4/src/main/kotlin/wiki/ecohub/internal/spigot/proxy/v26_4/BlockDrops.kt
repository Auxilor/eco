package wiki.ecohub.internal.spigot.proxy.v26_4

import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import org.bukkit.Location
import org.bukkit.block.data.BlockData
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.craftbukkit.block.data.CraftBlockData
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.block.BlockDropsProxy
import wiki.ecohub.internal.spigot.proxy.v26_3.common.asBukkitStack
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * Same as the shared implementation, except 26.4 removed the `getDrops` without an entity and a tool.
 */
class BlockDrops : BlockDropsProxy {
    override fun getDrops(blockData: BlockData, location: Location): List<ItemStack> =
        Block.getDrops(
            (blockData as CraftBlockData).state,
            (location.world as CraftWorld).handle,
            BlockPos(location.blockX, location.blockY, location.blockZ),
            null,
            null,
            NMSItemStack.EMPTY
        ).map { it.asBukkitStack() }
}
