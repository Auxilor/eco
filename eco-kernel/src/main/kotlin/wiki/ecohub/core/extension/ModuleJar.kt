package wiki.ecohub.core.extension

import java.io.File

/**
 * A module jar bundled inside a plugin jar, under `modules/`.
 *
 * @property name     The module's ID, from its manifest.
 * @property sha      The SHA-256 of the jar, as lowercase hex.
 * @property version  The module's version, from its manifest.
 * @property location The path of the jar inside the plugin jar.
 * @property source   The plugin jar holding it.
 */
data class ModuleJar(
    val name: String,
    val sha: String,
    val version: String,
    val location: String,
    val source: File
) {
    override fun toString(): String = "$name v$version"
}
