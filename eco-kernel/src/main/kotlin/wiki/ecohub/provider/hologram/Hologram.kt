package wiki.ecohub.provider.hologram

import org.bukkit.Location
import org.bukkit.entity.Player

/**
 * A floating text hologram.
 *
 * Holograms are created through [HologramManager] and are backed by eco's own packet-based
 * text display implementation, so no third-party hologram plugin is required.
 *
 * @see HologramManager.createHologram
 */
interface Hologram {
    /**
     * Remove the hologram.
     *
     * The hologram cannot be shown again after this; create a new one instead.
     */
    fun remove()

    /**
     * Set the hologram contents.
     *
     * @param contents The contents, one entry per line, top to bottom.
     */
    fun setContents(contents: List<String>)

    /**
     * Hide the hologram from a specific player, without affecting other viewers.
     *
     * @param player The player to hide the hologram from.
     * @see HologramOptions.isVisibleByDefault
     */
    fun hide(player: Player) {
    }

    /**
     * Show the hologram to a specific player after it was hidden with [hide].
     *
     * @param player The player to show the hologram to.
     * @see HologramOptions.isVisibleByDefault
     */
    fun show(player: Player) {
    }

    /**
     * Move the hologram to a new location.
     *
     * @param location The new location.
     */
    fun setLocation(location: Location) {
    }

    /**
     * Get the hologram's current location.
     *
     * @return The location, or null if the implementation does not track it.
     */
    fun getLocation(): Location? = null
}
