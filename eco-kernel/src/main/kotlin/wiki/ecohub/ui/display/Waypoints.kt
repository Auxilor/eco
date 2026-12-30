package wiki.ecohub.ui.display

import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import java.util.UUID

/**
 * Utilities to show waypoints on a player's locator bar.
 *
 * Waypoints are per-viewer and are not persisted: if the player relogs, they
 * must be shown again.
 */
object Waypoints {
    /**
     * Show a waypoint to a player.
     *
     * @param viewer   The player to show it to.
     * @param id       The waypoint ID, used later to hide it.
     * @param location The waypoint location.
     * @param color    The colour of the marker, or null for the default.
     */
    @JvmStatic
    fun show(
        viewer: Player,
        id: UUID,
        location: Location,
        color: Color?
    ) {
        Eco.get().showWaypoint(viewer, id, location, color?.asRGB())
    }

    /**
     * Hide a waypoint previously shown to a player.
     *
     * @param viewer The player.
     * @param id     The waypoint ID.
     */
    @JvmStatic
    fun hide(
        viewer: Player,
        id: UUID
    ) {
        Eco.get().hideWaypoint(viewer, id)
    }
}
