package wiki.ecohub.rules.holder.slot

import org.bukkit.Material
import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.isEcoEmpty
import java.util.concurrent.ConcurrentHashMap

/**
 * One slot's items as read in a pass, with each item's type and stack handle, null where empty or
 * where the item is a copy.
 */
internal class ReadSlot(
    /** The items in the slot. */
    val items: List<ItemStack>
) {
    /** Each item's type, by index, or null where empty. */
    val types: Array<Material?> = Array(items.size) { index ->
        items[index].takeUnless { it.isEcoEmpty }?.type
    }

    /** Each item's stack handle, by index, or null where empty or the item is a copy. */
    val handles: Array<Any?> = Array(items.size) { index ->
        types[index]?.let { ItemHandles.handleOf(items[index]) }
    }
}

/**
 * The slots of an [entity] read so far in one pass, shared by every item holder finder asked in it.
 */
internal class SlotReads(private val entity: LivingEntity) {
    private val slots: MutableMap<SlotType, ReadSlot> = ConcurrentHashMap()

    /** The items in [slot], read once per pass. */
    fun read(slot: SlotType): ReadSlot = slots.getOrPut(slot) {
        ReadSlot(slot.getItems(entity))
    }
}
