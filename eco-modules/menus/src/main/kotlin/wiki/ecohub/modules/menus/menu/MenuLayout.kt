package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.slot.Slot

/**
 * The size, title and slots of a menu.
 */
interface MenuLayout {
    /**
     * Get the amount of rows.
     *
     * @return The amount of rows.
     */
    fun getRows(): Int

    /**
     * Get the amount of columns.
     *
     * @return The amount of columns.
     */
    fun getColumns(): Int = 9

    /**
     * Get a static slot at a given row and column.
     *
     * If the slot at the location is reactive, this will return
     * an empty slot.
     *
     * @param row    The row.
     * @param column The column.
     * @return The slot.
     */
    fun getSlot(
        row: Int,
        column: Int
    ): Slot

    /**
     * Get a slot at a given row and column.
     *
     * Defaults to static slot if no reactive slot exists.
     *
     * @param row    The row.
     * @param column The column.
     * @param player The player.
     * @param menu   The menu.
     * @return The slot.
     */
    @Deprecated("Menu shouldn't be a parameter. Use getSlot(int, int, Player) instead.")
    fun getSlot(
        row: Int,
        column: Int,
        player: Player,
        menu: Menu
    ): Slot = this.getSlot(row, column, player)

    /**
     * Get a slot at a given row and column.
     *
     * Defaults to static slot if no reactive slot exists.
     *
     * @param row    The row.
     * @param column The column.
     * @param player The player.
     * @return The slot.
     */
    fun getSlot(
        row: Int,
        column: Int,
        player: Player
    ): Slot = this.getSlot(row, column)

    /**
     * Get the menu title.
     *
     * @return The title.
     */
    fun getTitle(): String
}
