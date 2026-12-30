package wiki.ecohub.core.plugin.startup

import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.FoliaSupport.requireSupported
import java.util.concurrent.ConcurrentHashMap

/**
 * Guards features that Folia does not support.
 *
 * Each feature is logged the first time it is reached on Folia, and only the first time:
 * a warning repeated once per call is a warning nobody reads.
 */
object FoliaSupport {
    /**
     * Features already logged, so that each is reported once per server.
     */
    private val WARNED: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * Get if a feature is unavailable on this server, logging it the first time.
     *
     * For features that can be skipped. Use [requireSupported] where
     * skipping would silently return a wrong answer.
     *
     * @param feature The feature, named as a user would recognise it.
     * @return If the feature is unavailable.
     */
    @JvmStatic
    fun isUnsupported(feature: String): Boolean {
        if (!Platform.current.isFolia) {
            return false
        }

        warnOnce(feature)

        return true
    }

    /**
     * Throw if a feature is unavailable on this server, logging it the first time.
     *
     * For features with no meaningful degraded behaviour, where continuing would return
     * something wrong rather than something reduced.
     *
     * @param feature The feature, named as a user would recognise it.
     * @throws UnsupportedOperationException If running on Folia.
     */
    @JvmStatic
    fun requireSupported(feature: String) {
        if (!Platform.current.isFolia) {
            return
        }

        warnOnce(feature)

        throw UnsupportedOperationException(
            "$feature is not supported on Folia."
        )
    }

    private fun warnOnce(feature: String) {
        if (!WARNED.add(feature)) {
            return
        }

        Eco.get().getEcoPlugin().logger.warning(
            "$feature is not supported on Folia, so it cannot be used."
        )
    }
}
