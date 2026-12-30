package wiki.ecohub.core.nms.server

/**
 * Proxy for reading the server TPS.
 */
interface TPSProxy {
    /**
     * Get the server ticks per second.
     *
     * @return The TPS.
     */
    fun getTPS(): Double
}
