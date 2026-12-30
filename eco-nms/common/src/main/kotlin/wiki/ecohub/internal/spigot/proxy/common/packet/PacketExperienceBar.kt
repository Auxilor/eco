package wiki.ecohub.internal.spigot.proxy.common.packet

import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.ui.display.experiencebar.ExperienceBarService

/**
 * Rewrites the experience a player is sent to what the [ExperienceBarService] shows them.
 *
 * @param service The experience bar service.
 */
class PacketExperienceBar(
    private val service: ExperienceBarService
) : PacketListener {
    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundSetExperiencePacket ?: return
        val display = service.displayFor(event.player) ?: return

        event.packet.handle = ClientboundSetExperiencePacket(
            display.progress,
            packet.totalExperience,
            display.level
        )
    }
}
