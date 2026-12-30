package wiki.ecohub.core.extension

/**
 * The SHA-256 hashes of the modules built together with this eco jar.
 *
 * The build writes them into the jar, so they can be trusted as much as eco itself. This lets a
 * local or dev build use its own modules without their hashes being on EcoHub.
 */
internal object BuiltModules {
    /**
     * The name of the file in eco's jar holding the hashes, one per line.
     */
    const val FILE_NAME = "built-modules.txt"

    /**
     * Read the hashes from eco's jar.
     *
     * @return The hashes, as lowercase hex, or an empty set if the jar has none.
     */
    fun read(): Set<String> {
        val hashes = BuiltModules::class.java.getResourceAsStream("/$FILE_NAME") ?: return emptySet()
        return hashes.bufferedReader().useLines { lines -> lines.filter(String::isNotBlank).toSet() }
    }
}
