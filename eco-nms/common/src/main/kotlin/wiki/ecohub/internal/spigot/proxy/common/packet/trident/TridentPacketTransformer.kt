package wiki.ecohub.internal.spigot.proxy.common.packet.trident

import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.protocol.game.ClientboundBundlePacket
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.world.phys.Vec3

private const val SHARED_FLAGS_ID = 0

/**
 * Rewrites the packets one player receives so thrown tridents with a model show as item displays.
 *
 * @constructor Create a transformer for one player.
 * @param tridents Every trident with a model, by entity ID.
 * @param shown The tridents already shown to the player as displays, by entity ID.
 */
class TridentPacketTransformer(
    private val tridents: Map<Int, RenderedTrident>,
    private val shown: MutableMap<Int, RenderedTrident>
) {
    /**
     * Rewrite a packet.
     *
     * @param packet The packet.
     * @return The packet to send instead, or null to send it unchanged.
     */
    fun transform(packet: Packet<*>): Packet<*>? {
        return when (packet) {
            is ClientboundBundlePacket -> transformBundle(packet)
            is ClientboundAddEntityPacket -> transformSpawn(packet)
            is ClientboundSetEntityDataPacket -> shown[packet.id()]?.let { trident ->
                ClientboundSetEntityDataPacket(
                    packet.id(),
                    trident.metadata + packet.packedItems().filter { it.id() == SHARED_FLAGS_ID }
                )
            }

            is ClientboundMoveEntityPacket -> transformMove(packet)
            is ClientboundEntityPositionSyncPacket -> packet.takeIf { it.id() in shown }
                ?.let(TridentPacketCodec::flipped)
            is ClientboundRemoveEntitiesPacket -> forgetRemoved(packet)
            else -> null
        }
    }

    private fun forgetRemoved(packet: ClientboundRemoveEntitiesPacket): Packet<*>? {
        TridentPacketCodec.removedIds(packet).forEach { shown.remove(it) }

        return null
    }

    private fun transformBundle(bundle: ClientboundBundlePacket): ClientboundBundlePacket? {
        var changed = false

        val subPackets = bundle.subPackets().flatMap { subPacket ->
            when (val transformed = transform(subPacket)) {
                null -> listOf(subPacket)
                is ClientboundBundlePacket -> transformed.subPackets().also { changed = true }
                else -> listOf(transformed).also { changed = true }
            }
        }

        @Suppress("UNCHECKED_CAST")
        return if (changed) ClientboundBundlePacket(subPackets as List<Packet<in ClientGamePacketListener>>) else null
    }

    private fun transformSpawn(spawn: ClientboundAddEntityPacket): ClientboundBundlePacket? {
        val trident = tridents[spawn.id]?.takeIf { it.uuid == spawn.uuid } ?: return null

        shown[spawn.id] = trident

        return ClientboundBundlePacket(
            listOf(
                ClientboundAddEntityPacket(
                    spawn.id,
                    spawn.uuid,
                    spawn.x,
                    spawn.y,
                    spawn.z,
                    TridentPacketCodec.flippedPitch(spawn.xRot),
                    TridentPacketCodec.flippedYaw(spawn.yRot),
                    trident.displayType,
                    0,
                    Vec3.ZERO,
                    TridentPacketCodec.flippedYaw(spawn.yHeadRot).toDouble()
                ),
                ClientboundSetEntityDataPacket(spawn.id, trident.metadata)
            )
        )
    }

    private fun transformMove(move: ClientboundMoveEntityPacket): ClientboundMoveEntityPacket? {
        if (!move.hasRotation() || shown.isEmpty()) {
            return null
        }

        val entityId = TridentPacketCodec.entityId(move)

        return if (entityId in shown) TridentPacketCodec.flipped(move, entityId) else null
    }
}
