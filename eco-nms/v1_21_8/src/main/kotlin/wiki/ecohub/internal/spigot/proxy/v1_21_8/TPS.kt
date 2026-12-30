package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.Bukkit
import org.bukkit.craftbukkit.CraftServer
import wiki.ecohub.core.nms.server.TPSProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.internal.spigot.proxy.common.SpigotInternals

/**
 * This version's [TPSProxy].
 *
 * Reads the 1 minute average on Paper and the Spigot TPS otherwise.
 */
class TPS : TPSProxy {
    override fun getTPS(): Double =
        if (Platform.current.isPaper) {
            (Bukkit.getServer() as CraftServer).handle.server.tps1.average
        } else {
            SpigotInternals.tps()
        }
}
