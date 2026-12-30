package wiki.ecohub.core.nms.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Proxy for converting items to and from SNBT.
 */
interface SNBTConverterProxy {
    /**
     * Convert an item to SNBT.
     *
     * @param itemStack The item.
     * @return The SNBT.
     */
    fun toSNBT(itemStack: ItemStack): String
    /**
     * Parse an item from SNBT.
     *
     * @param snbt The SNBT.
     * @return The item, or null if the SNBT is invalid.
     */
    fun fromSNBT(snbt: String): ItemStack?
    /**
     * Parse a testable item from SNBT.
     *
     * @param snbt The SNBT.
     * @return The testable item, or an empty one if the SNBT is invalid.
     */
    fun makeSNBTTestable(snbt: String): TestableItem
}
