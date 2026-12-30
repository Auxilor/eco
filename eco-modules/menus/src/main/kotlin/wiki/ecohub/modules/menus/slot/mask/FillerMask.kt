package wiki.ecohub.modules.menus.slot.mask

import org.bukkit.Material
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.MaterialTestableItem
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.slot.Slot

private const val CHEST_COLUMNS = 9
private const val DECIMAL_RADIX = 10

/**
 * Mask of filler slots.
 *
 * A pattern consists of digits, where a 0 is an empty slot and any
 * other digit is a filler slot using the mask item at that index,
 * so a 1 uses the first mask item, a 2 the second, and so on.
 *
 * For example, creating a filler mask for a single-chest sized menu would look like this:
 *
 * new FillerMask(
 * material,
 * "11111111"
 * "10000001"
 * "11111111"
 * );
 *
 * @constructor Create a new filler mask.
 * @param items   The mask items.
 * @param pattern The pattern.
 * @throws IllegalArgumentException If any of the mask items is an empty item.
 */
open class FillerMask(
    items: MaskItems,
    vararg pattern: String
) : GUIComponent {
    /**
     * The mask, indexed by row then column.
     */
    private val mask: List<MutableList<Slot?>>

    /**
     * The amount of rows in the mask.
     */
    private val rows: Int

    /**
     * Create a new filler mask.
     *
     * @param material The mask material.
     * @param pattern  The pattern.
     */
    constructor(
        material: Material,
        vararg pattern: String
    ) : this(MaskItems(MaterialTestableItem(material)), *pattern)

    /**
     * Create a new filler mask.
     *
     * @param materials The mask materials.
     * @param pattern   The pattern.
     */
    @Suppress("DEPRECATION")
    @Deprecated("Use FillerMask(MaskItems, String...) instead.")
    constructor(
        materials: MaskMaterials,
        vararg pattern: String
    ) : this(
        materials.toMaskItems(),
        *pattern
    )

    init {
        require(items.items().none { it is EmptyTestableItem }) { "Items cannot be empty!" }

        rows = pattern.size
        mask = List(rows) { MutableList<Slot?>(CHEST_COLUMNS) { null } }

        for (i in items.items().indices) {
            val itemStack = ItemStackBuilder(items.items()[i])
                .setDisplayName("&r")
                .build()

            var row = 0

            for (patternRow in pattern) {
                var column = 0
                for (c in patternRow.toCharArray()) {
                    if (c == '0') {
                        mask[row][column] = null
                    } else if (c == Character.forDigit(i + 1, DECIMAL_RADIX)) {
                        mask[row][column] = FillerSlot(itemStack)
                    }

                    column++
                }
                row++
            }
        }
    }

    /**
     * Get the mask.
     *
     * @return The mask.
     */
    open fun getMask(): List<List<Slot?>> = this.mask

    override fun getRows(): Int = rows

    override fun getColumns(): Int = 9

    override fun getSlotAt(
        row: Int,
        column: Int
    ): Slot? = mask[row - 1][column - 1]
}
