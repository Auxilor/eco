package wiki.ecohub.data.storage.sql

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import wiki.ecohub.data.storage.SQLITE_PLACEHOLDER_BUDGET
import wiki.ecohub.data.storage.SingleStoredType
import wiki.ecohub.data.storage.StoredBigDecimal
import wiki.ecohub.data.storage.StoredType
import wiki.ecohub.util.attempt
import java.io.File
import java.math.BigDecimal
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.logging.Level
import java.util.logging.Logger
import javax.sql.DataSource

// S002: only identifiers are interpolated, see AbstractDBConnection.
/**
 * A connection to a SQLite database file.
 *
 * @param dataSource The pool connections are borrowed from.
 * @param prefix The table name prefix.
 */
@Suppress("S002")
class SQLiteDBConnection(dataSource: DataSource, prefix: String) : AbstractDBConnection(dataSource, prefix) {
    /**
     * Open a single-connection pool over a database file.
     *
     * @param databaseFile The database file.
     * @param prefix The table name prefix.
     */
    constructor(databaseFile: File, prefix: String = "eco_") : this(dataSourceFor(databaseFile), prefix)

    private val logger = Logger.getLogger("eco")

    /** Whether this startup left free pages behind, by dropping an index or rewriting a table. */
    private var hasFreePages = false

    override val placeholderBudget: Int = SQLITE_PLACEHOLDER_BUDGET

    /** SQLite does not enforce the length of a varchar, so a key of any length can be saved. */
    override val maxKeyLength: Int? = null

    /** Unbounded, so that a key of any length can be saved. */
    override val keyColumnType: String = "TEXT"

    /** Unlike other databases, SQLite lets a primary key column hold NULL unless told otherwise. */
    override val identifyingColumnSuffix: String = " NOT NULL"

    /**
     * SQLite has no decimal type: DECIMAL has NUMERIC affinity, which collapses to REAL, and a
     * balance stored as REAL loses its scale (100.50 reads back as 100.5). Stored as text, both
     * value and scale round trip exactly -- at the cost of the column not being sortable
     * numerically in SQL, which nothing does.
     */
    override fun valueColumnType(type: StoredType): String =
        if (type == StoredBigDecimal) textColumnType else super.valueColumnType(type)

