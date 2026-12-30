package wiki.ecohub.config

/**
 * Reads numbers from a config.
 */
interface ConfigNumbers {
    /**
     * Get an integer from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or 0 if not found.
     */
    fun getInt(path: String): Int = getIntOrNull(path) ?: 0

    /**
     * Get an integer from config with a specified default (not found) value.
     *
     * @param path The key to fetch the value from.
     * @param def  The value to default to if not found.
     * @return The found value, or the default.
     */
    fun getInt(
        path: String,
        def: Int
    ): Int = getIntOrNull(path) ?: def

    /**
     * Get an integer from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getIntOrNull(path: String): Int?

    /**
     * Get a list of integers from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getInts(path: String): List<Int> = getIntsOrNull(path) ?: ArrayList()

    /**
     * Get a list of integers from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getIntsOrNull(path: String): List<Int>?

    /**
     * Get a decimal from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or 0 if not found.
     */
    fun getDouble(path: String): Double = getDoubleOrNull(path) ?: 0.0

    /**
     * Get a decimal from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getDoubleOrNull(path: String): Double?

    /**
     * Get a list of decimals from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getDoubles(path: String): List<Double> = getDoublesOrNull(path) ?: ArrayList()

    /**
     * Get a list of decimals from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getDoublesOrNull(path: String): List<Double>?
}
