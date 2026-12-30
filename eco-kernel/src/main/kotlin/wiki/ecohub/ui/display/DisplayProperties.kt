package wiki.ecohub.ui.display

import org.bukkit.inventory.ItemStack

/**
 * Extra properties passed into [DisplayModule].
 *
 * @property inInventory  If the item was in an inventory.
 * @property inGui        If the item is assumed to be in a gui. (Not perfectly accurate).
 * @property originalItem The original item, not to be modified.
 */
data class DisplayProperties(
    val inInventory: Boolean,
    val inGui: Boolean,
    val originalItem: ItemStack
)
