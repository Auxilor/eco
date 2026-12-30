package wiki.ecohub.internal.spigot.proxy.common.packet.trident

import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import java.util.UUID

/**
 * How a thrown trident is shown to players.
 *
 * @property uuid The UUID of the trident.
 * @property displayType The entity type sent in place of the trident.
 * @property metadata The entity data of the display entity.
 */
class RenderedTrident(
    val uuid: UUID,
    val displayType: EntityType<*>,
    val metadata: List<SynchedEntityData.DataValue<*>>
)
