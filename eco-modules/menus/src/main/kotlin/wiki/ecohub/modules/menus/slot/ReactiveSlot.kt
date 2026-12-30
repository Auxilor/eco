package wiki.ecohub.modules.menus.slot

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Base class for slots that resolve to a different slot depending on
 * the player and the menu they are viewing.
 *
 * Unlike [CustomSlot], which delegates to a single fixed slot, the
 * delegate is looked up on every call through [getSlot].
 *
 * @constructor Create a new reactive slot.
 */
abstract class ReactiveSlot protected constructor() : Slot {
    /**
     * Get the actual slot to be shown to a player.
     *
     * @param player The player.
     * @param menu   The menu.
     * @return The slot to delegate to.
     */
    abstract fun getSlot(
        player: Player,
        menu: Menu
    ): Slot

    override fun getItemStack(player: Player): ItemStack = ItemStack(Material.AIR)

    final override fun isCaptive(
        player: Player,
        menu: Menu
    ): Boolean = getSlot(player, menu).isCaptive(player, menu)

    final override fun isAllowedCaptive(
        player: Player,
        menu: Menu,
        itemStack: ItemStack?
    ): Boolean = getSlot(player, menu).isAllowedCaptive(player, menu, itemStack)

    final override fun getActionableSlot(
        player: Player,
        menu: Menu
    ): Slot = getSlot(player, menu)

    final override fun getRows(): Int = super.getRows()

    final override fun getColumns(): Int = super.getColumns()

    final override fun getSlotAt(
        row: Int,
        column: Int
    ): Slot = super.getSlotAt(row, column)
}
