package wiki.ecohub.modules.menus.menu

import org.bukkit.inventory.Inventory
import java.util.Collections
import java.util.WeakHashMap

/** The rendered menu behind each open inventory, held weakly. */
internal val inventories: MutableMap<Inventory, RenderedInventory> =
    Collections.synchronizedMap(WeakHashMap())

/**
 * Tracks which open inventories belong to which rendered menus.
 */
object MenuHandler {
    /**
     * Bind an inventory to a rendered menu.
     *
     * @param rendered The rendered menu.
     * @param inventory The inventory it is shown in.
     */
    fun registerInventory(
        rendered: RenderedInventory,
        inventory: Inventory
    ) {
        rendered.inventory = inventory
        inventories[inventory] = rendered
    }

    /**
     * Stop tracking an inventory.
     *
     * @param inventory The inventory.
     */
    fun unregisterInventory(inventory: Inventory) {
        inventories.remove(inventory)
    }
}
