package wiki.ecohub.provider.hologram

import org.bukkit.Location
import wiki.ecohub.core.Eco

/**
 * Class to create holograms.
 *
 * Unlike the other classes in this package's siblings, this does not delegate to third-party
 * plugin providers: holograms are created by eco itself and are always available.
 */
object HologramManager {
    /**
     * Create a hologram with default options.
     *
     * @param location The location.
     * @param contents The contents for the hologram, one entry per line.
     * @return The hologram.
     */
    @JvmStatic
    fun createHologram(
        location: Location,
        contents: List<String>
    ): Hologram = createHologram(location, HologramOptions.builder().contents(contents).build())

    /**
     * Create a hologram with custom options.
     *
     * @param location The location.
     * @param options  The hologram options.
     * @return The hologram.
     */
    @JvmStatic
    fun createHologram(
        location: Location,
        options: HologramOptions
    ): Hologram = Eco.get().createHologram(location, options)
}
