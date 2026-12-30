package wiki.ecohub.internal.spigot.proxy.v1_21_8.enchant

import net.kyori.adventure.text.Component
import net.minecraft.core.Holder
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.enchantments.Enchantment
import org.bukkit.enchantments.EnchantmentTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.enchant.CustomEnchantment
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment

/**
 * Bukkit enchantment for a custom enchantment, delegating to it.
 *
 * @property customEnchantment The custom enchantment.
 * @param holder The registry holder for the NMS enchantment.
 */
class EcoCraftEnchantment(
    val customEnchantment: CustomEnchantment,
    holder: Holder<NMSEnchantment>
) : CraftEnchantment(customEnchantment.enchantmentKey, holder.value()) {
    override fun canEnchantItem(item: ItemStack): Boolean = customEnchantment.canEnchantItem(item)

    override fun conflictsWith(other: Enchantment): Boolean = customEnchantment.conflictsWith(other)

    @Deprecated(
        message = "Custom enchantments are not translatable",
        replaceWith = ReplaceWith("this.displayName(level)")
    )
    override fun translationKey(): String = customEnchantment.translationKey

    @Deprecated(
        message = "getName is a legacy Spigot API",
        replaceWith = ReplaceWith("this.displayName(level)")
    )
    override fun getName(): String = customEnchantment.enchantmentKey.key.uppercase()

    override fun getMaxLevel(): Int = customEnchantment.maximumLevel

    override fun getStartLevel(): Int = 1

    @Deprecated(
        message = "getItemTarget is an incompatible Spigot API",
        replaceWith = ReplaceWith("this.canEnchantItem(item)")
    )
    @Suppress("DEPRECATION")
    override fun getItemTarget(): EnchantmentTarget = EnchantmentTarget.ALL

    @Deprecated(
        message = "Treasure enchantments do not exist for custom enchantments",
        replaceWith = ReplaceWith("this.isDiscoverable")
    )
    override fun isTreasure(): Boolean = !customEnchantment.isObtainableThroughEnchanting

    @Deprecated(
        message = "Curses do not exist for custom enchantments"
    )
    override fun isCursed(): Boolean = false

    override fun displayName(level: Int): Component = customEnchantment.displayName(level)

    override fun isTradeable(): Boolean = customEnchantment.isObtainableThroughTrading

    override fun isDiscoverable(): Boolean = customEnchantment.isObtainableThroughDiscovery

    override fun getMinModifiedCost(level: Int): Int = Int.MAX_VALUE

    override fun getMaxModifiedCost(level: Int): Int = Int.MAX_VALUE

    override fun equals(other: Any?): Boolean {
        return other is EcoCraftEnchantment
                && this.customEnchantment.enchantmentKey == other.customEnchantment.enchantmentKey
    }

    override fun hashCode(): Int = this.customEnchantment.enchantmentKey.hashCode()

    override fun toString(): String = "EcoCraftEnchantment(key=$key)"
}
