package wiki.ecohub.data.storage.sql

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import wiki.ecohub.config.Config
import wiki.ecohub.data.storage.ALL_STORED_TYPES
import wiki.ecohub.data.storage.SingleStoredType
import wiki.ecohub.data.storage.StoredBigDecimal
import wiki.ecohub.data.storage.StoredBoolean
import wiki.ecohub.data.storage.StoredDocument
import wiki.ecohub.data.storage.StoredDouble
import wiki.ecohub.data.storage.StoredInt
import wiki.ecohub.data.storage.StoredString
import wiki.ecohub.data.storage.StoredStringList
import wiki.ecohub.data.storage.StoredType
import wiki.ecohub.data.storage.UUID_CHUNK_SIZE
import wiki.ecohub.data.storage.chunkSizesFor
import wiki.ecohub.data.storage.sql.AbstractDBConnection.Companion.MAX_TRANSACTION_ATTEMPTS
import wiki.ecohub.util.attempt
import java.nio.ByteBuffer
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

private const val UUID_BYTES = 16
private const val THIRD_PARAMETER = 3
private const val FOURTH_PARAMETER = 4

/** A pooled connection to a database server, from a `host`/`port`/`database` config section. */
internal fun hikariDataSource(config: Config, driver: String, scheme: String): DataSource =
    HikariDataSource(HikariConfig().apply {
        driverClassName = driver
        username = config.getString("user")
        password = config.getString("password")
        jdbcUrl = "jdbc:$scheme://" +
                "${config.getString("host")}:" +
                "${config.getString("port")}/" +
                config.getString("database")
        maximumPoolSize = config.getInt("connections")
    })

/**
 * A connection to a database holding eco's data.
 *
 * The public functions speak only in profiles, keys and values. Everything a database spells
 * differently is a protected member a subclass overrides, and every default here matches what
 * existing servers already have on disk: a changed type, name or quoting orphans their rows.
 *
 * Every public function runs in a transaction of its own, so none may call another while one is
 * open: SQLite's pool holds a single connection, and a nested call would wait on itself.
 */
