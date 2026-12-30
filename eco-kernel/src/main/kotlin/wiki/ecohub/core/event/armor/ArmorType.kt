package wiki.ecohub.core.event.armor

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.keyPath

/**
 * An armor slot.
 *
 * @property slot The raw inventory slot of the armor slot.
 */
enum class ArmorType(val slot: Int) {
    /**
     * The helmet slot.
     */
    HELMET(slot = 5),

    /**
     * The chestplate slot.
     */
    CHESTPLATE(slot = 6),

    /**
     * The leggings slot.
     */
    LEGGINGS(slot = 7),

    /**
     * The boots slot.
     */
    BOOTS(slot = 8);

    /**
     * Static members of [ArmorType].
     */
    companion object {
        /**
         * Get the armor slot an item goes in, by its material name.
         *
         * @param itemStack The item.
         * @return The armor type, or null if the item is not armor.
         */
        fun matchType(itemStack: ItemStack?): ArmorType? {
            if (ArmorListener.isAirOrNull(itemStack)) {
                return null
            }
            itemStack ?: return null
            return matchKey(itemStack.type.keyPath)
        }

        internal fun matchKey(material: String): ArmorType? = when {
            material.endsWith("_helmet") || material.endsWith("_skull") || material == "player_head" -> HELMET
            material.endsWith("_chestplate") || material == "elytra" -> CHESTPLATE
            material.endsWith("_leggings") -> LEGGINGS
            material.endsWith("_boots") -> BOOTS
            else -> null
        }
    }
}
