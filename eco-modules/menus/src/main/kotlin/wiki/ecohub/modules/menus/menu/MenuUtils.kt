@file:JvmName("MenuUtilsExtensions")

package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.helper.renderedInventory

private const val CHEST_COLUMNS = 9

/**
 * Utilities / API methods for menus.
 */
object MenuUtils {
    /**
     * Convert a zero-based inventory slot to a one-based row and column pair.
     *
     * Assumes a menu nine columns wide, so slot 0 maps to row 1, column 1 and slot 53 maps to
     * row 6, column 9.
     *
     * @param slot The zero-based slot.
     * @return The pair of one-based row and one-based column.
     */
    @JvmStatic
    fun convertSlotToRowColumn(slot: Int): Pair<Int, Int> = convertSlotToRowColumn(slot, CHEST_COLUMNS)

    /**
     * Convert a one-based row and column to a zero-based inventory slot.
     *
     * Assumes a menu nine columns wide, so row 1, column 1 maps to slot 0 and row 6, column 9
     * maps to slot 53.
     *
     * @param row    The one-based row.
     * @param column The one-based column.
     * @return The zero-based slot.
     */
    @JvmStatic
    fun rowColumnToSlot(row: Int, column: Int): Int = rowColumnToSlot(row, column, CHEST_COLUMNS)

    /**
     * Convert a zero-based inventory slot to a one-based row and column pair.
     *
     * @param slot    The zero-based slot.
     * @param columns The number of columns per row in the menu.
     * @return The pair of one-based row and one-based column.
     */
    @JvmStatic
    fun convertSlotToRowColumn(
        slot: Int,
        columns: Int
    ): Pair<Int, Int> {
        val row = Math.floorDiv(slot, columns)
        val column = slot - row * columns
        return Pair(first = row + 1, second = column + 1)
    }

    /**
     * Convert a one-based row and column to a zero-based inventory slot.
     *
     * @param row     The one-based row.
     * @param column  The one-based column.
     * @param columns The number of columns per row in the menu.
     * @return The zero-based slot.
     */
    @JvmStatic
    fun rowColumnToSlot(
        row: Int,
        column: Int,
        columns: Int
    ): Int = column - 1 + (row - 1) * columns

    /**
     * Get a player's open menu.
     *
     * @param player The player.
     * @return The menu, or null if the player has no eco [Menu] open.
     */
    @JvmStatic
    fun getOpenMenu(player: Player): Menu? = player.renderedInventory?.menu
}
