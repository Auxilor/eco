package wiki.ecohub.data.storage

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.migration.DataYml
import java.util.UUID
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Reads profile data out of data.yml.
 *
 * yaml is no longer a data handler; this exists only as a migration source, so writing through it
 * throws rather than storing values in a file nothing reads back.
 */
class YamlPersistentDataHandler(
    private val dataYml: Config
) : PersistentDataHandler("yaml") {
    private val logger = Logger.getLogger("eco")

    init {
        registerReadOnlySerializers("The yaml handler is a migration source and cannot be written to") { uuid, key ->
            dataYml to "player.$uuid.${key.key}"
        }
    }

    /**
     * Implementation notes:
     * - `return section.getKeys(false).mapNotNullTo(mutableSetOf()) { key ->`: A hand-edited data.yml can carry a key that is not a uuid, and this is the first call
     *   every migration makes -- so one bad key must not fail the sweep with the server locked.
     */
    override fun getSavedUUIDs(): Set<UUID> {
        val section = dataYml.getSubsectionOrNull("player") ?: return emptySet()

        return section.getKeys(false).mapNotNullTo(mutableSetOf()) { key ->
            try {
                UUID.fromString(key)
            } catch (_: IllegalArgumentException) {
                logger.log(Level.WARNING, "Skipping unparseable profile key in data.yml: $key")
                null
            }
        }
    }

    /**
     * Get the names of the stored keys in [namespaces] that none of [keys] can read.
     *
     * data.yml does not say what type a value is, so these cannot be carried anywhere. A name with
     * a dot in it is stored as nested sections, and is found here by its part before the dot.
     */
    fun getUnreadableKeys(namespaces: Set<String>, keys: Set<PersistentDataKey<*>>): Set<String> {
        if (namespaces.isEmpty()) {
            return emptySet()
        }

        val readable = keys.mapTo(mutableSetOf()) { it.key.toString().substringBefore('.') }

        return getSavedUUIDs().flatMapTo(sortedSetOf()) { uuid ->
            dataYml.getSubsectionOrNull("player.$uuid")?.getKeys(false).orEmpty()
                .filter { it.substringBefore(':') in namespaces && it !in readable }
        }
    }

    // Nothing here writes, so there is nothing to flush. data.yml's own bookkeeping is saved by
    // the profile writer instead.
    override fun shouldAutosave(): Boolean = false

    /**
     * Creates a handler over the plugin's data.yml, for migration only.
     */
    object Factory : PersistentDataHandlerFactory("yaml") {
        // Deliberately not registered: a config asking for yaml is resolved to sqlite, and this
        // factory is reached only by the migration code.
        override fun create(plugin: EcoPlugin, dataYml: Lazy<DataYml>) = YamlPersistentDataHandler(dataYml.value)
    }
}
