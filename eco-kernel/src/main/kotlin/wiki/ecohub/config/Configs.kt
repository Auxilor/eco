package wiki.ecohub.config

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.core.Eco
import java.io.File
import java.io.IOException
import java.io.InputStream

/**
 * Utilities / API methods for configs.
 */
object Configs {
    /**
     * Load a Config from a bukkit [ConfigurationSection].
     *
     * @param config The ConfigurationSection, or null.
     * @return The config, or an empty config if the section is null.
     */
    @JvmStatic
    fun fromBukkit(config: ConfigurationSection?): Config = if (config == null) empty() else Eco.get().wrapConfigurationSection(config)

    /**
     * Load a config from an [InputStream].
     *
     * Only for yaml configs.
     *
     * @param stream The InputStream, or null.
     * @return The config, or an empty config if the stream is null.
     */
    @JvmStatic
    fun fromStream(stream: InputStream?): Config {
        return if (stream != null) {
            fromBukkit(stream.reader().use { YamlConfiguration.loadConfiguration(it) })
        } else {
            empty()
        }
    }

    /**
     * Load a config from a file, inferring the [ConfigType] from the file extension.
     *
     * @param file The file, or null.
     * @return The config, or an empty config if the file is null or has an unrecognised extension.
     */
    @JvmStatic
    fun fromFile(file: File?): Config {
        if (file == null) {
            return empty()
        }

        val lastIndex = file.name.lastIndexOf(".")

        if (lastIndex < 0) {
            return empty()
        }

        for (type in ConfigType.entries) {
            if (file.name.substring(lastIndex + 1).equals(type.extension, ignoreCase = true)) {
                return fromFile(file, type)
            }
        }

        return empty()
    }

    /**
     * Load a config from a file.
     *
     * @param file The file, or null.
     * @param type The type.
     * @return The config, or an empty config if the file is null or could not be read.
     */
    @JvmStatic
    fun fromFile(
        file: File?,
        type: ConfigType
    ): Config {
        if (file == null) {
            return empty()
        }

        return try {
            Eco.get().createConfig(file.readText(), type)
        } catch (_: IOException) {
            empty()
        }
    }

    /**
     * Load config from map (uses [ConfigType.JSON]).
     *
     * @param values The values.
     * @return The config.
     */
    @JvmStatic
    fun fromMap(values: Map<String, Any?>): Config = fromMap(values, ConfigType.JSON)

    /**
     * Load config from map.
     *
     * @param values The values.
     * @param type   The type.
     * @return The config.
     */
    @JvmStatic
    fun fromMap(
        values: Map<String, Any?>,
        type: ConfigType
    ): Config = Eco.get().createConfig(values, type)

    /**
     * Create empty config (uses [ConfigType.JSON]).
     *
     * @return An empty config.
     */
    @JvmStatic
    fun empty(): Config = fromMap(HashMap(), ConfigType.JSON)

    /**
     * Create empty config.
     *
     * @param type The type.
     * @return An empty config.
     */
    @JvmStatic
    fun empty(type: ConfigType): Config = fromMap(HashMap(), type)

    /**
     * Load config from string.
     *
     * @param contents The contents of the config.
     * @param type     The config type.
     * @return The config.
     */
    @JvmStatic
    fun fromString(
        contents: String,
        type: ConfigType
    ): Config = Eco.get().createConfig(contents, type)
}
