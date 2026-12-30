package wiki.ecohub.internal.spigot.proxy.common.hologram

import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.PositionMoveRotation

/**
 * A packet that moves [display] to its current position.
 */
fun teleportPacket(display: Display.TextDisplay): ClientboundTeleportEntityPacket =
    ClientboundTeleportEntityPacket.teleport(
        display.id,
        PositionMoveRotation.of(display),
        emptySet(),
        display.onGround()
    )
