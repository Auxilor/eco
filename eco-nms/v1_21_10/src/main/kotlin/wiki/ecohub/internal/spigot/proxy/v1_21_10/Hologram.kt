package wiki.ecohub.internal.spigot.proxy.v1_21_10

import org.bukkit.Location
import wiki.ecohub.core.nms.entity.HologramProxy
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.internal.spigot.proxy.v1_21_10.hologram.HologramHandleV12110
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * This version's [HologramProxy], creating packet-based text display holograms.
 */
class Hologram : HologramProxy {
    override fun createHandle(location: Location, options: HologramOptions): NativeHologramHandle = HologramHandleV12110.create(location, options)
}
