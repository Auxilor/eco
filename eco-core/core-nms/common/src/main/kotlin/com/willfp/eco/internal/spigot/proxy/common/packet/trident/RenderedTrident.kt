package com.willfp.eco.internal.spigot.proxy.common.packet.trident

import java.util.UUID
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType

/**
 * A trident shown to players as an item display.
 *
 * @property uuid The trident's UUID.
 * @property displayType The entity type players are sent.
 * @property metadata The display's metadata, sent in place of the trident's.
 */
class RenderedTrident(
    val uuid: UUID,
    val displayType: EntityType<*>,
    val metadata: List<SynchedEntityData.DataValue<*>>
)
