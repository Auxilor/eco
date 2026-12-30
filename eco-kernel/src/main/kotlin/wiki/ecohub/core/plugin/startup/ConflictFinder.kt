package wiki.ecohub.core.plugin.startup

import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.containsIgnoreCase
import wiki.ecohub.util.attempt
import java.io.File
import java.util.zip.ZipFile

/**
 * Finds plugins that are likely to conflict with eco by loading their own Kotlin.
 */
object ConflictFinder {
    /**
     * Find the plugins that load Kotlin through libraries or shade it into their jar.
     *
     * Plugins in `conflicts.whitelist` are skipped.
     *
     * @param eco The eco plugin.
     * @return The conflicts found.
     */
    fun searchForConflicts(eco: EcoPlugin): List<Conflict> {
        return Bukkit.getPluginManager().plugins
            .filterNot { eco.configYml.getStrings("conflicts.whitelist").containsIgnoreCase(it.name) }
            .mapNotNull { plugin -> attempt { getConflict(plugin) }.getOrNull() }
    }

    private fun getConflict(plugin: Plugin): Conflict? {
        @Suppress("DEPRECATION")
        if (plugin.description.libraries.any { it.contains("kotlin-stdlib") }) {
            return Conflict(plugin, ConflictType.LIB_LOADER)
        }

        val location = plugin::class.java.protectionDomain.codeSource.location
        val file = File(location.toURI())

        if (!file.exists() || file.name.contains("PolymartHelper")) {
            return null
        }

        ZipFile(file).use { zip ->
            for (entry in zip.entries()) {
                if (entry.name.startsWith("kotlin/") || entry.name.startsWith("kotlinx/")) {
                    return Conflict(plugin, ConflictType.KOTLIN_SHADE)
                }
            }
        }

        return null
    }
}

/**
 * A plugin that is likely to conflict with eco.
 *
 * @property plugin The plugin.
 * @property conflictType Why it conflicts.
 */
data class Conflict(
    val plugin: Plugin,
    val conflictType: ConflictType
) {
    /**
     * The warning to log for the conflict.
     */
    val conflictMessage: String
        get() = "${plugin.name} will likely conflict with eco! Reason: ${conflictType.friendlyMessage}"
}

/**
 * Why a plugin is likely to conflict with eco.
 *
 * @property friendlyMessage The reason, as shown in the warning.
 */
enum class ConflictType(
    val friendlyMessage: String
) {
    /**
     * Kotlin is loaded as a library through plugin.yml.
     */
    LIB_LOADER("Kotlin found in libraries (lib-loader)"),
    /**
     * Kotlin is shaded into the plugin jar.
     */
    KOTLIN_SHADE("Kotlin shaded into jar");
}
