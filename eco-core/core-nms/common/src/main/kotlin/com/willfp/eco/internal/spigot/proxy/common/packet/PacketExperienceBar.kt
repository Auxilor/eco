package com.willfp.eco.internal.spigot.proxy.common.packet

import com.willfp.eco.core.packet.PacketEvent
import com.willfp.eco.core.packet.PacketListener
import com.willfp.eco.internal.spigot.experience.ExperienceBarService
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket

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
