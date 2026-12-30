package wiki.ecohub.core.event

import org.bukkit.Bukkit
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.core.nms.packet.PacketPriority
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.util.attemptExternal
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Level

private class RegisteredPacketListener(
    val plugin: EcoPlugin,
    val listener: PacketListener
)

private val listeners = ConcurrentHashMap<PacketPriority, MutableList<RegisteredPacketListener>>()

/**
 * Pass this packet event to every registered listener's `onSend`, lowest priority first.
 *
 * Exceptions and linkage errors from a listener are logged, and the other listeners still run.
 */
fun PacketEvent.handleSend() {
    for (priority in PacketPriority.entries) {
        for (listener in listeners[priority].orEmpty()) {
            attemptExternal {
                listener.listener.onSend(this)
            }.onFailure { e ->
                listener.plugin.logger.log(
                    Level.WARNING,
                    "Exception in packet listener ${listener.listener.javaClass.name}" +
                            " for packet ${packet.handle.javaClass.name}!",
                    e
                )
            }
        }
    }
}

/**
 * Pass this packet event to every registered listener's `onReceive`, lowest priority first.
 *
 * Exceptions and linkage errors from a listener are logged, and the other listeners still run.
 */
fun PacketEvent.handleReceive() {
    for (priority in PacketPriority.entries) {
        for (listener in listeners[priority].orEmpty()) {
            attemptExternal {
                listener.listener.onReceive(this)
            }.onFailure { e ->
                listener.plugin.logger.log(
                    Level.WARNING,
                    "Exception in packet listener ${listener.listener.javaClass.name}" +
                            " for packet ${packet.handle.javaClass.name}!",
                    e
                )
            }
        }
    }
}

/**
 * The [EventManager] for a plugin, registering Bukkit listeners and packet listeners.
 *
 * @param plugin The plugin.
 */
class EcoEventManager(private val plugin: EcoPlugin) : EventManager {
    override fun registerListener(listener: Listener) {
        Bukkit.getPluginManager().registerEvents(listener, plugin)
    }

    override fun unregisterListener(listener: Listener) {
        HandlerList.unregisterAll(listener)
    }

    override fun unregisterAllListeners() {
        HandlerList.unregisterAll(plugin)
        for (value in listeners.values) {
            value.removeIf { it.plugin == plugin }
        }
    }

    override fun registerPacketListener(listener: PacketListener) {
        listeners.getOrPut(listener.getPriority()) { CopyOnWriteArrayList() }.add(
            RegisteredPacketListener(
                plugin,
                listener
            )
        )
    }
}
