package wiki.ecohub.game.item

import org.bukkit.enchantments.Enchantment

/**
 * Reads the enchantments of an item quickly.
 */
interface FastItemEnchants {
    /**
     * Get all enchantments on an item.
     * Does not account for stored enchants.
     *
     * @return A map of all enchantments.
     */
    fun getEnchants(): Map<Enchantment, Int> = getEnchants(false)

    /**
     * Get all enchantments on an item.
     *
     * If stored enchantments are accounted for, an enchantment present both normally and stored
     * is reported at the higher of the two levels.
     *
     * @param checkStored If stored enchantments should be accounted for.
     * @return A map of all enchantments.
     */
    fun getEnchants(checkStored: Boolean): Map<Enchantment, Int>

    /**
     * Get the level of an enchantment.
     *
     * @param enchantment The enchantment.
     * @return The enchantment level, or 0 if not found.
     */
    fun getEnchantmentLevel(enchantment: Enchantment): Int = getEnchantmentLevel(enchantment, false)

    /**
     * Get the level of an enchantment.
     *
     * @param enchantment The enchantment.
     * @param checkStored If the stored NBT should also be checked.
     * @return The enchantment level, or 0 if not found.
     */
    fun getEnchantmentLevel(
        enchantment: Enchantment,
        checkStored: Boolean
    ): Int
}
