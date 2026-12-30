package wiki.ecohub.core.nms.entity

import org.bukkit.Location
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * Proxy for creating packet-based holograms.
 */
interface HologramProxy {
    /**
     * Create a native hologram handle at [location] configured with [options].
     * The underlying entity is never added to the world.
     */
    fun createHandle(location: Location, options: HologramOptions): NativeHologramHandle
}
