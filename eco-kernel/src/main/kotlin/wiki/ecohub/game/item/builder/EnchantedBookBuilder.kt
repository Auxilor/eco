package wiki.ecohub.game.item.builder

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.materialOf
import java.util.function.Supplier

/**
 * Class to build enchanted books.
 *
 * @constructor Create a new EnchantedBookBuilder.
 */
open class EnchantedBookBuilder : AbstractItemStackBuilder<EnchantedBookBuilder>(materialOf("minecraft:enchanted_book")) {
    /**
     * Add a stored enchantment to the book.
     *
     * @param enchantment The enchantment.
     * @param level       The level.
     * @return The builder.
     */
    open fun addStoredEnchantment(
        enchantment: Enchantment,
        level: Int
    ): EnchantedBookBuilder {
        this.getBase().addStoredEnchantment(enchantment, level)
        return this
    }

    /**
     * Add a stored enchantment to the book.
     *
     * @param enchantment The enchantment.
     * @param level       The level.
     * @return The builder.
     */
    open fun addStoredEnchantment(
        enchantment: Supplier<Enchantment>,
        level: Supplier<Int>
    ): EnchantedBookBuilder = this.addStoredEnchantment(enchantment.get(), level.get())
}
