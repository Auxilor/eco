package wiki.ecohub.data.storage.sql

import wiki.ecohub.config.Config
import wiki.ecohub.data.storage.POSTGRES_PLACEHOLDER_BUDGET
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID
import javax.sql.DataSource

/**
 * PostgreSQL has no MEDIUMTEXT: TEXT is already unbounded, so every text column is TEXT and there
 * is never a legacy table to widen. The default DROP INDEX IF EXISTS is already valid here, since
 * index names are scoped to the schema as they are in SQLite.
 *
 * Nor is there anything to cluster: PostgreSQL stores rows in a heap regardless, and CLUSTER is a
 * one-off rewrite that later writes do not maintain.
 */
// S002: only identifiers are interpolated, see AbstractDBConnection.
@Suppress("S002")
class PostgreSQLDBConnection(dataSource: DataSource, prefix: String) : AbstractDBConnection(dataSource, prefix) {
    /**
     * Connect using the `host`, `port`, `database`, `user`, `password`, `connections` and `prefix` keys of a config section.
     *
     * @param config The config section.
     */
    constructor(config: Config) : this(
        hikariDataSource(config, driver = "org.postgresql.Driver", scheme = "postgresql"),
        config.getString("prefix")
    )

    override val placeholderBudget: Int = POSTGRES_PLACEHOLDER_BUDGET

    override val profileIdColumnType: String = "uuid"

    /**
     * Quoted, because the column names are mixed case and an unquoted name folds to lower case:
     * existing tables have a column named "profileUUID", and profileuuid would not find it.
     */
    override fun column(name: String): String = "\"$name\""

    override fun upsertStatement(table: String, keyColumns: List<String>, valueColumn: String): String {
        val columns = keyColumns + valueColumn

        return "INSERT INTO $table (${columns.joinToString(", ")}) " +
                "VALUES (${columns.joinToString(", ") { "?" }}) " +
                "ON CONFLICT (${keyColumns.joinToString(", ")}) DO UPDATE SET $valueColumn=EXCLUDED.$valueColumn"
    }

    override fun bindProfileId(statement: PreparedStatement, index: Int, uuid: UUID) {
        statement.setObject(index, uuid)
    }

    override fun readProfileId(results: ResultSet, index: Int): UUID =
        results.getObject(index, UUID::class.java)

    override fun widenKeyColumnStatement(table: String): String =
        "ALTER TABLE $table ALTER COLUMN ${column(KEY_COLUMN_NAME)} TYPE VARCHAR($KEY_COLUMN_LENGTH)"
}
