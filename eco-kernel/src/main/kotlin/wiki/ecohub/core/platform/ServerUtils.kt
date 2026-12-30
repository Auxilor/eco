@file:JvmName("ServerUtilsExtensions")

package wiki.ecohub.core.platform

import wiki.ecohub.core.Eco

/**
 * Utilities / API methods for the server.
 */
object ServerUtils {
    /**
     * Get the current server TPS.
     *
     * The value is capped at 20, so a server running above nominal speed still reports 20.
     *
     * @return The TPS, at most 20.
     */
    @JvmStatic
    fun getTps(): Double = minOf(a = Eco.get().getTPS(), b = 20.0)
}