    override fun <T : Any> bindValue(statement: PreparedStatement, index: Int, type: SingleStoredType<T>, value: T) {
        if (value is BigDecimal) {
            statement.setObject(index, value.toPlainString())
        } else {
            super.bindValue(statement, index, type, value)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> readValue(results: ResultSet, index: Int, type: SingleStoredType<T>): T =
        if (type == StoredBigDecimal) results.getString(index).toBigDecimal() as T else super.readValue(results, index, type)

    /** SQLite's INT holds 64 bits, so existing tables hold the column to 32 with a constraint. */
    override fun intColumnConstraint(table: String, columnName: String): String =
        ", CONSTRAINT chk_${table}_signed_integer_$columnName CHECK ($columnName BETWEEN -2147483648 AND 2147483647)"

    override fun upsertStatement(table: String, keyColumns: List<String>, valueColumn: String): String {
        val columns = keyColumns + valueColumn

        return "INSERT INTO $table (${columns.joinToString(", ")}) " +
                "VALUES (${columns.joinToString(", ") { "?" }}) " +
                "ON CONFLICT (${keyColumns.joinToString(", ")}) DO UPDATE SET $valueColumn=EXCLUDED.$valueColumn"
    }

    /**
     * Implementation notes:
     * - `if (hasFreePages)`: Only ever true on the first startup after an upgrade that changed the schema; from then
     *   on there is nothing left to drop or rewrite, and so nothing to reclaim.
     */
    override fun prepareProfileStorage() {
        super.prepareProfileStorage()

        if (hasFreePages) {
            vacuum()
            hasFreePages = false
        }
    }

    /**
     * Ask sqlite_master first so the connection knows whether anything was actually reclaimed --
     * DROP INDEX IF EXISTS cannot say, and a VACUUM of a large store is not worth running blind.
     */
    override fun dropIndexIfExists(table: String, indexName: String) {
        val existed = transaction { connection ->
            connection.query(
                "SELECT 1 FROM sqlite_master WHERE type = 'index' AND name = ?",
                { setObject(1, indexName) }
            ) { it.next() }
        }

        if (!existed) {
            return
        }

        super.dropIndexIfExists(table, indexName)
        hasFreePages = true
    }

    /**
     * Rebuild a table as WITHOUT ROWID, so its rows live in the primary key.
     *
     * SQLite gives every table an implicit integer rowid unless it is told not to, and nothing
     * here has ever read one: a row is identified by (profileUUID, dataKey). Paying for it means
     * the primary key has to be a second b-tree repeating every uuid and key to point back at the
     * rowid, which on a large store is most of the file.
     *
     * There is no ALTER for this, so the table is rewritten. Every step runs in one transaction
     * and SQLite's DDL is transactional, so an interrupted or failed rewrite rolls back to the
     * table as it was. The CREATE statement is taken from the database rather than rebuilt so that
     * a table carrying columns or constraints from an older version of eco comes back exactly as
     * it went in.
     *
     * Implementation notes:
     * - `connection.run("ALTER TABLE $table RENAME TO $original")`: Renaming first means the new table is created from the untouched original statement,
     *   rather than one edited to carry a temporary name.
     */
    override fun clusterOnPrimaryKey(table: String) {
        val createStatement = transaction { connection ->
            connection.query(
                "SELECT sql FROM sqlite_master WHERE type = 'table' AND name = ?",
                { setObject(1, table) }
            ) { if (it.next()) it.getString(1) else null }
        } ?: return

        if (createStatement.contains("WITHOUT ROWID", ignoreCase = true)) {
            return
        }

        val original = "${table}_with_rowid"

        transaction { connection ->
            connection.run("ALTER TABLE $table RENAME TO $original")
            connection.run("$createStatement WITHOUT ROWID")
            connection.run("INSERT INTO $table SELECT * FROM $original")
            connection.run("DROP TABLE $original")
        }

        hasFreePages = true
    }

    /**
     * Return the pages a dropped index or a rewritten table freed to the filesystem.
     *
     * Without this the store keeps its old size and merely reuses the free pages as it grows. It
     * runs outside a transaction because VACUUM cannot run inside one, and once only, on a server
     * that is still starting up.
     *
     * Implementation notes:
     * - `logger.log(Level.WARNING, "Failed to reclaim space left by a data stor...`: Purely an optimisation: the data is correct either way, so a failure here is not
     *   worth preventing the server from starting over.
     */
    private fun vacuum() {
        logger.info("Reclaiming space left by a data store upgrade, this may take a moment")

        attempt {
            dataSource.connection.use { connection ->
                val autoCommit = connection.autoCommit
                connection.autoCommit = true

                try {
                    connection.createStatement().use { it.execute("VACUUM") }
                } finally {
                    connection.autoCommit = autoCommit
                }
            }

            logger.info("Reclaimed space left by a data store upgrade")
        }.onFailure { e ->
            logger.log(Level.WARNING, "Failed to reclaim space left by a data store upgrade", e)
        }
    }
}

// Implementation notes:
// - `databaseFile.parentFile?.mkdirs()`: Hikari opens a connection during construction, which creates the file but not the directory
//   above it.
// - `jdbcUrl = "jdbc:sqlite:${databaseFile.absolutePath}?" +`: The pragmas ride on the URL rather than connectionInitSql because the driver applies them
//   per connection either way, and a multi-statement init SQL is not portable.
//
//   WAL lets readers see a consistent snapshot while a write is in flight and makes commits
//   atomic, replacing a save path that could lose the whole store on a crash. NORMAL is WAL's
//   standard pairing: durable against a process crash, with a small window against an OS
//   crash, and no fsync on a per-tick commit. busy_timeout makes the driver block rather than
//   throw while the single writer is held, which is what keeps write retries out of the
//   picture in normal operation.
// - `maximumPoolSize = 1`: SQLite permits one writer at a time; a larger pool converts waiting into SQLITE_BUSY
//   exceptions without increasing throughput.
private fun dataSourceFor(databaseFile: File): DataSource {
    databaseFile.parentFile?.mkdirs()

    return HikariDataSource(HikariConfig().apply {
        driverClassName = "org.sqlite.JDBC"

        jdbcUrl = "jdbc:sqlite:${databaseFile.absolutePath}?" +
                "journal_mode=WAL&synchronous=NORMAL&busy_timeout=5000"

        maximumPoolSize = 1
    })
}
