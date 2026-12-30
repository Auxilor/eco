package wiki.ecohub.core.platform

import java.util.concurrent.atomic.AtomicBoolean
import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.plugin.PluginManager

private const val ATTEMPTS = 10
private const val RETRY_DELAY_MILLIS = 5L

private val hasAbandonedSender = AtomicBoolean()

/**
 * Register [permission], under [parent] if there is one.
 *
 * Adding a permission recalculates every command sender the server knows. Another thread,
 * such as an RCON connection opening during startup, can be halfway through creating one, and
 * Bukkit then fails with a [NullPointerException] after the permission was already stored. The
 * recalculation is run again when that happens, so it reaches every sender.
 *
 * @param permission The permission, which must not be registered yet.
 * @param parent The permission that grants [permission], or null for none.
 */
fun PluginManager.registerPermission(permission: Permission, parent: Permission? = null) {
    if (parent != null) {
        retryRecalculation(first = { permission.addParent(parent, true) }, again = parent::recalculatePermissibles)
    }

    retryRecalculation(first = { addPermission(permission) }, again = permission::recalculatePermissibles)
}

/**
 * Run [first], then [again] for as long as it fails on a half created command sender.
 *
 * A sender whose connection died while it was being created is never finished, and fails every
 * recalculation until it is garbage collected. The permission is stored by then, so the online
 * players are recalculated on their own, and later calls do not wait for that sender again.
 */
private fun retryRecalculation(first: () -> Unit, again: () -> Unit) {
    var attemptsLeft = if (hasAbandonedSender.get()) 1 else ATTEMPTS
    var reachedEverySender = reachesEverySender(first)

    while (!reachedEverySender && attemptsLeft > 0) {
        Thread.sleep(RETRY_DELAY_MILLIS)
        attemptsLeft--
        reachedEverySender = reachesEverySender(again)
    }

    hasAbandonedSender.set(!reachedEverySender)

    if (!reachedEverySender) {
        Bukkit.getOnlinePlayers().forEach { player -> player.recalculatePermissions() }
    }
}

/**
 * Run [action], returning if it got past every command sender. Other failures are thrown.
 */
private fun reachesEverySender(action: () -> Unit): Boolean {
    val failure = runCatching(action).exceptionOrNull() ?: return true

    return if (failure is NullPointerException) false else throw failure
}
