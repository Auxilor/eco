package wiki.ecohub.core.event

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.drop.DropQueue

/**
 * Called when a [DropQueue] is pushed, before any items
 * or experience are actually given to the player or dropped in the world.
 *
 * The event is cancellable: cancelling it discards the entire push, so nothing is dropped
 * and no experience is given.
 *
 * The items and experience can be modified with [items] and
 * [xp]; the values left on the event when all handlers have run are the
 * ones that get dropped.
 *
 * @param player        The player.
 * @property items         The items.
 * @property location      The location.
 * @property xp            The xp.
 * @property isTelekinetic If the event is telekinetic.
 */
open class DropQueuePushEvent(
    player: Player,
    /**
     * The items to be dropped.
     */
    var items: Collection<out ItemStack>,
    /**
     * The location.
     */
    val location: Location,
    /**
     * The xp to be dropped.
     */
    var xp: Int,
    /**
     * If the push is telekinetic, i.e. if the drops go straight into the player's
     * inventory instead of being dropped in the world.
     *
     * This is true if telekinesis was forced on the queue, or if the player passed the
     * telekinesis test and is allowed to pick items up at the location.
     */
    val isTelekinetic: Boolean
) : PlayerEvent(player), Cancellable {
    /**
     * Cancel state.
     */
    private var cancelled = false

    /**
     * Gets a list of handlers handling this event.
     *
     * @return A list of handlers handling this event.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Get cancel state.
     *
     * @return The cancel state.
     */
    override fun isCancelled(): Boolean = this.cancelled

    /**
     * Set cancel state.
     *
     * @param cancelled If cancelled.
     */
    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    /**
     * Static members of [DropQueuePushEvent].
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
