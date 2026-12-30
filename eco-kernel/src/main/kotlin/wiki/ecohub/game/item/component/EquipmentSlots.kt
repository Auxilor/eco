package wiki.ecohub.game.item.component

import org.bukkit.inventory.EquipmentSlot

/**
 * The name configs use for this slot, such as `head`; the main hand is `main_hand`.
 */
val EquipmentSlot.configName: String
    get() = if (this == EquipmentSlot.HAND) "main_hand" else name.lowercase()
