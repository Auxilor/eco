package wiki.ecohub.plugin

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.Eco
import wiki.ecohub.core.EcoEnchantmentApi
import wiki.ecohub.core.nms.item.EnchantmentRegistryProxy
import wiki.ecohub.game.item.enchant.CustomEnchantment
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides

/**
 * Registers custom enchantments through the NMS proxies.
 */
internal object SpigotEnchantments : EcoEnchantmentApi {
    private val ecoPlugin
        get() = Eco.get().getEcoPlugin()

    override fun unfreezeEnchantmentRegistry() {
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).unfreeze()
    }

    override fun freezeEnchantmentRegistry() {
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).freeze()
    }

    override fun registerCustomEnchantment(enchantment: CustomEnchantment) =
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).register(enchantment)

    override fun unregisterCustomEnchantment(enchantment: CustomEnchantment) {
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).unregister(enchantment)
    }

    override fun setVanillaEnchantmentOverrides(overrides: VanillaEnchantmentOverrides?) {
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).setVanillaOverrides(overrides)
    }

    override fun getCustomEnchantment(enchantment: Enchantment) =
        ecoPlugin.getProxy(EnchantmentRegistryProxy::class.java).getCustomEnchantment(enchantment)
}
