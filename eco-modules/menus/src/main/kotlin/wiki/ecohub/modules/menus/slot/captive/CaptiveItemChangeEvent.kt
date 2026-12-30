package wiki.ecohub.modules.menus.slot.captive

import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.MenuEvent

/**
 * Represents a captive item change.
 *
 * @property row    The row.
 * @property column The column.
 * @property before The previous item in the slot, or null if the slot held no captive item.
 * @property after  The new item in the slot, or null if the slot now holds no captive item.
 */
data class CaptiveItemChangeEvent(
    val row: Int,
    val column: Int,
    val before: ItemStack?,
    val after: ItemStack?
) : MenuEvent
