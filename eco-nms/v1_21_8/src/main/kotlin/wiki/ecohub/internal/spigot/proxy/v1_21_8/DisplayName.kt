package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.kyori.adventure.text.Component
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.Entity
import org.bukkit.craftbukkit.entity.CraftLivingEntity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.item.DisplayNameProxy
import wiki.ecohub.core.nms.packet.Packet
import wiki.ecohub.game.entity.player.sendPacket
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import java.util.Optional
import net.minecraft.network.chat.Component as NMSComponent

/**
 * This version's [DisplayNameProxy], sending client-side custom names as entity data packets.
 */
@Suppress("UNCHECKED_CAST")
class DisplayName : DisplayNameProxy {
    private val displayNameAccessor = Entity::class.java
        .declaredFields
        .filter { it.type == EntityDataAccessor::class.java }
        .toList()[2]
        .apply { isAccessible = true }
        .get(null) as EntityDataAccessor<Optional<NMSComponent>>

    private val customNameVisibleAccessor = Entity::class.java
        .declaredFields
        .filter { it.type == EntityDataAccessor::class.java }
        .toList()[3]
        .apply { isAccessible = true }
        .get(null) as EntityDataAccessor<Boolean>

    override fun setClientsideDisplayName(
        entity: LivingEntity,
        player: Player,
        displayName: Component,
        visible: Boolean
    ) {
        val livingEntity = entity
        if (livingEntity !is CraftLivingEntity) {
            return
        }

        val nmsComponent = displayName.toNMS()

        val nmsEntity = livingEntity.handle

        val packet = ClientboundSetEntityDataPacket(
            nmsEntity.id,
            listOf(
                SynchedEntityData.DataValue.create(displayNameAccessor, Optional.of(nmsComponent)),
                SynchedEntityData.DataValue.create(customNameVisibleAccessor, visible)
            )
        )

        player.sendPacket(Packet(packet))
    }
}
