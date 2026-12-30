package wiki.ecohub.game.item.builder

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.color
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.function.Supplier
import java.awt.Color as AwtColor

private const val RGB_MASK = 0xFFFFFF

/**
 * Builder for leather armor.
 */
open class LeatherArmorBuilder : AbstractItemStackBuilder<LeatherArmorBuilder> {
    /**
     * Create a new LeatherArmorBuilder.
     *
     * @param material The material.
     */
    constructor(material: Material) : super(material)

    /**
     * Create a new LeatherArmorBuilder to modify an existing item.
     *
     * @param base The ItemStack to start with.
     */
    constructor(base: ItemStack) : super(base)

    /**
     * Create a new LeatherArmorBuilder to modify an existing item.
     *
     * @param item The item to start with.
     */
    constructor(item: TestableItem) : super(item)

    /**
     * Set leather color.
     *
     * @param color The color.
     * @return The builder.
     */
    open fun setColor(color: AwtColor): LeatherArmorBuilder {
        this.getBase().color = color.rgb and RGB_MASK

        return this
    }

    /**
     * Set leather color.
     *
     * @param color The color.
     * @return The builder.
     */
    open fun setColor(color: Supplier<AwtColor>): LeatherArmorBuilder = this.setColor(color.get())
}
