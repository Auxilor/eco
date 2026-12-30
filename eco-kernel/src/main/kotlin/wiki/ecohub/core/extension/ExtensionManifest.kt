package wiki.ecohub.core.extension

import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.nodes.MappingNode
import org.yaml.snakeyaml.nodes.SequenceNode
import wiki.ecohub.core.Version
import wiki.ecohub.core.plugin.child
import wiki.ecohub.core.plugin.scalarOrNull
import java.io.File
import java.io.InputStream
import java.io.StringReader
import java.util.jar.JarFile

/**
 * The contents of an extension's `extension.yml`.
 *
 * ```yaml
 * id: my-extension
 * main: com.example.MyExtension
 * version: 1.0.0
 * authors:
 *   - Example
 * depends:
 *   - other-extension
 * soft-depends:
 *   - optional-extension
 * minimum-plugin-version: 2026.43
 * ```
 *
 * @property id                   The unique ID, made of lowercase letters, numbers, `-` and `_`.
 * @property main                 The fully qualified name of the [Extension] class.
 * @property version              The version of the extension.
 * @property authors              The authors, if any.
 * @property depends              The IDs of the extensions that must load before this one.
 * @property softDepends          The IDs of the extensions that load before this one when present, but are not needed.
 * @property minimumPluginVersion The lowest version of the owning plugin this works on, if any.
 */
data class ExtensionManifest(
    val id: String,
    val main: String,
    val version: String,
    val authors: List<String> = emptyList(),
    val depends: List<String> = emptyList(),
    val softDepends: List<String> = emptyList(),
    val minimumPluginVersion: Version? = null
) {
    /**
     * Static members of [ExtensionManifest].
     */
    companion object {
        /**
         * The name of the manifest inside an extension jar.
         */
        const val FILE_NAME = "extension.yml"

        private val ID_PATTERN = Regex("[a-z0-9_-]+")

        /**
         * Read the manifest of an extension jar.
         *
         * @param jar The jar.
         * @return The manifest.
         * @throws InvalidExtensionException If the manifest is missing or malformed.
         */
        fun read(jar: File): ExtensionManifest = JarFile(jar).use { jarFile ->
            val entry = jarFile.getJarEntry(FILE_NAME)
                ?: throw InvalidExtensionException("Missing $FILE_NAME")

            jarFile.getInputStream(entry).use(::parse)
        }

        /**
         * Parse a manifest.
         *
         * Scalars are taken as the literal text authored, so that `version: 2026.30`
         * does not lose its trailing zero by being read as a number.
         *
         * @param stream The contents of the manifest.
         * @return The manifest.
         * @throws InvalidExtensionException If the manifest is malformed.
         */
        fun parse(stream: InputStream): ExtensionManifest {
            val root = StringReader(stream.readBytes().toString(Charsets.UTF_8)).use { Yaml().compose(it) } as? MappingNode
                ?: throw InvalidExtensionException("$FILE_NAME is empty or not a mapping")

            val id = root.required("id")
            if (!ID_PATTERN.matches(id)) {
                throw InvalidExtensionException("Invalid id '$id', use lowercase letters, numbers, - and _")
            }

            return ExtensionManifest(
                id = id,
                main = root.required("main"),
                version = root.required("version"),
                authors = root.strings("authors"),
                depends = root.strings("depends"),
                softDepends = root.strings("soft-depends"),
                minimumPluginVersion = root.child("minimum-plugin-version").scalarOrNull()?.let { Version(it) }
            )
        }

        private fun MappingNode.required(key: String): String =
            child(key).scalarOrNull()?.takeIf { it.isNotBlank() }
                ?: throw InvalidExtensionException("Missing '$key' in $FILE_NAME")

        private fun MappingNode.strings(key: String): List<String> =
            (child(key) as? SequenceNode)?.value.orEmpty().mapNotNull { it.scalarOrNull() }
    }
}
