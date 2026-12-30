package wiki.ecohub.game.world

import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.entity.isReachable
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.core.plugin as eco

/**
 * If the current thread may touch this dispatcher: its entity, else its location, else
 * server-wide state.
 */
fun Dispatcher<*>.isOwned(): Boolean {
    val target = dispatcher
    if (target is Entity) {
        return target.isOwned()
    }

    val location = location ?: return Bukkit.getServer().ownsGlobal()
    return location.isOwned()
}

/**
 * If this dispatcher can be touched from here: its entity, else its location, else server-wide
 * state. Always `true` off Folia.
 */
fun Dispatcher<*>.isReachable(): Boolean {
    if (!Platform.current.isFolia) {
        return true
    }

    val target = dispatcher
    if (target is Entity) {
        return target.isReachable()
    }

    val location = location ?: return Bukkit.isGlobalTickThread()
    return location.isReachable()
}

/**
 * Run [block] on the region owning this dispatcher, as a task of [plugin]. Always inline off Folia.
 */
inline fun Dispatcher<*>.runOwned(plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    val target = dispatcher
    if (target is Entity) {
        target.runOwned(plugin, block)
        return
    }

    val location = location
    if (location != null) {
        location.runOwned(plugin, block)
    } else {
        Bukkit.getServer().runGlobal(plugin, block)
    }
}
