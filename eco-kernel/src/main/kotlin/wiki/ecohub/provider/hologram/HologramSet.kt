package wiki.ecohub.provider.hologram

import org.bukkit.Location
import java.util.concurrent.ConcurrentHashMap

/**
 * Holograms kept by key, such as one per placed block: [show] creates a key's hologram or updates
 * the one it has.
 *
 * @param K The key.
 */
class HologramSet<K : Any> {
    private val holograms = ConcurrentHashMap<K, Hologram>()

    /**
     * Show [lines] at [location] for [key], updating its hologram if it has one.
     *
     * @param key The key.
     * @param location Where the hologram is.
     * @param lines The lines, already formatted.
     */
    fun show(key: K, location: Location, lines: List<String>) {
        show(key, location, HologramOptions.builder().contents(lines).build())
    }

    /**
     * Show a hologram made from [options] at [location] for [key], updating its contents and
     * location if it already has one.
     *
     * @param key The key.
     * @param location Where the hologram is.
     * @param options The hologram's options, its contents already formatted.
     */
    fun show(key: K, location: Location, options: HologramOptions) {
        val existing = holograms[key]

        if (existing == null) {
            holograms[key] = HologramManager.createHologram(location, options)
        } else {
            existing.setContents(options.contents)
            existing.setLocation(location)
        }
    }

    /**
     * The hologram for [key], if it has one.
     *
     * @param key The key.
     * @return The hologram.
     */
    operator fun get(key: K): Hologram? = holograms[key]

    /**
     * Every key with a hologram.
     *
     * @return The keys.
     */
    fun keys(): Set<K> = holograms.keys.toSet()

    /**
     * Remove [key]'s hologram.
     *
     * @param key The key.
     */
    fun remove(key: K) {
        holograms.remove(key)?.remove()
    }

    /**
     * Remove the holograms of every key matching [predicate].
     *
     * @param predicate If a key's hologram is removed.
     */
    fun removeIf(predicate: (K) -> Boolean) {
        for (key in holograms.keys) {
            if (predicate(key)) {
                remove(key)
            }
        }
    }

    /**
     * Remove every hologram.
     */
    fun clear() {
        for (key in holograms.keys) {
            remove(key)
        }
    }
}
