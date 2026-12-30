package wiki.ecohub.rules.holder

import org.bukkit.Bukkit
import org.bukkit.NamespacedKey

/**
 * Fires the holder events of one dispatcher. Accessed only on the thread that owns the dispatcher.
 */
internal class HolderEvents(private val dispatcher: Dispatcher<*>) {
    // The holders events were last fired for, by id. Kept through a reset, so a reload only fires for
    // holders that really came or went.
    private var announced = emptyMap<NamespacedKey, ProvidedHolder>()

    private var announcedSnapshot = emptyList<ProvidedHolder>()

    private var settlingReset = false

    /** Holds back disable events until every provider has been asked again. */
    fun startReset() {
        settlingReset = true
    }

    /**
     * Fire holder events per holder id: enable when an id is first provided, disable when its last
     * copy goes. During a reset, disables wait until every provider has been asked again.
     *
     * @param after The provided holders now applied.
     * @param holdersChanged If any holder came, went or changed.
     * @param isFullyAsked If no provider is waiting to be asked again.
     */
    fun fire(after: List<ProvidedHolder>, holdersChanged: Boolean, isFullyAsked: Boolean) {
        val settled = settlingReset && isFullyAsked
        if (!holdersChanged && !settled) {
            return
        }

        val current = LinkedHashMap<NamespacedKey, ProvidedHolder>()
        for (ph in after) {
            current.putIfAbsent(ph.holder.id, ph)
        }

        val enabled = current.filterKeys { it !in announced }
        val disabled = if (settlingReset && !settled) emptyMap() else announced.filterKeys { it !in current }
        val before = announcedSnapshot

        if (settlingReset && !settled) {
            announced = announced + enabled
        } else {
            settlingReset = false
            announced = current
            announcedSnapshot = after
        }

        if (enabled.isEmpty() && disabled.isEmpty()) {
            return
        }

        for (ph in enabled.values) {
            Bukkit.getPluginManager().callEvent(HolderEnableEvent(dispatcher, ph, after))
        }

        for (ph in disabled.values) {
            Bukkit.getPluginManager().callEvent(HolderDisableEvent(dispatcher, ph, before))
        }

        @Suppress("DEPRECATION")
        Bukkit.getPluginManager().callEvent(HolderProvideEvent(dispatcher, after))
    }
}
