package wiki.ecohub.core

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.enchant.CustomEnchantment
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides

/**
 * Registers custom enchantments.
 */
interface EcoEnchantmentApi {
    /**
     * Unfreeze the enchantment registry and route bukkit lookups through eco.
     */
    fun unfreezeEnchantmentRegistry()

    /**
     * Freeze the enchantment registry.
     */
    fun freezeEnchantmentRegistry()

    /**
     * Register a custom enchantment.
     *
     * @param enchantment The enchantment.
     * @return The bukkit enchantment.
     */
    fun registerCustomEnchantment(enchantment: CustomEnchantment): Enchantment

    /**
     * Stop bukkit lookups resolving to a custom enchantment.
     *
     * @param enchantment The enchantment.
     */
    fun unregisterCustomEnchantment(enchantment: CustomEnchantment)

    /**
     * Set the overrides for vanilla enchantments.
     *
     * @param overrides The overrides, or null to clear them.
     */
    fun setVanillaEnchantmentOverrides(overrides: VanillaEnchantmentOverrides?)

    /**
     * Get the custom enchantment behind a bukkit enchantment.
     *
     * @param enchantment The bukkit enchantment.
     * @return The custom enchantment, or null if it isn't one.
     */
    fun getCustomEnchantment(enchantment: Enchantment): CustomEnchantment?
}
