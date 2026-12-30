package wiki.ecohub.internal.spigot.proxy.common.packet

import com.github.benmanes.caffeine.cache.Caffeine
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.event.PlayerOpenAdvancementsEvent
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener

/**
 * Calls `PlayerOpenAdvancementsEvent` when a player opens the advancements screen.
 *
 * Fires once per opening, and only if the event has listeners.
 */
object PacketSeenAdvancements : PacketListener {
    // Keyed by the Bukkit player: weak keys compare by identity, and eco wrappers are not stable.
    private val openScreens = Caffeine.newBuilder()
        .weakKeys()
        .build<Player, Boolean>()
        .asMap()

    override fun onReceive(event: PacketEvent) {
        val packet = event.packet.handle as? ServerboundSeenAdvancementsPacket ?: return
        val player = event.player

        when (packet.action) {
            ServerboundSeenAdvancementsPacket.Action.OPENED_TAB -> {
                if (openScreens.putIfAbsent(player, true) != null) {
                    return
                }

                if (PlayerOpenAdvancementsEvent.getHandlerList().registeredListeners.isEmpty()) {
                    return
                }

                Bukkit.getPluginManager().callEvent(PlayerOpenAdvancementsEvent(player))
            }

            ServerboundSeenAdvancementsPacket.Action.CLOSED_SCREEN -> {
                openScreens.remove(player)
            }
        }
    }
}
