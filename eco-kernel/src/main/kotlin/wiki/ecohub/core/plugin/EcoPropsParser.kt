package wiki.ecohub.core.plugin

import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.nodes.MappingNode
import org.yaml.snakeyaml.nodes.Node
import org.yaml.snakeyaml.nodes.ScalarNode
import org.yaml.snakeyaml.nodes.SequenceNode
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.Configs
import wiki.ecohub.core.Version
import java.io.InputStream

/**
 * Parses [PluginProps] from a plugin's eco.yml.
 *
 * Reads `ecohub-id`, `bstats-id`, `proxy-package`, `color`, `eco-api-version` and `migrate-all-keys`, from `options` if present, and the `environment` list of `name` and `value`.
 */
object EcoPropsParser : PluginProps.PropsParser<Config> {
    override fun parseFrom(config: Config): PluginProps {
        val props = getBlankProps()

        if (!config.has("options")) {
            parseAndApplyOptions(props, config)
        } else {
            parseAndApplyOptions(props, config.getSubsection("options"))
        }

        return props.apply {
            for (envConfig in config.getSubsections("environment")) {
                val name = envConfig.getStringOrNull("name")
                val value = envConfig.getStringOrNull("value")

                if (name != null && value != null) {
                    this.setEnvironmentVariable(name, value)
                }
            }
        }
    }

    private fun parseAndApplyOptions(props: PluginProps, config: Config) {
        val ecoHubId = config.getStringOrNull("ecohub-id")?.takeIf { it.isNotBlank() }
        val bStatsId = config.getIntOrNull("bstats-id") ?: 0
        val proxyPackage = config.getStringOrNull("proxy-package").orEmpty()
        val color = config.getStringOrNull("color") ?: "&f"
        val ecoApiVersion = config.getStringOrNull("eco-api-version")?.let { Version(it) }

        props.apply {
            this.migratesAllKeys = config.getStringOrNull("migrate-all-keys").toBoolean()
            this.ecoHubId = ecoHubId
            this.bStatsId = bStatsId
            this.proxyPackage = proxyPackage
            this.color = color

            if (ecoApiVersion != null) {
                this.ecoApiVersion = ecoApiVersion
            }
        }
    }

    /**
     * Read the props of a plugin from the eco.yml in its jar.
     *
     * @param plugin The plugin class.
     * @return The props.
     */
    fun parseForPlugin(plugin: Class<out EcoPlugin>): PluginProps {
        if (!PluginProps.hasParserFor(Config::class.java)) {
            PluginProps.registerParser(Config::class.java, this)
        }

        return PluginProps.parse(
            readEcoConfig(plugin.getResourceAsStream("/eco.yml")),
            Config::class.java
        )
    }
}

private fun environmentEntry(node: Node): Map<String, String>? {
    val entry = node as? MappingNode ?: return null
    val name = entry.child("name").scalarOrNull() ?: return null
    val value = entry.child("value").scalarOrNull() ?: return null

    return mapOf("name" to name, "value" to value)
}

/**
 * eco.yml is read through raw YAML nodes instead of the generic config pipeline
 * (Bukkit's YamlConfiguration), so scalar values are taken as the exact literal
 * text authored, rather than being silently coerced into a lossy Double by
 * YAML's implicit float resolver (eg. "libreforge version": 2026.30 becoming
 * 2026.3, dropping the trailing zero).
 */
internal fun readEcoConfig(stream: InputStream?): Config {
    val root = stream?.run {
        bufferedReader().use { Yaml().compose(it) as? MappingNode }
    } ?: return Configs.empty(ConfigType.YAML)

    val optionsNode = root.child("options") as? MappingNode ?: root

    val options = mutableMapOf<String, Any>()
    optionsNode.child("ecohub-id").scalarOrNull()?.let { options["ecohub-id"] = it }
    optionsNode.child("bstats-id").scalarOrNull()?.toIntOrNull()?.let { options["bstats-id"] = it }
    optionsNode.child("color").scalarOrNull()?.let { options["color"] = it }
    optionsNode.child("proxy-package").scalarOrNull()?.let { options["proxy-package"] = it }
    optionsNode.child("eco-api-version").scalarOrNull()?.let { options["eco-api-version"] = it }
    optionsNode.child("migrate-all-keys").scalarOrNull()?.let { options["migrate-all-keys"] = it }

    val environment = (root.child("environment") as? SequenceNode)?.value.orEmpty().mapNotNull { environmentEntry(it) }

    return Configs.fromMap(
        mapOf(
            "options" to options,
            "environment" to environment
        ),
        ConfigType.YAML
    )
}

/** The node's text, or null when it is not a scalar. */
internal fun Node?.scalarOrNull(): String? =
    (this as? ScalarNode)?.value

/** The value under [key], or null when there is none. */
internal fun MappingNode.child(key: String): Node? =
    value.firstOrNull { (it.keyNode as? ScalarNode)?.value == key }?.valueNode
