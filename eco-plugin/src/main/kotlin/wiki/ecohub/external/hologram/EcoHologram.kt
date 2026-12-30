package wiki.ecohub.external.hologram

import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.entity.NativeHologramHandle
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramOptions
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Packet-based [Hologram] whose visibility is managed by a [HologramTracker].
 *
 * Registers itself with the tracker on creation.
 *
 * @property handle The native hologram.
 * @param location The location.
 * @param options The hologram options.
 * @param tracker The tracker.
 */
class EcoHologram(
    val handle: NativeHologramHandle,
    location: Location,
    options: HologramOptions,
    private val tracker: HologramTracker
) : Hologram {
    private val visibleByDefault = options.isVisibleByDefault

    // When visibleByDefault: this is the opt-out (hidden) set.
    // When not: this is the opt-in (shown) set.
    private val exceptions: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var contents: List<String> = options.contents

    @Volatile
    private var removed = false

    // Cloned so later mutation of the Location the caller passed in doesn't silently
    // desync this hologram's position (consistent with setLocation, which also clones).
    @Volatile
    private var loc: Location = location.clone()

    init {
        tracker.register(this)
    }

    /**
     * Get the current lines.
     *
     * @return The lines.
     */
    fun currentContents(): List<String> = contents

    /** Whether [player] is eligible to see this hologram (ignores distance; tracker handles range). */
    fun shouldSee(player: Player): Boolean {
        if (removed) return false
        val inSet = exceptions.contains(player.uniqueId)
        return if (visibleByDefault) !inSet else inSet
    }

    override fun remove() {
        if (removed) return
        removed = true
        tracker.unregister(this)
    }

    override fun setContents(contents: List<String>) {
        this.contents = ArrayList(contents)
        tracker.pushContents(this)
    }

    override fun hide(player: Player) {
        if (visibleByDefault) {
            exceptions.add(player.uniqueId)
        } else {
            exceptions.remove(player.uniqueId)
        }
        tracker.refreshFor(player)
    }

    override fun show(player: Player) {
        if (visibleByDefault) {
            exceptions.remove(player.uniqueId)
        } else {
            exceptions.add(player.uniqueId)
        }
        tracker.refreshFor(player)
    }

    override fun setLocation(location: Location) {
        this.loc = location.clone()
        tracker.pushLocation(this)
    }

    override fun getLocation(): Location = loc.clone()
}
