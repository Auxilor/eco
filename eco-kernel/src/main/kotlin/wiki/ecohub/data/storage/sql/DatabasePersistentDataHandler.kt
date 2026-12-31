package wiki.ecohub.data.storage.sql

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.readConfig
import wiki.ecohub.core.stdlib.isTransient
import wiki.ecohub.data.Bookkeeping
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.profile.ProfileExistenceCheck
import wiki.ecohub.data.storage.DataTypeSerializer
import wiki.ecohub.data.storage.MAX_WRITE_RETRIES
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.SingleStoredType
import wiki.ecohub.data.storage.StoredBigDecimal
import wiki.ecohub.data.storage.StoredBoolean
import wiki.ecohub.data.storage.StoredDocument
import wiki.ecohub.data.storage.StoredDouble
import wiki.ecohub.data.storage.StoredInt
import wiki.ecohub.data.storage.StoredString
import wiki.ecohub.data.storage.StoredStringList
import wiki.ecohub.data.storage.StoredType
import wiki.ecohub.data.storage.retryBackoffMillis
import wiki.ecohub.data.storage.storedKey
import wiki.ecohub.data.storage.toJsonPlaintext
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level
import java.util.logging.Logger

private val tooLongKeys = ConcurrentHashMap.newKeySet<String>()

/**
 * Whether [dataKey] is too long for the key column, logging it the first time it is seen.
 */
private fun isTooLongToSave(dataKey: PersistentDataKey<*>, logger: Logger): Boolean {
    val name = dataKey.key.toString()

    if (name.length <= KEY_COLUMN_LENGTH) {
        return false
    }

    if (tooLongKeys.add(name)) {
        logger.severe("Data key $name is longer than $KEY_COLUMN_LENGTH characters, so it cannot be saved.")
    }

    return true
}

/**
 * A persistent data handler backed by a database.
 *
 * Maps eco's keys and types onto a [connection], which owns everything the database spells
 * differently; a subclass supplies only the connection.
 */
