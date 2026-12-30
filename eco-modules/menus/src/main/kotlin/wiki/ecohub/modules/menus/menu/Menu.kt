package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

/**
 * GUI version of [Inventory].
 *
 * A menu contains slots and is 1-indexed. (Top row has index 1, bottom row has index 6).
 */
interface Menu : MenuLayout, MenuStates {
    /**
     * Open the inventory for the player.
     *
     * @param player The player.
     * @return The inventory.
     */
    fun open(player: Player): Inventory

    /**
     * Get captive items.
     *
     * @param player The player.
     * @return The items.
     */
    fun getCaptiveItems(player: Player): List<ItemStack>

    /**
     * Get a captive item at a specific position.
     *
     * @param player The player.
     * @param row    The row.
     * @param column The column.
     * @return The captive item, or null if there is no captive item at the position.
     */
    fun getCaptiveItem(
        player: Player,
        row: Int,
        column: Int
    ): ItemStack? = null

    /**
     * Re-render the menu for a player.
     *
     * @param player The player.
     */
    fun refresh(player: Player)

    /**
     * If the menu allows changing the held item.
     *
     * @return If allowed.
     */
    fun allowsChangingHeldItem(): Boolean = false

    /**
     * Call a menu event.
     *
     * @param player    The player.
     * @param menuEvent The event.
     */
    fun callEvent(
        player: Player,
        menuEvent: MenuEvent
    ) {
    }

    /**
     * Factories for menu builders.
     */
    companion object {
        /**
         * Create a builder with a given amount of rows.
         *
         * @param rows The rows.
         * @return The builder.
         */
        @JvmStatic
        fun builder(rows: Int): MenuBuilder = EcoMenuBuilder(rows, columns = MenuType.NORMAL.columns)

        /**
         * Create a builder with a given type.
         *
         * @param type The menu type.
         * @return The builder.
         */
        @JvmStatic
        fun builder(type: MenuType): MenuBuilder = EcoMenuBuilder(rows = type.defaultRows, columns = type.columns)
    }
}
