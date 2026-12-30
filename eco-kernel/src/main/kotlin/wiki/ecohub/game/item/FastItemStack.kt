@file:JvmName("FastItemStackExtensions")

package wiki.ecohub.game.item

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataHolder
import wiki.ecohub.core.Eco

/**
 * FastItemStack contains methods to modify and read items faster than in default bukkit.
 *
 * A FastItemStack wraps an existing [ItemStack] and operates on its underlying NMS handle,
 * avoiding the cost of creating and applying ItemMeta. Every mutating method writes back to the
 * wrapped ItemStack immediately, so there is no explicit "save" step; the wrapped stack is the
 * same instance returned by [unwrap]. The [PersistentDataContainer] returned by
 * [PersistentDataHolder.getPersistentDataContainer] also writes back on every change.
 */
interface FastItemStack :
    PersistentDataHolder,
    FastItemEnchants,
    FastItemText,
    FastItemFlags {
    /**
     * Get the base NBT tag (Not PublicBukkitValues, the base) as a PersistentDataContainer.
     *
     * The returned PersistentDataContainer will not modify the item until the tag is set.
     *
     * @return The base NBT tag.
     * @throws UnsupportedOperationException Always, on 1.20.5 and above.
     */
    @Deprecated("Items are now component-based.")
    fun getBaseTag(): PersistentDataContainer {
        throw UnsupportedOperationException("Not supported in 1.20.5+")
    }

    /**
     * Set the base NBT tag (Not PublicBukkitValues, the base) from a PersistentDataContainer.
     *
     * @param container The PersistentDataContainer.
     * @throws UnsupportedOperationException Always, on 1.20.5 and above.
     */
    @Deprecated("Items are now component-based.")
    fun setBaseTag(container: PersistentDataContainer?) {
        throw UnsupportedOperationException("Not supported in 1.20.5+")
    }

    /**
     * Get the type of the item.
     *
     * @return The type.
     */
    fun getType(): Material

    /**
     * Set the type of the item.
     *
     * @param material The type.
     */
    fun setType(material: Material)

    /**
     * Get the amount of the item.
     *
     * @return The amount.
     */
    fun getAmount(): Int

    /**
     * Set the amount of the item.
     *
     * @param amount The amount.
     */
    fun setAmount(amount: Int)

    /**
     * Get the custom model data.
     *
     * Custom model data is no longer integer-based since 1.21.3, so this returns null there.
     *
     * @return The data, or null if none.
     */
    fun getCustomModelData(): Int?

    /**
     * Set the custom model data.
     *
     * Custom model data is no longer integer-based since 1.21.3, so only removal (passing null)
     * has an effect there.
     *
     * @param data The data, null to remove.
     */
    fun setCustomModelData(data: Int?)

    /**
     * Get the Bukkit ItemStack again.
     *
     * This is the same instance that was wrapped, already carrying every change made through
     * this FastItemStack.
     *
     * @return The ItemStack.
     */
    fun unwrap(): ItemStack

    /**
     * Factory for fast item stacks.
     */
    companion object {
        /**
         * Wrap an ItemStack to create a FastItemStack.
         *
         * The wrapped ItemStack is modified in place by this FastItemStack.
         *
         * @param itemStack The ItemStack, null to wrap a new [Material.AIR] stack instead.
         * @return The FastItemStack.
         */
        @JvmStatic
        fun wrap(itemStack: ItemStack?): FastItemStack = Eco.get().createFastItemStack(itemStack ?: ItemStack(Material.AIR))
    }
}
