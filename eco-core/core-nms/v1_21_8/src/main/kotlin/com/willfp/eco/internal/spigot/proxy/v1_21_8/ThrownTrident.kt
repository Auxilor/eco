package com.willfp.eco.internal.spigot.proxy.v1_21_8

import com.willfp.eco.core.packet.PacketListener
import com.willfp.eco.internal.spigot.proxies.ThrownTridentProxy
import com.willfp.eco.internal.spigot.proxy.common.packet.trident.ThrownTridentRenderer
import org.bukkit.event.Listener

class ThrownTrident : ThrownTridentProxy {
    override fun getListener(): Listener = ThrownTridentRenderer

    override fun getPacketListener(): PacketListener = ThrownTridentRenderer
}
