package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import wiki.ecohub.core.nms.packet.PacketListener

/**
 * There is no cursor item packet before 1.21.2. The cursor is sent as a set slot packet, which
 * [wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketSetSlot] already displays.
 */
object PacketSetCursorItem : PacketListener
