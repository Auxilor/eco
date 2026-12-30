package wiki.ecohub.core.nms.entity

import org.bukkit.Location
import org.bukkit.entity.Player
import java.util.UUID

/**
 * Proxy for locator bar waypoints.
 */
interface WaypointHandlerProxy {
    /**
     * Show a waypoint to a single player on their locator bar.
     *
     * @param viewer The player to show the waypoint to.
     * @param id The ID of the waypoint, which [hideWaypoint] takes to remove it.
     * @param location Where the waypoint points.
     * @param color Packed RGB, or null to use the client's default style colour.
     */
    fun showWaypoint(viewer: Player, id: UUID, location: Location, color: Int?)

    /**
     * Hide a waypoint from a player.
     *
     * @param viewer The player.
     * @param id The ID of the waypoint.
     */
    fun hideWaypoint(viewer: Player, id: UUID)
}
