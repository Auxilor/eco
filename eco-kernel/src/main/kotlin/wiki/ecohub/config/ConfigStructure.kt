package wiki.ecohub.config

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration

/**
 * Reads and writes the raw structure of a config.
 */
interface ConfigStructure {
    /**
     * Convert the config into readable text.
     *
     * @return The plaintext.
     */
    fun toPlaintext(): String

    /**
     * Get if the config contains a key.
     *
     * @param path The key to check.
     * @return If contained.
     */
    fun has(path: String): Boolean

    /**
     * Get config keys.
     *
     * @param deep If keys from subsections should be fetched too.
     * @return A list of keys.
     */
    fun getKeys(deep: Boolean): List<String>

    /**
     * Recurse config keys.
     *
     * The default implementation does nothing and returns an empty list; implementations
     * that support deep keys override this.
     *
     * @param found The keys that have already been found.
     * @param root  The path prefix to prepend to any found keys.
     * @return The keys, prefixed with the root.
     */
    fun recurseKeys(
        found: MutableSet<String>,
        root: String
    ): List<String> = ArrayList()

    /**
     * Get an object from config.
     *
     * @param path The path.
     * @return The object.
     */
    operator fun get(path: String): Any?

    /**
     * Set an object in config.
     *
     * @param path The path.
     * @param obj  The object, or null to clear the value at the path.
     */
    operator fun set(
        path: String,
        obj: Any?
    )

    /**
     * Get config type.
     *
     * @return The type.
     */
    fun getType(): ConfigType

    /**
     * Convert the config to a map of values.
     *
     * The default implementation returns an empty map.
     *
     * @return The values.
     */
    fun toMap(): Map<String, Any?> = HashMap()

    /**
     * Convert the config to a bukkit [ConfigurationSection].
     *
     * @return The section, built from [toMap].
     */
    fun toBukkit(): ConfigurationSection? {
        val empty = YamlConfiguration()
        empty.createSection("temp", this.toMap())
        return empty.getConfigurationSection("temp")
    }
}
