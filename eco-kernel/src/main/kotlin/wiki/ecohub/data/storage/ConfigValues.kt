package wiki.ecohub.data.storage

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.Configs
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID

/** The key types eco ships with, which every handler registers a serializer for. */
internal val BUILT_IN_KEY_TYPES = listOf(
    PersistentDataKeyType.STRING,
    PersistentDataKeyType.BOOLEAN,
    PersistentDataKeyType.INT,
    PersistentDataKeyType.DOUBLE,
    PersistentDataKeyType.BIG_DECIMAL,
    PersistentDataKeyType.CONFIG,
    PersistentDataKeyType.STRING_LIST
)

/**
 * Read a value of [type] at [path] in [config], or null if there is none or the type is not a built-in one.
 */
private fun readTyped(config: Config, type: PersistentDataKeyType<*>, path: String): Any? = when (type) {
    PersistentDataKeyType.INT -> config.getIntOrNull(path)
    PersistentDataKeyType.DOUBLE -> config.getDoubleOrNull(path)
    PersistentDataKeyType.STRING -> config.getStringOrNull(path)
    PersistentDataKeyType.BOOLEAN -> config.getBoolOrNull(path)
    PersistentDataKeyType.STRING_LIST -> config.getStringsOrNull(path)
    PersistentDataKeyType.CONFIG -> config.getSubsectionOrNull(path)
    PersistentDataKeyType.BIG_DECIMAL -> config.getBigDecimalOrNull(path)
    else -> null
}

/**
 * A key for stored data found under [name], or null if the name is not valid.
 *
 * What the key would default to is unknown. Data handlers never read the default value, so a
 * placeholder stands in for it.
 */
internal fun storedKey(name: String, type: PersistentDataKeyType<*>): PersistentDataKey<*>? {
    @Suppress("UNCHECKED_CAST")
    return NamespacedKey.fromString(name)?.let {
        PersistentDataKey.unregistered(it, type as PersistentDataKeyType<Any>, defaultValue = "")
    }
}

/** This config as JSON, the form every handler stores a config value in. */
internal fun Config.toJsonPlaintext(): String =
    if (getType() == ConfigType.JSON) {
        toPlaintext()
    }
    else Configs.fromMap(toMap(), ConfigType.JSON).toPlaintext()

/**
 * Register one read-only serializer for every built-in type, for a handler that exists only as a
 * migration source: [read] finds the config a profile's values live in and the path within it.
 */
internal fun PersistentDataHandler.registerReadOnlySerializers(
    writeRefusal: String,
    read: (UUID, PersistentDataKey<*>) -> Pair<Config, String>?
) {
    val serializer = object : DataTypeSerializer<Any> {
        override fun readAsync(uuid: UUID, key: PersistentDataKey<Any>): Any? =
            read(uuid, key)?.let { (config, path) -> readTyped(config, key.type, path) }

        override fun writeAsync(uuid: UUID, key: PersistentDataKey<Any>, value: Any) =
            throw UnsupportedOperationException(writeRefusal)
    }

    for (type in BUILT_IN_KEY_TYPES) {
        @Suppress("UNCHECKED_CAST")
        (type as PersistentDataKeyType<Any>).registerSerializer(this, serializer)
    }
}
