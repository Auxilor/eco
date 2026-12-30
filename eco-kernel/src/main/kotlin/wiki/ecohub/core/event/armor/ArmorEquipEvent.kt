package wiki.ecohub.core.event.armor

import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * The armor equip event **does not contain information about the event.**
 *
 * It is purely a trigger called whenever a player changes armor, you have to run
 * your own checks.
 *
 * The event is called before the player's inventory actually updates,
 * so you can check a tick later to see the new contents.
 *
 * It is triggered by any action that can change a player's armor: inventory clicks and drags,
 * right-clicking to equip, armor being dispensed onto the player, armor breaking, dying without
 * keep inventory, joining, and respawning.
 *
 * The event is not cancellable.
 *
 * @param player The player.
 * @see ArmorChangeEvent
 */
open class ArmorEquipEvent(player: Player) : PlayerEvent(player) {
    /**
     * Gets a list of handlers handling this event.
     *
     * @return A list of handlers handling this event.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Static members of [ArmorEquipEvent].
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
