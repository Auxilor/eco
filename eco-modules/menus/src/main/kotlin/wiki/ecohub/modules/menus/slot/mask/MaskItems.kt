package wiki.ecohub.modules.menus.slot.mask

import org.bukkit.Material
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.MaterialTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.materialOf

/**
 * Mask items store a set of items which can be accessed by
 * a [FillerMask].
 *
 * @param items The items.
 */
class MaskItems internal constructor(private val items: List<TestableItem>) {
    /**
     * Create mask items.
     *
     * @param items The items.
     */
    constructor(vararg items: TestableItem) : this(items.asList())

    /**
     * Create mask items from materials.
     *
     * @param materials The materials.
     */
    constructor(vararg materials: Material) : this(materials.map { MaterialTestableItem(it) })

    /**
     * Get the items.
     *
     * @return The items.
     */
    fun items(): Array<out TestableItem> = items.toTypedArray()

    /**
     * Factories for [MaskItems].
     */
    companion object {
        /**
         * Create [MaskItems] from a list of item names.
         *
         * Names that do not resolve to an item are skipped. If no names resolve,
         * the mask items will contain a single black stained glass pane.
         *
         * @param names The names.
         * @return The mask items.
         */
        @JvmStatic
        fun fromItemNames(names: Iterable<String>): MaskItems {
            val items = mutableListOf<TestableItem>()

            for (name in names) {
                val item = Items.lookup(name)

                if (item is EmptyTestableItem) {
                    continue
                }

                items.add(item)
            }

            if (items.isEmpty()) {
                return MaskItems(MaterialTestableItem(materialOf("minecraft:black_stained_glass_pane")))
            }

            return MaskItems(items)
        }
    }
}
