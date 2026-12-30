package wiki.ecohub.core.nms.item

import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.util.Vector

/**
 * Proxy for running the vanilla use of an item on a block.
 */
interface ItemUseProxy {
    /**
     * Run the vanilla use of a held item against a block face, skipping the clicked block's own use.
     *
     * @param player The player.
     * @param hand The hand holding the item.
     * @param block The block.
     * @param face The face clicked.
     * @param clickedPosition The clicked position, or null for the face centre.
     * @return If the use did something.
     */
    fun useItemOn(
        player: Player,
        hand: EquipmentSlot,
        block: Block,
        face: BlockFace,
        clickedPosition: Vector?
    ): Boolean
}
