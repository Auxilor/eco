@file:Suppress("UNCHECKED_CAST")

package wiki.ecohub.config

import com.moandjiezana.toml.Toml
import com.moandjiezana.toml.TomlWriter
import org.bukkit.configuration.file.YamlConstructor
import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import wiki.ecohub.config.serial.EcoGsonSerializer
import wiki.ecohub.config.serial.EcoRepresenter
import wiki.ecohub.core.stdlib.normalizeToConfig

private const val CODE_POINT_LIMIT = 256 * 1024 * 1024

/**
 * Parse a string in this config type into a map.
 *
 * @param input The string, or null for an empty map.
 * @return The parsed map.
 */
fun ConfigType.toMap(input: String?): Map<String, Any?> =
    this.handler.toMap(input)

/**
 * Serialize a map into a string of this config type.
 *
 * @param map The map.
 * @return The string.
 */
fun ConfigType.toString(map: Map<String, Any?>): String =
    this.handler.toString(map)

private val ConfigType.handler: ConfigTypeHandler
    get() = when (this) {
        ConfigType.JSON -> JSONConfigTypeHandler
        ConfigType.YAML -> YamlConfigTypeHandler
        ConfigType.TOML -> TOMLConfigTypeHandler
    }

private abstract class ConfigTypeHandler(
    val type: ConfigType
) {
    fun toMap(input: String?): Map<String, Any?> {
        if (input.isNullOrBlank()) {
            return emptyMap()
        }

        return parseToMap(input).normalizeToConfig(type)
    }

    protected abstract fun parseToMap(input: String): Map<*, *>

    abstract fun toString(map: Map<String, Any?>): String
}

private object YamlConfigTypeHandler : ConfigTypeHandler(ConfigType.YAML) {
    private fun newYaml(): Yaml {
        val yamlOptions = DumperOptions()
        val loaderOptions = LoaderOptions()
        val representer = EcoRepresenter()

        loaderOptions.maxAliasesForCollections = Int.MAX_VALUE
        loaderOptions.isAllowDuplicateKeys = false
        try {
            loaderOptions.codePointLimit = CODE_POINT_LIMIT
        } catch (_: NoSuchMethodError) {
        }

        yamlOptions.indent = 2
        yamlOptions.defaultFlowStyle = DumperOptions.FlowStyle.BLOCK

        representer.defaultFlowStyle = DumperOptions.FlowStyle.BLOCK

        return Yaml(
            @Suppress("DEPRECATION")
            YamlConstructor(),
            representer,
            yamlOptions,
            loaderOptions,
        )
    }

    override fun parseToMap(input: String): Map<*, *> = newYaml().load<Map<*, *>?>(input).orEmpty()

    override fun toString(map: Map<String, Any?>): String = newYaml().dump(map)
}

private object JSONConfigTypeHandler : ConfigTypeHandler(ConfigType.JSON) {
    override fun parseToMap(input: String): Map<*, *> = EcoGsonSerializer.gson.fromJson(input, Map::class.java)

    override fun toString(map: Map<String, Any?>): String = EcoGsonSerializer.gson.toJson(map)
}

private object TOMLConfigTypeHandler : ConfigTypeHandler(ConfigType.TOML) {
    override fun parseToMap(input: String): Map<*, *> = Toml().read(input).toMap()

    override fun toString(map: Map<String, Any?>): String {
        val writer = TomlWriter.Builder()
            .build()

        return writer.write(map)
    }
}
