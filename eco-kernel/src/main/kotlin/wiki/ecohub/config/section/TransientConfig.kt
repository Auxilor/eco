package wiki.ecohub.config.section

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.Eco
import java.io.File
import java.io.IOException
import java.io.InputStream

/**
 * Config that exists purely in the code, not linked to any file.
 *
 * Use for inline configs to move data around or to add subsections to other configs.
 */
@Deprecated("Poorly named class, makes the config system seem needlessly complicated. Use the factory methods in Configs instead.")
open class TransientConfig : ConfigWrapper<Config> {
    /**
     * Create new transient config from bukkit config.
     *
     * @param config The ConfigurationSection handle.
     */
    constructor(config: ConfigurationSection) : super(Eco.get().wrapConfigurationSection(config))

    /**
     * Exists for backwards compatibility, YamlConfigurations are ConfigurationSections.
     *
     * @param config The YamlConfiguration handle.
     */
    constructor(config: YamlConfiguration) : this(config as ConfigurationSection)

    /**
     * Create a transient config from an input stream.
     *
     * Only for yaml configs.
     *
     * @param stream The InputStream, or null for an empty config.
     */
    constructor(stream: InputStream?) : super(
        if (stream != null) {
            Eco.get().wrapConfigurationSection(stream.reader().use { YamlConfiguration.loadConfiguration(it) })
        } else {
            TransientConfig()
        }
    )

    /**
     * Load a file to a config.
     *
     * If the file is null or cannot be read, the config will be empty.
     *
     * @param file The file, or null for an empty config.
     * @param type The config type to try read from.
     */
    constructor(
        file: File?,
        type: ConfigType
    ) : super(
        if (file != null) {
            Eco.get().createConfig(readFile(file), type)
        } else {
            TransientConfig()
        }
    )

    /**
     * Create a new transient config from a map of values, using [ConfigType.YAML].
     *
     * @param values The values.
     */
    constructor(values: Map<String, Any?>) : super(Eco.get().createConfig(values, ConfigType.YAML))

    /**
     * Create a new transient config from a map of values.
     *
     * @param values The values.
     * @param type   The type.
     */
    constructor(
        values: Map<String, Any?>,
        type: ConfigType
    ) : super(Eco.get().createConfig(values, type))

    /**
     * Create a new empty transient config, using [ConfigType.JSON].
     */
    constructor() : this(HashMap(), ConfigType.JSON)

    /**
     * Load a config from a string.
     *
     * @param contents The contents of the config.
     * @param type     The config type.
     */
    constructor(
        contents: String,
        type: ConfigType
    ) : super(Eco.get().createConfig(contents, type))

    private companion object {
        /**
         * Read a file to a string.
         *
         * @param file The file, or null.
         * @return The contents of the file, or an empty string if the file is null or could not be read.
         */
        private fun readFile(file: File?): String {
            if (file == null) {
                return ""
            }

            return try {
                file.readText()
            } catch (_: IOException) {
                ""
            }
        }
    }
}
