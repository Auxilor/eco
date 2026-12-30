package wiki.ecohub.core.event.armor

import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * The armor change event **does** contain information about the event.
 *
 * Unlike [ArmorEquipEvent], it is called the next tick and contains previous and current armor contents.
 *
 * It is called a tick after an [ArmorEquipEvent], by which point the player's inventory
 * has updated, so [after] reflects the new armor.
 *
 * The event is not cancellable, as the armor has already changed by the time it is called.
 *
 * @param player The player.
 * @property before The armor contents before, in armor slot order (0 is boots, 3 is helmet).
 * @property after  The armor contents after, in armor slot order (0 is boots, 3 is helmet).
 */
open class ArmorChangeEvent(
    player: Player,
    /**
     * The contents before the change, in armor slot order: 0 is boots, 3 is helmet.
     */
    val before: List<ItemStack?>,
    /**
     * The current contents, in armor slot order: 0 is boots, 3 is helmet.
     */
    val after: List<ItemStack?>
) : PlayerEvent(player) {
    /**
     * Gets a list of handlers handling this event.
     *
     * @return A list of handlers handling this event.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Static members of [ArmorChangeEvent].
     */
    companion object {
        /**
         * Bukkit parity.
         */
        private val HANDLERS = HandlerList()

        /**
         * Bukkit parity.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
