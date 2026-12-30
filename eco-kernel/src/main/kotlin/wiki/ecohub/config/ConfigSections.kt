package wiki.ecohub.config

/**
 * Reads the sections inside a config.
 */
interface ConfigSections {
    /**
     * Get subsection from config.
     *
     * @param path The key to check.
     * @return The subsection. Returns an empty section if not found.
     */
    fun getSubsection(path: String): Config = getSubsectionOrNull(path) ?: Configs.empty()

    /**
     * Get subsection from config.
     *
     * @param path The key to check.
     * @return The subsection, or null if not found.
     */
    fun getSubsectionOrNull(path: String): Config?

    /**
     * Get a list of subsections from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getSubsections(path: String): List<@JvmWildcard Config> = getSubsectionsOrNull(path) ?: ArrayList()

    /**
     * Get a list of subsections from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getSubsectionsOrNull(path: String): List<@JvmWildcard Config>?
}
