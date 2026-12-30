package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.teleportRegionAware

private const val FULL_TURN = 360f

/** Turns this entity by [angle] degrees. Spigot can only turn players by teleporting them. */
internal fun Entity.turnBy(angle: Double) {
    val turned = location
    turned.yaw = (turned.yaw + angle.toFloat()) % FULL_TURN

    if (this is Player && !Platform.current.isPaper) {
        teleportRegionAware(turned)
    } else {
        setRotation(turned.yaw, turned.pitch)
    }
}
