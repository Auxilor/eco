package wiki.ecohub.internal.spigot.proxy.v26_1_2

import org.bukkit.Location
import wiki.ecohub.core.nms.entity.HologramProxy
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.internal.spigot.proxy.v26_1_2.hologram.HologramHandleV2612
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * This version's [HologramProxy], creating packet-based text display holograms.
 */
class Hologram : HologramProxy {
    override fun createHandle(location: Location, options: HologramOptions): NativeHologramHandle = HologramHandleV2612.create(location, options)
}
