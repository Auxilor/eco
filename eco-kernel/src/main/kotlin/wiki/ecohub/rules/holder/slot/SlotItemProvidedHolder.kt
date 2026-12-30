package wiki.ecohub.rules.holder.slot

import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.rules.holder.TypedProvidedHolder

/**
 * A provided holder for an item in a known slot.
 *
 * @param T The type of the holder.
 * @property holder The holder.
 * @param provider The item.
 * @property slotType The slot the item is in.
 */
class SlotItemProvidedHolder<T: Holder>(
    override val holder: T,
    provider: ItemStack,
    val slotType: SlotType
): ItemProvidedHolder(
    holder,
    provider
), TypedProvidedHolder<T>
