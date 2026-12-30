package wiki.ecohub.gradle

/**
 * The libraries eco shades into its plugin jar, and the packages they're relocated to.
 *
 * Modules are loaded against eco's classes, so they must relocate the same way: otherwise
 * their bytecode references `kotlin.*` (and the rest) while eco only ships the relocated copies.
 */
object EcoRelocations {
    /** Shaded package to relocated package. */
    val packages: Map<String, String> = mapOf(
        "org.jetbrains.annotations" to "wiki.ecohub.libs.jetbrains.annotations",
        "dev.romainguy.kotlin.math" to "wiki.ecohub.libs.math",
        "org.bstats" to "wiki.ecohub.libs.bstats",
        "kotlin" to "wiki.ecohub.libs.kotlin"
    )

    /** Patterns to leave out of a package's relocation. */
    val excludes: Map<String, List<String>> = mapOf(
        "kotlin" to listOf("kotlin.kotlin_builtins")
    )

    /**
     * Dependencies a module must not bundle, as shadow dependency filters: the plugin jar already
     * ships them, eco loads them through plugin.yml's libraries (Caffeine), or they're
     * annotation-only and not needed at runtime (JSpecify, Error Prone).
     */
    val shipped: List<String> = listOf(
        "org.jetbrains.kotlin:.*",
        "org.jetbrains:annotations:.*",
        "com.github.ben-manes.caffeine:.*",
        "org.jspecify:.*",
        "com.google.errorprone:.*",
        "dev.romainguy:kotlin-math:.*",
        "org.bstats:.*"
    )
}
