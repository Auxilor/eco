package wiki.ecohub.modules.menus.slot.mask

import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.slot.CustomSlot
import wiki.ecohub.modules.menus.slot.Slot

/**
 * A filler slot is a slot that does nothing when clicked.
 *
 * Useful for backgrounds.
 */
open class FillerSlot(itemStack: ItemStack) : CustomSlot() {
    /**
     * Create new filler slot.
     *
     * @param itemStack The ItemStack.
     */
    init {
        init(
            Slot.builder(itemStack)
                .build()
        )
    }
}
