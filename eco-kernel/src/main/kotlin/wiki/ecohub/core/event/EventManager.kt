package wiki.ecohub.core.event

import org.bukkit.event.Listener
import wiki.ecohub.core.nms.packet.PacketListener

/**
 * Manages listeners for a plugin.
 */
interface EventManager {
    /**
     * Register a listener with bukkit.
     *
     * @param listener The listener to register.
     */
    fun registerListener(listener: Listener)

    /**
     * Unregister a listener with bukkit.
     *
     * @param listener The listener to unregister.
     */
    fun unregisterListener(listener: Listener)

    /**
     * Unregister all listeners associated with the plugin.
     */
    fun unregisterAllListeners()

    /**
     * Register a packet listener.
     *
     * @param listener The listener.
     */
    fun registerPacketListener(listener: PacketListener)
}
