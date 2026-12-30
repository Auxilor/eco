package wiki.ecohub.game.item.builder

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Builder for any item stack.
 */
open class ItemStackBuilder : AbstractItemStackBuilder<ItemStackBuilder> {
    /**
     * Create a new ItemStackBuilder.
     *
     * @param material The material.
     */
    constructor(material: Material) : super(material)

    /**
     * Create a new ItemStackBuilder to modify an existing item.
     *
     * @param base The ItemStack to start with.
     */
    constructor(base: ItemStack) : super(base)

    /**
     * Create a new ItemStackBuilder to modify an existing item.
     *
     * @param item The item to start with.
     */
    constructor(item: TestableItem) : super(item)
}