open class DatabasePersistentDataHandler protected constructor(
    id: String,
    private val connection: AbstractDBConnection,
    threads: Int = PersistentDataHandler.DEFAULT_THREADS
) : PersistentDataHandler(id, threads), ProfileExistenceCheck {
    /**
     * The logger warnings are written to.
     */
    protected val logger: Logger = Logger.getLogger("eco")

    /**
     * eco's own bookkeeping, kept alongside the profiles rather than in a config file.
     *
     * Created on first use: only the local handler is ever asked for it, and on a server whose
     * configured handler is a remote database there is no reason to create the table there too.
     */
    val bookkeeping: Bookkeeping by lazy { DatabaseBookkeeping(connection) }

    /** Not part of [shutdown]: a migration still writes bookkeeping through a drained handler. */
    fun closePool() {
        connection.closePool()
    }

    init {
        connection.prepareProfileStorage()

        PersistentDataKeyType.STRING.registerSerializer(this, directSerializer(StoredString))
        PersistentDataKeyType.BOOLEAN.registerSerializer(this, directSerializer(StoredBoolean))
        PersistentDataKeyType.INT.registerSerializer(this, directSerializer(StoredInt))
        PersistentDataKeyType.DOUBLE.registerSerializer(this, directSerializer(StoredDouble))
        PersistentDataKeyType.BIG_DECIMAL.registerSerializer(this, directSerializer(StoredBigDecimal))

        PersistentDataKeyType.CONFIG.registerSerializer(this, object : ValueSerializer<Config, String>(StoredDocument) {
            override fun convertFromStored(value: String): Config = readConfig(value, ConfigType.JSON)

            override fun convertToStored(value: Config): String = value.toJsonPlaintext()
        })

        PersistentDataKeyType.STRING_LIST.registerSerializer(this, ListSerializer())
    }

    /** Whether a value under this key can be written, logging the key once if it cannot. */
    private fun canSave(key: PersistentDataKey<*>): Boolean =
        connection.maxKeyLength == null || !isTooLongToSave(key, logger)

    override fun getSavedUUIDs(): Set<UUID> =
        // Only the types something has actually registered a key for. Every type has its own
        // table, so looping all of them scans tables that are guaranteed to be empty -- on a
        // server using only INT and DOUBLE keys that was four wasted full scans per sweep.
        KeyRegistry.getRegisteredKeys()
            .mapTo(mutableSetOf()) { it.type }
            .flatMapTo(mutableSetOf()) { connection.getProfileIds((it.getSerializer(this) as DatabaseSerializer<*>).type) }

    override fun getAllSavedUUIDs(): Set<UUID> =
        PersistentDataKeyType.values().flatMapTo(mutableSetOf()) { connection.getProfileIds(storedTypeOf(it)) }

    /**
     * Each type has its own table, so a key whose type was changed can have a value in two of them.
     * Nothing says which is current, and a key can only be one of them, so the clash is logged.
     * A registered key is not, as the migration reads it by its own type instead.
     */
    override fun getStoredKeys(uuid: UUID, namespaces: Set<String>): Set<PersistentDataKey<*>> {
        val types = LinkedHashMap<String, PersistentDataKeyType<*>>()
        val allTypes = PersistentDataKeyType.values()

        for (type in allTypes) {
            for (name in connection.getKeys(storedTypeOf(type), uuid).filter { it.substringBefore(':') in namespaces }) {
                val existing = types.putIfAbsent(name, type) ?: continue

                if (NamespacedKey.fromString(name)?.let { KeyRegistry.getKey(it) } == null) {
                    logger.warning(
                        "$name of $uuid is stored as both ${existing.name()} and ${type.name()}. " +
                                "Only the ${existing.name()} value will be migrated."
                    )
                }
            }
        }

        return types.entries.mapNotNullTo(mutableSetOf()) { (name, type) -> storedKey(name, type) }
    }

    override fun replace(uuid: UUID, key: PersistentDataKey<String>, expected: String?, value: String?): Boolean =
        connection.replaceString(uuid, key.key.toString(), expected, value)

    private fun storedTypeOf(type: PersistentDataKeyType<*>): StoredType =
        (type.getSerializer(this) as DatabaseSerializer<*>).type

    /**
     * Implementation notes:
     * - `return PersistentDataKeyType.values().any`: Every type, not just the registered ones: this answers "has this profile been migrated",
     *   and a profile whose only rows belong to a plugin that is currently uninstalled has been.
     *   Reading it back is a different question, and one the key registry is right to answer.
     */
    override fun hasStoredProfile(uuid: UUID): Boolean {
        return PersistentDataKeyType.values().any {
            connection.hasProfile((it.getSerializer(this) as DatabaseSerializer<*>).type, uuid)
        }
    }

    override fun <T> readAll(uuids: Set<UUID>, key: PersistentDataKey<T>): Map<UUID, T> {
        @Suppress("UNCHECKED_CAST")
        val serializer = key.type.getSerializer(this) as DatabaseSerializer<Any>

        @Suppress("UNCHECKED_CAST")
        return serializer.readAll(uuids, key as PersistentDataKey<Any>) as Map<UUID, T>
    }

    /**
     * Implementation notes:
     * - `for ((type, ofType) in keys.groupBy { it.type })`: Grouped by type because each type has its own table; one batched read per table rather
     *   than one per key, which is the whole point of reading this way.
     */
    @Suppress("UNCHECKED_CAST")
    override fun readAllKeys(
        uuids: Set<UUID>,
        keys: Collection<PersistentDataKey<*>>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>> {
        val values = HashMap<PersistentDataKey<*>, Map<UUID, Any>>(keys.size)

        for ((type, ofType) in keys.groupBy { it.type }) {
            val serializer = type.getSerializer(this) as DatabaseSerializer<Any>
            val byName = serializer.readAllKeys(uuids, ofType as List<PersistentDataKey<Any>>)

            for (key in ofType) {
                values[key] = byName[key.key.toString()].orEmpty()
            }
        }

        return values
    }

    private abstract class DatabaseSerializer<T : Any> : DataTypeSerializer<T> {
        abstract val type: StoredType

        abstract fun readAll(uuids: Set<UUID>, key: PersistentDataKey<T>): Map<UUID, T>

        /**
         * Read several keys of this serializer's type in one pass over the table.
         *
         * Keyed by the key's string form, so the caller can map rows back to the
         * [PersistentDataKey] that asked for them.
         */
        abstract fun readAllKeys(uuids: Set<UUID>, keys: List<PersistentDataKey<T>>): Map<String, Map<UUID, T>>
    }

    // T is the key type
    // S is the stored value type
    private abstract inner class ValueSerializer<T : Any, S : Any>(
        override val type: SingleStoredType<S>
    ) : DatabaseSerializer<T>() {
        abstract fun convertToStored(value: T): S
        abstract fun convertFromStored(value: S): T

        // A single key is the batched read of one key.
        override fun readAll(uuids: Set<UUID>, key: PersistentDataKey<T>): Map<UUID, T> =
            readAllKeys(uuids, listOf(key))[key.key.toString()].orEmpty()

        override fun readAllKeys(uuids: Set<UUID>, keys: List<PersistentDataKey<T>>): Map<String, Map<UUID, T>> =
            connection.getValues(type, uuids, keys.map { it.key.toString() })
                .mapValues { (_, values) -> values.mapValues { convertFromStored(it.value) } }

        override fun readAsync(uuid: UUID, key: PersistentDataKey<T>): T? =
            connection.getValue(type, uuid, key.key.toString())?.let { convertFromStored(it) }

        override fun writeAsync(uuid: UUID, key: PersistentDataKey<T>, value: T) {
            withRetries(uuid, key) {
                connection.setValue(type, uuid, key.key.toString(), convertToStored(value))
            }
        }
    }

    private fun <T : Any> directSerializer(type: SingleStoredType<T>) = object : ValueSerializer<T, T>(type) {
        override fun convertToStored(value: T): T = value

        override fun convertFromStored(value: T): T = value
    }

    private inner class ListSerializer : DatabaseSerializer<List<String>>() {
        override val type: StoredType = StoredStringList

        override fun readAll(uuids: Set<UUID>, key: PersistentDataKey<List<String>>): Map<UUID, List<String>> =
            connection.getLists(uuids, key.key.toString())

        override fun readAllKeys(
            uuids: Set<UUID>,
            keys: List<PersistentDataKey<List<String>>>
        ): Map<String, Map<UUID, List<String>>> =
            // List-typed keys are never ranked, so batching them buys nothing and would need a
            // second query shape that orders by index per key. Delegating keeps this identical to
            // readAll, which is the contract readAllKeys has to preserve anyway.
            keys.associate { it.key.toString() to readAll(uuids, it) }

        override fun readAsync(uuid: UUID, key: PersistentDataKey<List<String>>): List<String> =
            connection.getList(uuid, key.key.toString())

        override fun writeAsync(uuid: UUID, key: PersistentDataKey<List<String>>, value: List<String>) {
            withRetries(uuid, key) {
                connection.setList(uuid, key.key.toString(), value)
            }
        }
    }

    /**
     * Run a write, retrying it with a capped exponential backoff while it fails for a reason that
     * can pass, such as a dropped connection or a deadlock.
     *
     * A key the database cannot store is refused up front, with one error per key, and any other
     * failure is logged once and given up on at once, because retrying it cannot succeed.
     */
    private fun <T> withRetries(uuid: UUID, key: PersistentDataKey<*>, action: () -> T): T? {
        var retries = 1
        while (canSave(key)) {
            attempt {
                return action()
            }.onFailure { e ->
                if (!e.isTransient || retries > MAX_WRITE_RETRIES) {
                    logger.log(
                        Level.SEVERE,
                        "Gave up writing ${key.key} for $uuid after $retries attempts. This value has been lost.",
                        e
                    )
                    break
                }

                if (retries == 1) {
                    logger.log(Level.WARNING, "Failed to write ${key.key} for $uuid, retrying", e)
                }

                retries++
                Thread.sleep(retryBackoffMillis(retries))
            }
        }

        return null
    }
}