// S002: SQL here only interpolates identifiers, which cannot be bound: column names, type spellings
// and table names built from the prefix validated below. Values always go through placeholders.
@Suppress("S002")
abstract class AbstractDBConnection(
    /** The pool connections are borrowed from. */
    protected val dataSource: DataSource,
    /** The table name prefix, which may hold only letters, digits, `_` and `$`. */
    protected val prefix: String
) {
    init {
        require(VALID_PREFIX.matches(prefix)) { "Invalid database table prefix: '$prefix'" }
    }

    /** Close the pool behind [dataSource], if it has one. */
    fun closePool() {
        (dataSource as? AutoCloseable)?.close()
    }

    /** How many placeholders one statement can carry on this database. */
    protected abstract val placeholderBudget: Int

    /** The longest key this database can store, or null if a key can be any length. */
    open val maxKeyLength: Int? = KEY_COLUMN_LENGTH

    /** The type a profile id is stored as, read by [bindProfileId] and [readProfileId]. */
    protected open val profileIdColumnType: String = "BINARY(16)"

    /** Any constraint a profile table's identifying columns declare beyond the primary key. */
    protected open val identifyingColumnSuffix: String = ""

    /**
     * The type a key is stored as.
     */
    protected open val keyColumnType: String = "VARCHAR($KEY_COLUMN_LENGTH)"

    /**
     * The type a [StoredString] is stored as.
     */
    protected open val textColumnType: String = "TEXT"

    /** The type a [StoredDocument] or list entry is stored as, which may be far larger. */
    protected open val longTextColumnType: String get() = textColumnType

    /** A column name as a statement has to spell it. */
    protected open fun column(name: String): String = name

    /** Insert a row, or update [valueColumn] of the row already holding [keyColumns]. */
    protected abstract fun upsertStatement(table: String, keyColumns: List<String>, valueColumn: String): String

    /**
     * Insert a row, or change nothing if there already is one with the same [keyColumns].
     *
     * A database that can only fail on such a row must recognise that failure in [isDuplicateRow].
     */
    protected open fun insertIfAbsentStatement(table: String, keyColumns: List<String>, valueColumn: String): String {
        val columns = keyColumns + valueColumn

        return "INSERT INTO $table (${columns.joinToString(", ")}) VALUES (${placeholders(columns.size)}) " +
                "ON CONFLICT (${keyColumns.joinToString(", ")}) DO NOTHING"
    }

    /** Whether a statement failed only because a row with the same primary key already exists. */
    protected open fun isDuplicateRow(failure: SQLException): Boolean = false

    /** A condition that a text column is exactly the bound value, including its case. */
    protected open fun equalsExactly(column: String): String = "$column = ?"

    /**
     * The type a value column is created with for a stored type.
     *
     * @param type The stored type.
     * @return The column type.
     */
    protected open fun valueColumnType(type: StoredType): String = when (type) {
        StoredString -> textColumnType
        StoredBoolean -> "BOOLEAN"
        StoredInt -> "INT"
        StoredDouble -> "DOUBLE PRECISION"
        StoredBigDecimal -> "DECIMAL(34, 4)"
        StoredDocument, StoredStringList -> longTextColumnType
    }

    /** Any constraint the database needs to hold an INT column to 32 bits, with a leading comma. */
    protected open fun intColumnConstraint(table: String, columnName: String): String = ""

    /** Store a profile id, as read back by [readProfileId]. */
    protected open fun bindProfileId(statement: PreparedStatement, index: Int, uuid: UUID) {
        statement.setObject(
            index,
            ByteBuffer.allocate(UUID_BYTES)
                .putLong(uuid.mostSignificantBits)
                .putLong(uuid.leastSignificantBits)
                .array()
        )
    }

    /**
     * Read a profile id, as stored by [bindProfileId].
     *
     * @param results The results.
     * @param index The column index.
     * @return The profile id.
     */
    protected open fun readProfileId(results: ResultSet, index: Int): UUID {
        val bytes = ByteBuffer.wrap(results.getBytes(index))
        return UUID(bytes.getLong(), bytes.getLong())
    }

    /** Store a value, as read back by [readValue]. */
    protected open fun <T : Any> bindValue(statement: PreparedStatement, index: Int, type: SingleStoredType<T>, value: T) {
        statement.setObject(index, value)
    }

    /**
     * Read a value, as stored by [bindValue].
     *
     * @param T The type of the value.
     * @param results The results.
     * @param index The column index.
     * @param type The stored type.
     * @return The value.
     */
    @Suppress("UNCHECKED_CAST")
    protected open fun <T : Any> readValue(results: ResultSet, index: Int, type: SingleStoredType<T>): T {
        val value: Any? = when (type) {
            StoredString, StoredDocument -> results.getString(index)
            StoredBoolean -> results.getBoolean(index)
            StoredInt -> results.getInt(index)
            StoredDouble -> results.getDouble(index)
            StoredBigDecimal -> results.getBigDecimal(index)
        }

        return checkNotNull(value) as T
    }

    /**
     * Drop an index left behind by an older version of eco, if this database still has it.
     *
     * Dropping one is safe by construction: every one dropped here duplicates its table's primary
     * key, which has been part of these tables since they were introduced, so the uniqueness it
     * enforced outlives it.
     *
     * There is no portable spelling. SQLite and PostgreSQL take DROP INDEX IF EXISTS against a bare
     * index name, while MySQL and MariaDB scope index names to their table and override this.
     */
    protected open fun dropIndexIfExists(table: String, indexName: String) {
        transaction { it.run("DROP INDEX IF EXISTS $indexName") }
    }

    /** Widen an existing value column, for a table created by an older version of eco. */
    protected open fun widenValueColumn(table: String, type: StoredType) {
    }

    /**
     * The statement widening an existing key column to [KEY_COLUMN_LENGTH], or null if this
     * database does not enforce the length of a key.
     */
    protected open fun widenKeyColumnStatement(table: String): String? = null

    /**
     * Store this table's rows in its primary key rather than beside it, if the database can.
     *
     * InnoDB already stores rows in the primary key, and PostgreSQL stores rows in a heap
     * regardless, so only SQLite overrides this.
     */
    protected open fun clusterOnPrimaryKey(table: String) {
    }

    /**
     * Run [action] in a transaction, retrying it up to [MAX_TRANSACTION_ATTEMPTS] times.
     *
     * Any database failure is retried, because a read has no retry of its own above this, and one
     * that fails reports the profile's data as absent. A failure that cannot pass costs only the
     * attempts, and still reaches the caller.
     */
    protected fun <R> transaction(action: (Connection) -> R): R {
        var attempt = 1

        while (true) {
            try {
                return dataSource.connection.use { connection ->
                    val autoCommit = connection.autoCommit
                    connection.autoCommit = false

                    try {
                        attempt { action(connection).also { connection.commit() } }
                            .onFailure { runCatching { connection.rollback() } }
                            .getOrThrow()
                    } finally {
                        connection.autoCommit = autoCommit
                    }
                }
            } catch (e: SQLException) {
                if (attempt >= MAX_TRANSACTION_ATTEMPTS) {
                    throw e
                }

                attempt++
            }
        }
    }

    /**
     * Prepare and execute a statement that returns no results.
     *
     * @param statement The SQL.
     * @param bind Binds the statement's placeholders.
     */
    protected fun Connection.run(statement: String, bind: PreparedStatement.() -> Unit = {}) {
        prepareStatement(statement).use { query ->
            query.bind()
            query.execute()
        }
    }

    /**
     * Prepare and execute a query, reading its results.
     *
     * @param R The type of the result.
     * @param statement The SQL.
     * @param bind Binds the statement's placeholders.
     * @param read Reads the results.
     * @return What [read] returns.
     */
    protected fun <R> Connection.query(
        statement: String,
        bind: PreparedStatement.() -> Unit = {},
        read: (ResultSet) -> R
    ): R = prepareStatement(statement).use { entry ->
        entry.bind()
        entry.executeQuery().use(read)
    }

    private fun tableFor(type: StoredType): String = prefix + type.id

    private val bookkeepingTable: String get() = "${prefix}bookkeeping"

    private fun placeholders(count: Int): String = List(count) { "?" }.joinToString(", ")

    /**
     * Create whatever profile storage is missing, and bring what exists up to date.
     *
     * Implementation notes:
     * - `widenValueColumn(table, type)`: Before clustering, so that a database which rewrites the table to cluster it picks
     *   up whatever column types this widened it to.
     */
    open fun prepareProfileStorage() {
        for (type in ALL_STORED_TYPES) {
            val table = tableFor(type)

            transaction { it.run(createProfileTableStatement(type)) }
            dropIndexIfExists(table, supersededIndexName(type))

            widenValueColumn(table, type)
            widenKeyColumn(table)

            clusterOnPrimaryKey(table)
        }
    }

    private fun createProfileTableStatement(type: StoredType): String {
        val table = tableFor(type)
        val uuid = column(UUID_COLUMN_NAME)
        val key = column(KEY_COLUMN_NAME)
        val index = column(INDEX_COLUMN_NAME)
        val value = column(VALUE_COLUMN_NAME)

        val isList = type == StoredStringList
        val primaryKey = if (isList) "$uuid, $key, $index" else "$uuid, $key"

        return buildString {
            append("CREATE TABLE IF NOT EXISTS $table (")
            append("$uuid $profileIdColumnType$identifyingColumnSuffix, ")
            append("$key $keyColumnType$identifyingColumnSuffix, ")
            if (isList) {
                append("$index INT$identifyingColumnSuffix, ")
            }
            append("$value ${valueColumnType(type)} NOT NULL, ")
            append("CONSTRAINT pk_$table PRIMARY KEY ($primaryKey)")
            if (isList) {
                append(intColumnConstraint(table, INDEX_COLUMN_NAME))
            }
            if (type == StoredInt) {
                append(intColumnConstraint(table, VALUE_COLUMN_NAME))
            }
            append(")")
        }
    }

    // The unique index older versions created over exactly the primary key's columns.
    private fun supersededIndexName(type: StoredType): String {
        val index = if (type == StoredStringList) "_$INDEX_COLUMN_NAME" else ""
        return "${tableFor(type)}_${UUID_COLUMN_NAME}_$KEY_COLUMN_NAME$index"
    }

    /**
     * Widen a key column left shorter by an older version of eco. A column that is already wide
     * enough is left alone, so startup does not take a table lock or need to own the table.
     */
    private fun widenKeyColumn(table: String) {
        val statement = widenKeyColumnStatement(table) ?: return

        transaction { connection ->
            val existingLength = connection.keyColumnLength(table)

            if (existingLength != null && existingLength < KEY_COLUMN_LENGTH) {
                connection.run(statement)
            }
        }
    }

    private fun Connection.keyColumnLength(table: String): Int? {
        val name = if (metaData.storesLowerCaseIdentifiers()) table.lowercase() else table

        return metaData.getColumns(catalog, schema, name, null).use { columns ->
            var length: Int? = null

            while (length == null && columns.next()) {
                if (columns.getString("TABLE_NAME").equals(name, ignoreCase = true) &&
                    columns.getString("COLUMN_NAME").equals(KEY_COLUMN_NAME, ignoreCase = true)
                ) {
                    length = columns.getInt("COLUMN_SIZE")
                }
            }

            length
        }
    }

    /** Every profile holding data of [type], without reading any of the values. */
    fun getProfileIds(type: StoredType): Set<UUID> = transaction { connection ->
        connection.query("SELECT ${column(UUID_COLUMN_NAME)} FROM ${tableFor(type)}") { results ->
            buildSet {
                while (results.next()) {
                    add(readProfileId(results, 1))
                }
            }
        }
    }

    /** Whether this profile holds any data of [type]. */
    fun hasProfile(type: StoredType, uuid: UUID): Boolean = transaction { connection ->
        val id = column(UUID_COLUMN_NAME)

        connection.query(
            "SELECT $id FROM ${tableFor(type)} WHERE $id = ? LIMIT 1",
            { bindProfileId(this, 1, uuid) }
        ) { it.next() }
    }

    /** The keys this profile holds data of [type] under. */
    fun getKeys(type: StoredType, uuid: UUID): Set<String> = transaction { connection ->
        connection.query(
            "SELECT DISTINCT ${column(KEY_COLUMN_NAME)} FROM ${tableFor(type)} WHERE ${column(UUID_COLUMN_NAME)} = ?",
            { bindProfileId(this, 1, uuid) }
        ) { results ->
            buildSet {
                while (results.next()) {
                    add(results.getString(1))
                }
            }
        }
    }

    /** The value this profile holds under [key], or null if there is none. */
    fun <T : Any> getValue(type: SingleStoredType<T>, uuid: UUID, key: String): T? = transaction { connection ->
        connection.query(
            "SELECT ${column(VALUE_COLUMN_NAME)} FROM ${tableFor(type)} " +
                    "WHERE ${column(UUID_COLUMN_NAME)} = ? AND ${column(KEY_COLUMN_NAME)} = ? LIMIT 1",
            {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
            }
        ) { results -> if (results.next()) readValue(results, 1, type) else null }
    }

    /**
     * The values these profiles hold under these keys, by key and then by profile.
     *
     * Every requested key is present, so a key nobody has stored a value for reports an empty map,
     * and a row carrying an unexpected key is dropped rather than inventing one.
     */
    fun <T : Any> getValues(
        type: SingleStoredType<T>,
        uuids: Set<UUID>,
        keys: List<String>
    ): Map<String, Map<UUID, T>> {
        if (uuids.isEmpty() || keys.isEmpty()) {
            return emptyMap()
        }

        val (uuidChunk, keyChunk) = chunkSizesFor(keyCount = keys.size, budget = placeholderBudget)
        val values = HashMap<String, MutableMap<UUID, T>>(keys.size)

        for (key in keys) {
            values[key] = HashMap()
        }

        val uuidColumn = column(UUID_COLUMN_NAME)
        val keyColumn = column(KEY_COLUMN_NAME)
        val select = "SELECT $uuidColumn, $keyColumn, ${column(VALUE_COLUMN_NAME)} FROM ${tableFor(type)} WHERE "

        transaction { connection ->
            for (uuidsInChunk in uuids.chunked(uuidChunk)) {
                for (keysInChunk in keys.chunked(keyChunk)) {
                    connection.query(
                        select + "$uuidColumn IN (${placeholders(uuidsInChunk.size)}) " +
                                "AND $keyColumn IN (${placeholders(keysInChunk.size)})",
                        {
                            uuidsInChunk.forEachIndexed { index, uuid -> bindProfileId(this, index + 1, uuid) }
                            keysInChunk.forEachIndexed { index, key -> setObject(uuidsInChunk.size + index + 1, key) }
                        }
                    ) { results ->
                        while (results.next()) {
                            values[results.getString(2)]?.put(readProfileId(results, 1), readValue(results, THIRD_PARAMETER, type))
                        }
                    }
                }
            }
        }

        return values
    }

    /** Save a value for this profile under [key], replacing whatever it held. */
    fun <T : Any> setValue(type: SingleStoredType<T>, uuid: UUID, key: String, value: T) {
        val statement = upsertStatement(
            tableFor(type),
            listOf(column(UUID_COLUMN_NAME), column(KEY_COLUMN_NAME)),
            column(VALUE_COLUMN_NAME)
        )

        transaction { connection ->
            connection.run(statement) {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
                bindValue(this, THIRD_PARAMETER, type, value)
            }
        }
    }

    /**
     * Replace the string this profile holds under [key], if it is [expected], in a single statement.
     *
     * @param uuid The profile.
     * @param key The key.
     * @param expected The string to replace, or null if there must be none.
     * @param value The new string, or null to remove it.
     * @return Whether it was replaced.
     */
    fun replaceString(uuid: UUID, key: String, expected: String?, value: String?): Boolean {
        val table = tableFor(StoredString)
        val keyColumns = listOf(column(UUID_COLUMN_NAME), column(KEY_COLUMN_NAME))
        val valueColumn = column(VALUE_COLUMN_NAME)
        val matchesExpected = "WHERE ${keyColumns.joinToString(" AND ") { "$it = ?" }} AND ${equalsExactly(valueColumn)}"

        if (expected == null) {
            value ?: return getValue(StoredString, uuid, key) == null

            return changesRow(insertIfAbsentStatement(table, keyColumns, valueColumn)) {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
                setObject(THIRD_PARAMETER, value)
            }
        }

        if (value == null) {
            return changesRow("DELETE FROM $table $matchesExpected") {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
                setObject(THIRD_PARAMETER, expected)
            }
        }

        return changesRow("UPDATE $table SET $valueColumn = ? $matchesExpected") {
            setObject(1, value)
            bindProfileId(this, 2, uuid)
            setObject(THIRD_PARAMETER, key)
            setObject(FOURTH_PARAMETER, expected)
        }
    }

    // A duplicate row is caught inside the transaction, which would otherwise retry it.
    private fun changesRow(statement: String, bind: PreparedStatement.() -> Unit): Boolean = transaction { connection ->
        connection.prepareStatement(statement).use { query ->
            query.bind()

            try {
                query.executeUpdate() > 0
            } catch (e: SQLException) {
                if (!isDuplicateRow(e)) {
                    throw e
                }

                false
            }
        }
    }

    /** The list this profile holds under [key], in order, which is empty if there is none. */
    fun getList(uuid: UUID, key: String): List<String> = transaction { connection ->
        connection.query(
            "SELECT ${column(VALUE_COLUMN_NAME)} FROM ${tableFor(StoredStringList)} " +
                    "WHERE ${column(UUID_COLUMN_NAME)} = ? AND ${column(KEY_COLUMN_NAME)} = ? " +
                    "ORDER BY ${column(INDEX_COLUMN_NAME)} ASC",
            {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
            }
        ) { results ->
            buildList {
                while (results.next()) {
                    add(results.getString(1))
                }
            }
        }
    }

    /**
     * The lists these profiles hold under [key], in order, omitting profiles with no entries.
     *
     * Implementation notes:
     * - `transaction { connection ->`: Every row for a given uuid lands in exactly one chunk, and each chunk is ordered by
     *   index, so grouping the concatenated rows still yields each player's list in index order.
     */
    fun getLists(uuids: Set<UUID>, key: String): Map<UUID, List<String>> {
        if (uuids.isEmpty()) {
            return emptyMap()
        }

        val rows = ArrayList<Pair<UUID, String>>()
        val uuidColumn = column(UUID_COLUMN_NAME)

        transaction { connection ->
            rows.clear()

            for (chunk in uuids.chunked(UUID_CHUNK_SIZE)) {
                connection.query(
                    "SELECT $uuidColumn, ${column(VALUE_COLUMN_NAME)} FROM ${tableFor(StoredStringList)} " +
                            "WHERE $uuidColumn IN (${placeholders(chunk.size)}) AND ${column(KEY_COLUMN_NAME)} = ? " +
                            "ORDER BY ${column(INDEX_COLUMN_NAME)} ASC",
                    {
                        chunk.forEachIndexed { index, uuid -> bindProfileId(this, index + 1, uuid) }
                        setObject(chunk.size + 1, key)
                    }
                ) { results ->
                    while (results.next()) {
                        rows += readProfileId(results, 1) to results.getString(2)
                    }
                }
            }
        }

        return rows.groupBy({ it.first }, { it.second })
    }

    /**
     * Save a list for this profile under [key], replacing whatever it held.
     *
     * Implementation notes:
     * - `connection.run("DELETE FROM $table WHERE $uuidColumn = ? AND $keyColum...`: Remove existing values beyond the end of the new list
     */
    fun setList(uuid: UUID, key: String, values: List<String>) {
        val table = tableFor(StoredStringList)
        val uuidColumn = column(UUID_COLUMN_NAME)
        val keyColumn = column(KEY_COLUMN_NAME)
        val indexColumn = column(INDEX_COLUMN_NAME)
        val upsert = upsertStatement(table, listOf(uuidColumn, keyColumn, indexColumn), column(VALUE_COLUMN_NAME))

        transaction { connection ->
            connection.run("DELETE FROM $table WHERE $uuidColumn = ? AND $keyColumn = ? AND $indexColumn >= ?") {
                bindProfileId(this, 1, uuid)
                setObject(2, key)
                setObject(THIRD_PARAMETER, values.size)
            }

            values.forEachIndexed { index, value ->
                connection.run(upsert) {
                    bindProfileId(this, 1, uuid)
                    setObject(2, key)
                    setObject(THIRD_PARAMETER, index)
                    setObject(FOURTH_PARAMETER, value)
                }
            }
        }
    }

    /**
     * Create the store for eco's own bookkeeping, if it is missing.
     *
     * Separate from [prepareProfileStorage] because only the local database is ever asked for it.
     */
    fun prepareBookkeeping() {
        val key = column(KEY_COLUMN_NAME)
        val index = column(INDEX_COLUMN_NAME)

        transaction { element ->
            element.run(
                "CREATE TABLE IF NOT EXISTS $bookkeepingTable (" +
                        "$key VARCHAR($KEY_COLUMN_LENGTH)$identifyingColumnSuffix, " +
                        "$index INT$identifyingColumnSuffix, " +
                        "${column(VALUE_COLUMN_NAME)} $textColumnType NOT NULL, " +
                        "CONSTRAINT pk_$bookkeepingTable PRIMARY KEY ($key, $index)" +
                        intColumnConstraint(table = bookkeepingTable, columnName = INDEX_COLUMN_NAME) +
                        ")"
            )
        }
    }

    /** The values kept under a bookkeeping key, in order. */
    fun getBookkeepingValues(key: String): List<String> = transaction { connection ->
        connection.query(
            "SELECT ${column(VALUE_COLUMN_NAME)} FROM $bookkeepingTable WHERE ${column(KEY_COLUMN_NAME)} = ? " +
                    "ORDER BY ${column(INDEX_COLUMN_NAME)} ASC",
            { setObject(1, key) }
        ) { results ->
            buildList {
                while (results.next()) {
                    add(results.getString(1))
                }
            }
        }
    }

    /** Replace the values kept under a bookkeeping key; an empty list removes the key. */
    fun setBookkeepingValues(key: String, values: List<String>) {
        val keyColumn = column(KEY_COLUMN_NAME)

        transaction { connection ->
            connection.run("DELETE FROM $bookkeepingTable WHERE $keyColumn = ?") { setObject(1, key) }

            if (values.isNotEmpty()) {
                connection.prepareStatement(
                    "INSERT INTO $bookkeepingTable " +
                            "($keyColumn, ${column(INDEX_COLUMN_NAME)}, ${column(VALUE_COLUMN_NAME)}) VALUES (?, ?, ?)"
                ).use { statement ->
                    values.forEachIndexed { index, value ->
                        statement.setObject(1, key)
                        statement.setObject(2, index)
                        statement.setObject(THIRD_PARAMETER, value)
                        statement.addBatch()
                    }

                    statement.executeBatch()
                }
            }
        }
    }

    /** Every key with bookkeeping values. */
    fun getBookkeepingKeys(): Set<String> = transaction { connection ->
        connection.query("SELECT DISTINCT ${column(KEY_COLUMN_NAME)} FROM $bookkeepingTable") { results ->
            buildSet {
                while (results.next()) {
                    add(results.getString(1))
                }
            }
        }
    }

    private companion object {
        const val MAX_TRANSACTION_ATTEMPTS = 3

        // The prefix comes from config and is spliced into every table name, so it is the one
        // interpolated identifier that is not a constant.
        val VALID_PREFIX = Regex("""[\p{L}\p{N}_$]*""")
    }
}
