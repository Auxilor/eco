package com.willfp.eco.internal.spigot.proxy.common.packet.trident

import java.lang.reflect.Field
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.server.level.ServerEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.PositionMoveRotation

/**
 * The packet parts of thrown trident rendering whose shape changes between versions.
 *
 * Projectiles store yaw and pitch with the opposite sign to every other entity, so a projectile
 * shown as another entity type has its rotation flipped.
 */
object TridentPacketCodec {
    private const val MAX_PITCH = 90f

    private val moveEntityId: Field = ClientboundMoveEntityPacket::class.java
        .getDeclaredField("entityId")
        .apply { isAccessible = true }

    private val updateInterval: Field = ServerEntity::class.java
        .getDeclaredField("updateInterval")
        .apply { isAccessible = true }

    fun entityId(packet: ClientboundMoveEntityPacket): Int = moveEntityId.getInt(packet)

    fun flipped(packet: ClientboundMoveEntityPacket, entityId: Int): ClientboundMoveEntityPacket {
        val yaw = Mth.packDegrees(flippedYaw(packet.yRot))
        val pitch = Mth.packDegrees(flippedPitch(packet.xRot))

        return if (packet.hasPosition()) {
            ClientboundMoveEntityPacket.PosRot(entityId, packet.xa, packet.ya, packet.za, yaw, pitch, packet.isOnGround)
        } else {
            ClientboundMoveEntityPacket.Rot(entityId, yaw, pitch, packet.isOnGround)
        }
    }

    fun flipped(packet: ClientboundEntityPositionSyncPacket): ClientboundEntityPositionSyncPacket {
        val values = packet.values()

        return ClientboundEntityPositionSyncPacket(
            packet.id(),
            PositionMoveRotation(
                values.position(),
                values.deltaMovement(),
                flippedYaw(values.yRot()),
                flippedPitch(values.xRot())
            ),
            packet.onGround()
        )
    }

    fun removedIds(packet: ClientboundRemoveEntitiesPacket): List<Int> = packet.entityIds

    fun sendEveryTick(serverEntity: ServerEntity) {
        updateInterval.setInt(serverEntity, 1)
    }

    fun flippedYaw(yaw: Float): Float = -yaw

    fun flippedPitch(pitch: Float): Float = (-pitch).coerceIn(minimumValue = -MAX_PITCH, maximumValue = MAX_PITCH)
}
