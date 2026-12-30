package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.Vec3i
import net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket
import net.minecraft.world.waypoints.Waypoint
import org.bukkit.Location
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.entity.WaypointHandlerProxy
import java.util.Optional
import java.util.UUID

/**
 * This version's [WaypointHandlerProxy], sending tracked waypoint packets for the locator bar.
 */
class WaypointHandler : WaypointHandlerProxy {
    override fun showWaypoint(viewer: Player, id: UUID, location: Location, color: Int?) {
        val player = viewer as? CraftPlayer ?: return

        val icon = Waypoint.Icon()

        if (color != null) {
            icon.color = Optional.of(color)
        }

        player.handle.connection.send(
            ClientboundTrackedWaypointPacket.addWaypointPosition(
                id,
                icon,
                Vec3i(location.blockX, location.blockY, location.blockZ)
            )
        )
    }

    override fun hideWaypoint(viewer: Player, id: UUID) {
        val player = viewer as? CraftPlayer ?: return

        player.handle.connection.send(ClientboundTrackedWaypointPacket.removeWaypoint(id))
    }
}
