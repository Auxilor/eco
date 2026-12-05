package com.willfp.eco.internal.spigot.proxy.v26_3.common.packet.trident

import java.lang.reflect.Field
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.server.level.ServerEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.UpdateInterval

/**
 * Same as the common implementation, except 26.3 moved movement packets to position deltas and
 * paths, and made the tracker's update interval an [UpdateInterval].
 */
object TridentPacketCodec {
    private const val MAX_PITCH = 90f

    private val moveEntityId: Field = ClientboundMoveEntityPacket::class.java
        .getDeclaredField("entityId")
        .apply { isAccessible = true }

    private val updateInterval: Field = ServerEntity::class.java
        .getDeclaredField("updateInterval")
        .apply { isAccessible = true }

    private val everyTick = UpdateInterval.periodic(1)

    fun entityId(packet: ClientboundMoveEntityPacket): Int = moveEntityId.getInt(packet)

    fun flipped(packet: ClientboundMoveEntityPacket, entityId: Int): ClientboundMoveEntityPacket {
        val yaw = Mth.packDegrees(flippedYaw(packet.yRot))
        val pitch = Mth.packDegrees(flippedPitch(packet.xRot))

        return if (packet.hasPosition()) {
            ClientboundMoveEntityPacket.PosRot(entityId, packet.positionDelta, yaw, pitch, packet.isOnGround)
        } else {
            ClientboundMoveEntityPacket.Rot(entityId, yaw, pitch, packet.isOnGround)
        }
    }

    fun flipped(packet: ClientboundEntityPositionSyncPacket): ClientboundEntityPositionSyncPacket =
        ClientboundEntityPositionSyncPacket(
            packet.id(),
            packet.position(),
            flippedYaw(packet.yRot()),
            flippedPitch(packet.xRot()),
            packet.onGround()
        )

    fun removedIds(packet: ClientboundRemoveEntitiesPacket): List<Int> = packet.entityIds()

    fun sendEveryTick(serverEntity: ServerEntity) {
        updateInterval.set(serverEntity, everyTick)
    }

    fun flippedYaw(yaw: Float): Float = -yaw

    fun flippedPitch(pitch: Float): Float = (-pitch).coerceIn(minimumValue = -MAX_PITCH, maximumValue = MAX_PITCH)
}
