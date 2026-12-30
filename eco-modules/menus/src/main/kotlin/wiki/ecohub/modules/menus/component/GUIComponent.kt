package wiki.ecohub.modules.menus.component

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.Slot

/**
 * A GUI Component is a 2-dimensional set of slots that can be
 * placed in a menu.
 */
interface GUIComponent {
    /**
     * Get the amount of rows in the component.
     *
     * @return The rows.
     */
    fun getRows(): Int

    /**
     * Get the amount of columns in the component.
     *
     * @return The columns.
     */
    fun getColumns(): Int

    /**
     * Initialize the component.
     *
     * This is called before getRows / getColumns is queried,
     * and allows for dynamically sized components.
     *
     * getRows and getColumns can return values bigger than this,
     * it will simply prevent the component from being added at
     * this position (for minimum-sized components).
     *
     * Implementation notes:
     * - `)`: Most components will not require initialization.
     *
     * @param maxRows    The maximum number of rows.
     * @param maxColumns The maximum number of columns.
     */
    fun init(
        maxRows: Int,
        maxColumns: Int
    ) {
    }

    /**
     * Get the slot at a certain position in the component.
     *
     * It's safe to assume to the row and column will always be in bounds.
     *
     * @param row    The row (1-indexed).
     * @param column The column (1-indexed).
     * @return The slot, or null if no slot at the location.
     */
    fun getSlotAt(
        row: Int,
        column: Int
    ): Slot? = null

    /**
     * Get the slot at a certain position in the component.
     *
     * If your component doesn't use context data (player, menu),
     * then it will default to the raw slot.
     *
     * It's safe to assume to the row and column will always be in bounds.
     *
     * @param row    The row (1-indexed).
     * @param column The column (1-indexed).
     * @param player The player.
     * @param menu   The menu.
     * @return The slot, or null if no slot at the location.
     */
    fun getSlotAt(
        row: Int,
        column: Int,
        player: Player,
        menu: Menu
    ): Slot? = getSlotAt(row, column)
}
