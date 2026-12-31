package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config
import wiki.ecohub.data.storage.MYSQL_PLACEHOLDER_BUDGET
import wiki.ecohub.data.storage.StoredBigDecimal
import wiki.ecohub.data.storage.StoredBoolean
import wiki.ecohub.data.storage.StoredDocument
import wiki.ecohub.data.storage.StoredDouble
import wiki.ecohub.data.storage.StoredInt
import wiki.ecohub.data.storage.StoredString
import wiki.ecohub.data.storage.StoredStringList
import wiki.ecohub.data.storage.StoredType
import java.sql.SQLException
import java.util.UUID
import javax.sql.DataSource

// S002: only identifiers are interpolated, see AbstractDBConnection.
/**
 * A connection to a MySQL database.
 *
 * @param dataSource The pool connections are borrowed from.
 * @param prefix The table name prefix.
 */
@Suppress("S002")
open class MySQLDBConnection(dataSource: DataSource, prefix: String) : AbstractDBConnection(dataSource, prefix) {
    /**
     * Connect using the `host`, `port`, `database`, `user`, `password`, `connections` and `prefix` keys of a config section.
     *
     * @param config The config section.
     */
    constructor(config: Config) : this(
        hikariDataSource(config, driver = "com.mysql.cj.jdbc.Driver", scheme = "mysql"),
        config.getString("prefix")
    )

    override val placeholderBudget: Int = MYSQL_PLACEHOLDER_BUDGET

    // The spelling existing tables were created with.
    override val textColumnType: String = "text"

    override val longTextColumnType: String = "MEDIUMTEXT"

    /**
     * Whether an insert can name its new row, which replaced VALUES() in an update clause.
     *
     * A MySQL driver can be pointed at a MariaDB server, which has no such syntax, so the version
     * string is checked for that as well.
     */
    protected open val supportsRowAlias: Boolean by lazy {
        val version = dataSource.connection.use { it.metaData.databaseProductVersion }
        val release = Regex("""^(\d+)\.(\d+)\.(\d+)""").find(version)?.run { groupValues.drop(1).map { it.toInt() } }

        !version.contains("MariaDB", ignoreCase = true) &&
                release != null &&
                compareValuesBy(a = release, b = ROW_ALIAS_MINIMUM, { it[0] }, { it[1] }, { it[2] }) >= 0
    }

    override fun upsertStatement(table: String, keyColumns: List<String>, valueColumn: String): String {
        val columns = keyColumns + valueColumn
        val insert = "INSERT INTO $table (${columns.joinToString(", ")}) " +
                "VALUES (${columns.joinToString(", ") { "?" }})"

        return if (supportsRowAlias) {
            "$insert AS NEW ON DUPLICATE KEY UPDATE $valueColumn=NEW.$valueColumn"
        } else {
            "$insert ON DUPLICATE KEY UPDATE $valueColumn=VALUES($valueColumn)"
        }
    }

    /** Not INSERT IGNORE, which also cuts a value that is too long down to size and reports success. */
    override fun insertIfAbsentStatement(table: String, keyColumns: List<String>, valueColumn: String): String {
        val columns = keyColumns + valueColumn

        return "INSERT INTO $table (${columns.joinToString(", ")}) " +
                "VALUES (${columns.joinToString(", ") { "?" }})"
    }

    override fun isDuplicateRow(failure: SQLException): Boolean = failure.errorCode == DUPLICATE_ENTRY

    /**
     * Compared as bytes, as the default collations ignore case. Both sides are converted first, as
     * a table keeps the character set its database had, which may not be the connection's.
     */
    override fun equalsExactly(column: String): String =
        "CAST(CONVERT($column USING utf8mb4) AS BINARY) = CAST(CONVERT(? USING utf8mb4) AS BINARY)"

    /**
     * An index name is scoped to its table here, and there is no DROP INDEX IF EXISTS.
     *
     * The index is looked up rather than dropped optimistically because the absent case is the
     * common one -- a database created since these indices left the schema has never had them --
     * and a failed drop would be retried for something working exactly as intended.
     */
    override fun dropIndexIfExists(table: String, indexName: String) {
        transaction { connection ->
            val exists = connection.query(
                """
                    SELECT 1 FROM information_schema.STATISTICS
                    WHERE table_schema = DATABASE()
                      AND table_name = ?
                      AND index_name = ?
                    LIMIT 1
                """.trimIndent(),
                {
                    setObject(1, table)
                    setObject(2, indexName)
                }
            ) { it.next() }

            if (exists) {
                connection.run("ALTER TABLE $table DROP INDEX $indexName")
            }
        }
    }

    /**
     * A column that already has the type is left alone, so startup does not take a table lock or
     * need to own the table.
     *
     * Implementation notes:
     * - `StoredDocument, StoredStringList -> "MEDIUMTEXT"`: Previously, each list entry was stored as varchar(255) rather than MEDIUMTEXT
     */
    override fun widenValueColumn(table: String, type: StoredType) {
        val columnType = when (type) {
            StoredString -> "TEXT"
            StoredDocument, StoredStringList -> "MEDIUMTEXT"
            StoredBoolean, StoredInt, StoredDouble, StoredBigDecimal -> return
        }

        transaction { connection ->
            val existingType = connection.query(
                """
                    SELECT DATA_TYPE FROM information_schema.COLUMNS
                    WHERE table_schema = DATABASE()
                      AND table_name = ?
                      AND column_name = ?
                """.trimIndent(),
                {
                    setObject(1, table)
                    setObject(2, VALUE_COLUMN_NAME)
                }
            ) { if (it.next()) it.getString(1) else null }

            if (existingType != null && !existingType.equals(columnType, ignoreCase = true)) {
                connection.run("ALTER TABLE $table MODIFY COLUMN $VALUE_COLUMN_NAME $columnType")
            }
        }
    }

    override fun widenKeyColumnStatement(table: String): String =
        "ALTER TABLE $table MODIFY COLUMN $KEY_COLUMN_NAME VARCHAR($KEY_COLUMN_LENGTH)"

    /** Create the store the first versions of eco's MySQL support used, if it is missing. */
    fun prepareLegacyStorage() {
        transaction {
            it.run("CREATE TABLE IF NOT EXISTS $LEGACY_TABLE (id BINARY(16) PRIMARY KEY, json_data text NOT NULL)")
        }
    }

    /** The document that store holds for this profile, or null if there is none. */
    fun getLegacyDocument(uuid: UUID): String? = transaction { connection ->
        connection.query(
            "SELECT json_data FROM $LEGACY_TABLE WHERE id = ? LIMIT 1",
            { bindProfileId(this, 1, uuid) }
        ) { results -> if (results.next()) results.getString(1) else null }
    }

    /** Every profile that store holds a document for. */
    fun getLegacyProfileIds(): Set<UUID> = transaction { connection ->
        connection.query("SELECT id FROM $LEGACY_TABLE") { results ->
            buildSet {
                while (results.next()) {
                    add(readProfileId(results, 1))
                }
            }
        }
    }

    /**
     * Legacy table name, error codes and version thresholds.
     */
    companion object {
        private const val LEGACY_TABLE = "eco_data"
        private const val DUPLICATE_ENTRY = 1062

        // The first release accepting a row alias on an insert.
        private val ROW_ALIAS_MINIMUM = listOf(8, 0, 19)
    }

}
