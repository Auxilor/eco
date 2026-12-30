@file:Suppress("DEPRECATION", "UnstableApiUsage")

package wiki.ecohub.core.platform

import org.bukkit.Bukkit
import org.bukkit.Keyed
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.Server
import org.bukkit.Tag
import org.bukkit.block.data.BlockData
import org.bukkit.command.CommandException
import org.bukkit.command.CommandSender
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.core.plugin as eco

/**
 * Run [command], without its leading slash, as the console, returning if it ran.
 */
fun Server.dispatchConsoleCommand(command: String): Boolean = consoleSender.dispatchCommand(command)

/**
 * Run [command], without its leading slash, as this sender, returning if it ran. A command that
 * fails, such as one naming an unknown item, is logged rather than thrown.
 */
fun CommandSender.dispatchCommand(command: String): Boolean =
    try {
        Bukkit.dispatchCommand(this, command)
    } catch (e: CommandException) {
        eco.logger.warning("Failed to run command /$command: ${(e.cause ?: e).message.orEmpty()}")
        false
    }

/**
 * Parse block data, such as `minecraft:oak_stairs[facing=north]`, or null if invalid.
 */
fun Server.createBlockDataOrNull(data: String): BlockData? = runCatching { createBlockData(data) }.getOrNull()

/**
 * If [key] is in [tag] in [registry], such as `blocks`, `minecraft:logs` and `minecraft:oak_log`.
 *
 * Always false for a registry whose tags the server software does not offer, such as `game_events` on Spigot.
 */
fun Server.isTagged(registry: String, tag: String, key: String): Boolean {
    val tagKey = NamespacedKey.fromString(tag) ?: return false
    val valueKey = NamespacedKey.fromString(key) ?: return false

    return when (registry) {
        Tag.REGISTRY_BLOCKS, Tag.REGISTRY_ITEMS -> isTagged(registry, tagKey, Registry.MATERIAL.get(valueKey))
        Tag.REGISTRY_FLUIDS -> isTagged(registry, tagKey, Registry.FLUID.get(valueKey))
        Tag.REGISTRY_ENTITY_TYPES -> isTagged(registry, tagKey, Registry.ENTITY_TYPE.get(valueKey))
        Tag.REGISTRY_GAME_EVENTS -> isTagged(registry, tagKey, Registry.GAME_EVENT.get(valueKey))
        else -> false
    }
}

/**
 * Register an event listener, owned by the running plugin.
 */
fun Server.registerListener(listener: Listener) {
    pluginManager.registerEvents(listener, eco)
}

/** @see ServerProfile.load */
val Server.profile: ServerProfile
    get() = ServerProfile.load()

/**
 * If the current thread ticks the server: the main thread, or any region's thread on Folia.
 *
 * An event fired from such a thread must not be marked as asynchronous.
 */
fun Server.isTickThread(): Boolean = isPrimaryThread

/**
 * If the current thread may touch server-wide state.
 */
fun Server.ownsGlobal(): Boolean =
    if (Platform.current.isFolia) Bukkit.isGlobalTickThread() else isPrimaryThread

/**
 * Run [block] on the global region, as a task of [plugin]. Always inline off Folia, and before
 * [plugin] is enabled: no region ticks until then, and Folia refuses tasks from a plugin that
 * is not enabled.
 */
inline fun Server.runGlobal(plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    if (!Platform.current.isFolia || Bukkit.isGlobalTickThread() || !plugin.isEnabled) {
        block()
    } else {
        plugin.scheduler.global().run { block() }
    }
}

private inline fun <reified T : Keyed> Server.isTagged(registry: String, tag: NamespacedKey, value: T?): Boolean =
    value != null && runCatching { getTag(registry, tag, T::class.java) }.getOrNull()?.isTagged(value) == true
