package wiki.ecohub.game.item

import org.bukkit.inventory.ItemFlag

/**
 * Reads and writes the item flags and repair cost of an item quickly.
 */
interface FastItemFlags {
    /**
     * Set the rework penalty.
     *
     * @param cost The rework penalty to set.
     */
    fun setRepairCost(cost: Int)

    /**
     * Get the rework penalty.
     *
     * @return The rework penalty found on the item.
     */
    fun getRepairCost(): Int

    /**
     * Add ItemFlags, hiding the corresponding parts of the tooltip.
     *
     * @param hideFlags The flags.
     */
    fun addItemFlags(vararg hideFlags: ItemFlag)

    /**
     * Remove ItemFlags, showing the corresponding parts of the tooltip again.
     *
     * @param hideFlags The flags.
     */
    fun removeItemFlags(vararg hideFlags: ItemFlag)

    /**
     * Get the ItemFlags currently set on the item.
     *
     * @return The flags.
     */
    fun getItemFlags(): Set<ItemFlag>

    /**
     * Test the item for a flag.
     *
     * @param flag The flag.
     * @return If the flag is present.
     */
    fun hasItemFlag(flag: ItemFlag): Boolean
}
