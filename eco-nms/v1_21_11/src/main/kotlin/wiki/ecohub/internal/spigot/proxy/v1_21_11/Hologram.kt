package wiki.ecohub.internal.spigot.proxy.v1_21_11

import org.bukkit.Location
import wiki.ecohub.core.nms.entity.HologramProxy
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.internal.spigot.proxy.v1_21_11.hologram.HologramHandleV12111
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * This version's [HologramProxy], creating packet-based text display holograms.
 */
class Hologram : HologramProxy {
    override fun createHandle(location: Location, options: HologramOptions): NativeHologramHandle = HologramHandleV12111.create(location, options)
}
