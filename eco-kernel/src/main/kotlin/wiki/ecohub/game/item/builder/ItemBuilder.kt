package wiki.ecohub.game.item.builder

import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import java.util.function.Supplier

/**
 * Interface for all item builders.
 */
interface ItemBuilder : ItemTextBuilder, ItemDataBuilder {
    /**
     * Set the ItemStack amount.
     *
     * @param amount The amount.
     * @return The builder.
     */
    fun setAmount(amount: Int): ItemBuilder

    /**
     * Set the ItemStack amount.
     *
     * @param amount The amount.
     * @return The builder.
     */
    fun setAmount(amount: Supplier<out Int?>): ItemBuilder

    /**
     * Add an enchantment to the item.
     *
     * @param enchantment The enchantment.
     * @param level       The level.
     * @return The builder.
     */
    fun addEnchantment(
        enchantment: Enchantment?,
        level: Int
    ): ItemBuilder

    /**
     * Add an enchantment to the item.
     *
     * @param enchantment The enchantment.
     * @param level       The level.
     * @return The builder.
     */
    fun addEnchantment(
        enchantment: Supplier<Enchantment>,
        level: Supplier<Int>
    ): ItemBuilder

    /**
     * Build the item.
     *
     * @return The item.
     */
    fun build(): ItemStack
}
