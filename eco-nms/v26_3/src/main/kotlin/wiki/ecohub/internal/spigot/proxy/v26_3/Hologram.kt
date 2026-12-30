package wiki.ecohub.internal.spigot.proxy.v26_3

import org.bukkit.Location
import wiki.ecohub.core.nms.entity.HologramProxy
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.internal.spigot.proxy.v26_3.hologram.HologramHandleV263
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * This version's [HologramProxy], creating packet-based text display holograms.
 */
class Hologram : HologramProxy {
    override fun createHandle(location: Location, options: HologramOptions): NativeHologramHandle = HologramHandleV263.create(location, options)
}
