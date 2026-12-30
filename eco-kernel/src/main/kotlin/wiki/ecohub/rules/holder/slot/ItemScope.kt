package wiki.ecohub.rules.holder.slot

import org.bukkit.Material
import wiki.ecohub.rules.holder.SignalScope

/**
 * The items a signal touched: the [slots], and every item of the [types] wherever it is. Item
 * holder finders re-check only what this matches.
 */
class ItemScope private constructor(
    /**
     * The slots touched.
     */
    val slots: Set<SlotType>,
    /**
     * The item types touched wherever they are, never air.
     */
    val types: Set<Material>
) : SignalScope {
    /**
     * If the item of [type] in [slot] may have changed. [type] is null for an empty slot.
     */
    fun matches(slot: SlotType, type: Material?): Boolean =
        slot in slots || type != null && type in types

    /**
     * Item scope factories.
     */
    companion object {
        /**
         * Touches the [slots].
         */
        @JvmStatic
        fun ofSlots(vararg slots: SlotType): ItemScope =
            from(slots.toList(), emptyList())

        /**
         * Touches every item of the [types], wherever it is.
         */
        @JvmStatic
        fun ofTypes(types: Collection<Material>): ItemScope =
            from(emptyList(), types)

        /**
         * Touches the [slots], and every item of the [types] wherever it is.
         */
        @JvmStatic
        fun from(slots: Collection<SlotType>, types: Collection<Material>): ItemScope =
            ItemScope(slots.toSet(), types.filterTo(HashSet()) { !it.isAir })
    }
}
