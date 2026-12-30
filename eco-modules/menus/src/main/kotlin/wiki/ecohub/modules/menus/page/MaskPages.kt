package wiki.ecohub.modules.menus.page

import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.slot.Slot

/**
 * A list laid out over pages by a mask pattern: each [character] in the pattern, matched ignoring
 * case and read row by row, is a slot for the next entry.
 *
 * @param T The entry type.
 * @param pattern The mask pattern, one string per row.
 * @param character The pattern character marking an entry slot.
 * @param entries The entries, in order.
 */
class MaskPages<T>(
    pattern: List<String>,
    character: Char,
    private val entries: List<T>
) {
    /** The entry slots of one page, in fill order. */
    val positions: List<SlotLocation> = pattern.flatMapIndexed { row, line ->
        line.mapIndexedNotNull { column, current ->
            if (current.equals(character, ignoreCase = true)) SlotLocation(row = row + 1, column = column + 1) else null
        }
    }

    /** How many entries fit on one page. */
    val perPage: Int
        get() = positions.size

    /** How many pages the entries fill, at least one. */
    val count: Int = if (perPage == 0) 1 else ((entries.size + perPage - 1) / perPage).coerceAtLeast(1)

    /**
     * Put the entries of [page] in their slots.
     *
     * @param builder The page being built.
     * @param page The page, from 1.
     * @param slot The slot showing an entry, or null to leave its place empty.
     */
    fun fill(builder: PageBuilder, page: Int, slot: (T) -> Slot?) {
        val first = (page - 1) * perPage
        for ((index, position) in positions.withIndex()) {
            val entry = entries.getOrNull(first + index) ?: break
            slot(entry)?.let { builder.setSlot(row = position.row, column = position.column, slot = it) }
        }
    }
}
