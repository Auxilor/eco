package wiki.ecohub.ui.display.bossbar

import net.kyori.adventure.bossbar.BossBar
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private val BUKKIT_STYLES = mapOf(
    "SOLID" to BossBar.Overlay.PROGRESS,
    "SEGMENTED_6" to BossBar.Overlay.NOTCHED_6,
    "SEGMENTED_10" to BossBar.Overlay.NOTCHED_10,
    "SEGMENTED_12" to BossBar.Overlay.NOTCHED_12,
    "SEGMENTED_20" to BossBar.Overlay.NOTCHED_20
)

private fun normalise(name: String): String =
    name.trim().replace(oldValue = "-", newValue = "_").replace(oldValue = " ", newValue = "_").uppercase(Locale.ROOT)

/**
 * The boss bar colour called [name], ignoring case, dashes and spaces, or null if there is none.
 */
fun bossBarColorOf(name: String): BossBar.Color? =
    BossBar.Color.entries.firstOrNull { it.name == normalise(name) }

/**
 * The boss bar overlay called [name], ignoring case, dashes and spaces, or null if there is none.
 * Bukkit's style names, such as `SOLID` and `SEGMENTED_6`, are accepted too.
 */
fun bossBarOverlayOf(name: String): BossBar.Overlay? {
    val normalised = normalise(name)
    return BossBar.Overlay.entries.firstOrNull { it.name == normalised } ?: BUKKIT_STYLES[normalised]
}

private val warned: MutableSet<String> = ConcurrentHashMap.newKeySet()

/**
 * The boss bar colour at [path], or [default] if it is missing or not a colour. A value that is
 * not a colour is logged the first time it is read.
 */
fun Config.getBossBarColor(path: String, default: BossBar.Color = BossBar.Color.WHITE): BossBar.Color =
    bossBarColorOf(getString(path)) ?: default.also { warnOnce("color", path, default) }

/**
 * The boss bar overlay at [path], or [default] if it is missing or not an overlay. A value that is
 * not an overlay is logged the first time it is read.
 */
fun Config.getBossBarOverlay(path: String, default: BossBar.Overlay = BossBar.Overlay.PROGRESS): BossBar.Overlay =
    bossBarOverlayOf(getString(path)) ?: default.also { warnOnce("style", path, default) }

private fun Config.warnOnce(option: String, path: String, default: Enum<*>) {
    val message = "Invalid boss bar $option '${getString(path)}' at $path, using $default"

    if (has(path) && warned.add(message)) {
        Eco.get().getEcoPlugin().logger.warning(message)
    }
}
