package wiki.ecohub.game.drop

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco

/**
 * A [DropQueue] is a set of drops linked to player.
 *
 * All drops should be passed through a drop queue for telekinesis integration.
 *
 * It functions essentially as a builder class, and runs very quickly.
 *
 * @see TelekinesisUtils
 */
open class DropQueue {
    /**
     * The internally used [DropQueue], or null if this is a custom implementation
     * created through the no-argument constructor.
     */
    private val delegate: DropQueue?

    /**
     * Create a new DropQueue.
     *
     * @param player The player.
     */
    constructor(player: Player) {
        this.delegate = Eco.get().createDropQueue(player)
    }

    /**
     * Create a new DropQueue with no delegate.
     *
     * Call this constructor if you're creating custom DropQueue
     * implementations. All methods on this class become no-ops unless overridden.
     */
    protected constructor() {
        this.delegate = null
    }

    /**
     * Add item to queue.
     *
     * @param item The item to add.
     * @return The DropQueue.
     */
    open fun addItem(item: ItemStack): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.addItem(item)
        return this
    }

    /**
     * Add multiple items to queue.
     *
     * @param itemStacks The items to add.
     * @return The DropQueue.
     */
    open fun addItems(itemStacks: Collection<ItemStack>): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.addItems(itemStacks)
        return this
    }

    /**
     * Add xp to queue.
     *
     * @param amount The amount to add.
     * @return The DropQueue.
     */
    open fun addXP(amount: Int): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.addXP(amount)
        return this
    }

    /**
     * Set location of the origin of the drops.
     *
     * @param location The location.
     * @return The DropQueue.
     */
    open fun setLocation(location: Location): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.setLocation(location)
        return this
    }

    /**
     * Force the queue to act as if player is telekinetic.
     *
     * @return The DropQueue.
     */
    open fun forceTelekinesis(): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.forceTelekinesis()
        return this
    }

    /**
     * Give the queued items and xp straight to the player when pushed.
     *
     * The push skips collation, the [wiki.ecohub.core.event.DropQueuePushEvent],
     * the telekinesis test and the antigrief pickup check. Items that do not fit in the
     * inventory are dropped at the location. Use this to return items that already belong
     * to the player, such as items placed in a GUI, or to give items from a command.
     *
     * @return The DropQueue.
     */
    open fun giveDirectly(): DropQueue {
        if (delegate == null) {
            return this
        }

        delegate.giveDirectly()
        return this
    }

    /**
     * Push the queue, giving out all queued items and xp.
     */
    open fun push() {
        if (delegate == null) {
            return
        }

        delegate.push()
    }
}
