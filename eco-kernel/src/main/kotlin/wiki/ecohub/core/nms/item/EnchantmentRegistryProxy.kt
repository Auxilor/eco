package wiki.ecohub.core.nms.item

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.enchant.CustomEnchantment
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides

/**
 * Proxy for registering custom enchantments in the server registry.
 */
interface EnchantmentRegistryProxy {
    /**
     * Unfreeze the enchantment registry so it can be changed.
     */
    fun unfreeze()

    /**
     * Freeze the enchantment registry again.
     */
    fun freeze()

    /**
     * Register a custom enchantment.
     *
     * @param enchantment The custom enchantment.
     * @return The bukkit enchantment.
     */
    fun register(enchantment: CustomEnchantment): Enchantment

    /**
     * Unregister a custom enchantment.
     *
     * @param enchantment The custom enchantment.
     */
    fun unregister(enchantment: CustomEnchantment)

    /**
     * Set the overrides applied to vanilla enchantments.
     *
     * @param overrides The overrides, or null for none.
     */
    fun setVanillaOverrides(overrides: VanillaEnchantmentOverrides?)

    /**
     * Get the custom enchantment behind a bukkit enchantment.
     *
     * @param enchantment The bukkit enchantment.
     * @return The custom enchantment, or null if it is not one.
     */
    fun getCustomEnchantment(enchantment: Enchantment): CustomEnchantment?
}
