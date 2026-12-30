package wiki.ecohub.config

/**
 * Reads booleans from a config.
 */
interface ConfigSwitches {
    /**
     * Get a boolean from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or false if not found.
     */
    fun getBool(path: String): Boolean = getBoolOrNull(path) == true

    /**
     * Get a boolean from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getBoolOrNull(path: String): Boolean?

    /**
     * Get a list of booleans from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getBools(path: String): List<Boolean> = getBoolsOrNull(path) ?: ArrayList()

    /**
     * Get a list of booleans from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getBoolsOrNull(path: String): List<Boolean>?
}
