@file:JvmName("ItemBuilderExtensions")

package wiki.ecohub.game.item.builder

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.modify

/**
 * Modify the receiver's [TestableItem.getItem] with a builder.
 *
 * @param builder The builder.
 * @return The modified item.
 */
fun TestableItem.modify(builder: ItemBuilder.() -> Unit): ItemStack =
    this.getItem().modify(builder)
