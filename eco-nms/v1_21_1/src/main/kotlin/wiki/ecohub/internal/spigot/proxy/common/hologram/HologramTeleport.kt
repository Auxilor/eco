package wiki.ecohub.internal.spigot.proxy.common.hologram

import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket
import net.minecraft.world.entity.Display

/**
 * A packet that moves [display] to its current position.
 *
 * 1.21.1 copy: the packet is built straight from the entity on this version.
 */
fun teleportPacket(display: Display.TextDisplay): ClientboundTeleportEntityPacket =
    ClientboundTeleportEntityPacket(display)
