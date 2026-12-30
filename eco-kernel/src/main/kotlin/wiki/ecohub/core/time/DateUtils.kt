package wiki.ecohub.core.time

import org.bukkit.Bukkit
import wiki.ecohub.config.Config
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Fire this trigger for every online player, at their location.
 */
fun Trigger.dispatchForOnlinePlayers() {
    for (player in Bukkit.getServer().onlinePlayers) {
        player.runOwned {
            if (player.isOnline) {
                dispatch(
                    player.toDispatcher(),
                    TriggerData(
                        player = player,
                        location = player.location
                    )
                )
            }
        }
    }
}

/**
 * The strings at [key], which may be a single string or a list.
 */
fun Config.getStringOrStrings(key: String): List<String> =
    getStringsOrNull(key) ?: listOfNotNull(getStringOrNull(key))

/**
 * The strings at whichever of [keys] is set first, each of which may be a single string or a list.
 */
fun Config.getStringOrStrings(keys: List<String>): List<String> =
    keys.firstOrNull { has(it) }?.let { getStringOrStrings(it) }.orEmpty()

/**
 * The strings at whichever of [keys] is set first, each of which may be a single string or a list,
 * or null if none are set.
 */
fun Config.getStringOrStringsOrNull(vararg keys: String): List<String>? =
    keys.firstOrNull { has(it) }?.let { getStringOrStrings(it) }
