package wiki.ecohub.game.entity

import org.bukkit.inventory.EquipmentSlot

/**
 * The slot named [name] in any case, such as `head` or `main_hand`, or null if there is none.
 * Accepts eco's `main_hand` as well as Bukkit's `hand`, so existing configs keep working.
 */
fun equipmentSlotOrNull(name: String): EquipmentSlot? {
    val upper = name.uppercase()
    if (upper == "MAIN_HAND") {
        return EquipmentSlot.HAND
    }
    return EquipmentSlot.entries.firstOrNull { it.name == upper }
}
