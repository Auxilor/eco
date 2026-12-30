package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Event for a player entering or leaving a WorldGuard region.
 *
 * @param who The player.
 * @property location The player's location.
 * @property region The region ID.
 */
class RegionEvent(
    who: Player,
    val location: Location,
    val region: String
) : PlayerEvent(who) {
    override fun getHandlers(): HandlerList = handlerList

    /**
     * Bukkit handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}
