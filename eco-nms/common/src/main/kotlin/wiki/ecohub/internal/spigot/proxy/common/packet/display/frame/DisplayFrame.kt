package wiki.ecohub.internal.spigot.proxy.common.packet.display.frame

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.ui.display.Display
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Snapshot of the displayed items last sent to a player's inventory.
 *
 * @property items The sent items by slot.
 * @property generation The [Display] generation the frame was made in.
 */
data class DisplayFrame(val items: Map<Byte, HashedItem>, val generation: Int) {
    /**
     * Get the cached item for a slot.
     *
     * @param slot The slot.
     * @return The item, or null if the slot was not in this frame.
     */
    fun getItem(slot: Byte): ItemStack? = items[slot]?.item

    /**
     * The hash of the item the cached item for this slot was made from, or null if the slot
     * wasn't in this frame.
     */
    fun getHash(slot: Byte): Int? = items[slot]?.hash

    /**
     * Shared frames.
     */
    companion object {
        /**
         * Frame with no items, which never matches any slot.
         */
        val EMPTY = DisplayFrame(emptyMap(), -1)
    }
}

private val frames = ConcurrentHashMap<UUID, DisplayFrame>()

/**
 * The last display frame sent to this player.
 *
 * Reads as [DisplayFrame.EMPTY] if the stored frame is from an older [Display] generation.
 */
var Player.lastDisplayFrame: DisplayFrame
    get() = frames[this.uniqueId]?.takeIf { it.generation == Display.getGeneration() } ?: DisplayFrame.EMPTY
    set(value) {
        frames[this.uniqueId] = value
    }

/**
 * Clear every player's display frame.
 */
fun clearFrames() {
    frames.clear()
}

/**
 * Clear this player's display frame.
 */
fun Player.clearDisplayFrame() {
    frames.remove(this.uniqueId)
}
