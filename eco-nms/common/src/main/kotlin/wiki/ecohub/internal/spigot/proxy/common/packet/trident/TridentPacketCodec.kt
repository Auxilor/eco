package wiki.ecohub.internal.spigot.proxy.common.packet.trident

import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.server.level.ServerEntity
import net.minecraft.util.Mth
import net.minecraft.world.entity.PositionMoveRotation
import java.lang.reflect.Field

/**
 * Reads and rebuilds the packets of a thrown trident for the version this module targets.
 */
object TridentPacketCodec {
    private const val MAX_PITCH = 90f

    private val moveEntityId: Field = ClientboundMoveEntityPacket::class.java
        .getDeclaredField("entityId")
        .apply { isAccessible = true }

    private val updateInterval: Field = ServerEntity::class.java
        .getDeclaredField("updateInterval")
        .apply { isAccessible = true }

    /**
     * Get the entity ID of a move packet.
     *
     * @param packet The packet.
     * @return The entity ID.
     */
    fun entityId(packet: ClientboundMoveEntityPacket): Int = moveEntityId.getInt(packet)

    /**
     * Rebuild a move packet with its rotation flipped for a display entity.
     *
     * @param packet The packet.
     * @param entityId The entity ID.
     * @return The flipped packet.
     */
    fun flipped(packet: ClientboundMoveEntityPacket, entityId: Int): ClientboundMoveEntityPacket {
        val yaw = Mth.packDegrees(flippedYaw(packet.yRot))
        val pitch = Mth.packDegrees(flippedPitch(packet.xRot))

        return if (packet.hasPosition()) {
            ClientboundMoveEntityPacket.PosRot(entityId, packet.xa, packet.ya, packet.za, yaw, pitch, packet.isOnGround)
        } else {
            ClientboundMoveEntityPacket.Rot(entityId, yaw, pitch, packet.isOnGround)
        }
    }

    /**
     * Rebuild a position sync packet with its rotation flipped for a display entity.
     *
     * @param packet The packet.
     * @return The flipped packet.
     */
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

    /**
     * Get the entity IDs a remove packet removes.
     *
     * @param packet The packet.
     * @return The entity IDs.
     */
    fun removedIds(packet: ClientboundRemoveEntitiesPacket): List<Int> = packet.entityIds

    /**
     * Make the server send an entity's movement every tick.
     *
     * @param serverEntity The tracked entity.
     */
    fun sendEveryTick(serverEntity: ServerEntity) {
        updateInterval.setInt(serverEntity, 1)
    }

    /**
     * Flip a trident's yaw to a display entity's yaw.
     *
     * @param yaw The yaw.
     * @return The flipped yaw.
     */
    fun flippedYaw(yaw: Float): Float = -yaw

    /**
     * Flip a trident's pitch to a display entity's pitch.
     *
     * @param pitch The pitch.
     * @return The flipped pitch, between -90 and 90.
     */
    fun flippedPitch(pitch: Float): Float = (-pitch).coerceIn(minimumValue = -MAX_PITCH, maximumValue = MAX_PITCH)
}
