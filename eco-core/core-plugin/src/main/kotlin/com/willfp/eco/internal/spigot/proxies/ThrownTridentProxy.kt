package com.willfp.eco.internal.spigot.proxies

import com.willfp.eco.core.packet.PacketListener
import org.bukkit.event.Listener

interface ThrownTridentProxy {
    fun getListener(): Listener

    fun getPacketListener(): PacketListener
}
