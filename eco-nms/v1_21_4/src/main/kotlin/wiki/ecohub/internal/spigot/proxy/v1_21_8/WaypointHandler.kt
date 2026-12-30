package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.entity.WaypointHandlerProxy
import java.util.UUID

/**
 * The locator bar and its waypoints were added in 1.21.6, so on 1.21.4 there is nothing to show.
 */
class WaypointHandler : WaypointHandlerProxy {
    override fun showWaypoint(viewer: Player, id: UUID, location: Location, color: Int?) = Unit

    override fun hideWaypoint(viewer: Player, id: UUID) = Unit
}
