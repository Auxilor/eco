package wiki.ecohub.core.nms.packet

/**
 * The priority (order) of packet listeners.
 */
enum class PacketPriority {
    /**
     * Ran first.
     */
    LOWEST,

    /**
     * Ran second.
     */
    LOW,

    /**
     * Ran third.
     */
    NORMAL,

    /**
     * Ran fourth.
     */
    HIGH,

    /**
     * Ran last.
     */
    HIGHEST
}
