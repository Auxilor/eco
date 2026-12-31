// S002: fixture SQL interpolating constants the tests declare themselves.
@file:Suppress("S002")

package wiki.ecohub.data.storage

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.CleanupMode
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.data.storage.sql.AbstractDBConnection
import wiki.ecohub.data.storage.sql.MariaDBConnection
import wiki.ecohub.data.storage.sql.MySQLDBConnection
import wiki.ecohub.data.storage.sql.PostgreSQLDBConnection
import wiki.ecohub.data.storage.sql.SQLiteDBConnection
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.nio.file.Path
import java.sql.Connection
import java.sql.DatabaseMetaData
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.HexFormat
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import javax.sql.DataSource
import java.lang.Boolean as JavaBoolean
import java.lang.Long as JavaLong

private val PROFILE: UUID = UUID.fromString("01020304-0506-0708-090a-0b0c0d0e0f10")
private const val PROFILE_BYTES = "0102030405060708090a0b0c0d0e0f10"

/**
 * Servers already hold data in tables an earlier version of eco created, through a library that
 * chose the column types, the quoting and the encoding of a profile id. These were recorded from
 * that library against each database; a statement drifting from them orphans somebody's rows.
 *
 * Only SQLite can run here, so the others are pinned by recording what they would be sent.
 */
class DBConnectionCompatibilityTests {
    private class Recording(
        version: String = "",
        private val valueColumnType: String? = null,
        private val updateFailure: SQLException? = null
    ) {
        val statements = CopyOnWriteArrayList<String>()
        val bound = CopyOnWriteArrayList<Any?>()

        private val metadata: DatabaseMetaData = fake { method, _ ->
            when (method.name) {
                "getDatabaseProductVersion" -> version
                "getColumns" -> noResults()
                "storesLowerCaseIdentifiers" -> false
                else -> null
            }
        }

        private val connection: Connection = fake { method, args ->
            when (method.name) {
                "getMetaData" -> metadata
                "getAutoCommit" -> true
                "prepareStatement" -> prepare(checkNotNull(args[0]) as String)

                else -> null
            }
        }

        val dataSource: DataSource = fake { method, _ ->
            if (method.name == "getConnection") connection else null
        }

        private fun preparedStatement(sql: String): Any = fake<PreparedStatement> { method, args ->
            when (method.name) {
                "setObject" -> bind(args[1])

                "executeQuery" ->
                    if (valueColumnType != null && sql.contains("DATA_TYPE")) oneValue(valueColumnType) else noResults()

                "execute" -> false
                "executeUpdate" -> updateFailure?.let { throw it } ?: 1
                else -> null
            }
        }

        private fun prepare(sql: String): Any {
            statements += sql
            return preparedStatement(sql)
        }

        private fun bind(value: Any?): Any? {
            bound += value
            return null
        }

        private fun oneValue(value: String): Any {
            var remaining = 1

            return fake<ResultSet> { method, _ ->
                when (method.name) {
                    "next" -> remaining-- > 0
                    "getString" -> value
                    else -> null
                }
            }
        }

        private fun noResults(): Any = fake<ResultSet> { method, _ ->
            if (method.name == "next") false else null
        }

        val creates: List<String> get() = statements.filter { it.startsWith("CREATE TABLE") }
    }

    private fun AbstractDBConnection.recordEverything() {
        prepareProfileStorage()
        prepareBookkeeping()
    }

    @Test
    @DisplayName("mysql creates the tables existing servers have")
    fun `mysql creates tables existing`() {
        val recording = Recording("8.0.36")

        MySQLDBConnection(recording.dataSource, "eco_").recordEverything()

        assertEquals(MYSQL_TABLES, recording.creates)
    }

    @Test
    @DisplayName("mariadb creates the tables existing servers have")
    fun `mariadb creates tables`() {
        val recording = Recording("10.6.16-MariaDB")

        MariaDBConnection(recording.dataSource, "eco_").recordEverything()

        assertEquals(MYSQL_TABLES, recording.creates)
    }

    @Test
    @DisplayName("postgresql creates the tables existing servers have, with mixed case columns quoted")
    fun `postgresql creates tables`() {
        val recording = Recording()

        PostgreSQLDBConnection(recording.dataSource, "eco_").recordEverything()

        assertEquals(POSTGRES_TABLES, recording.creates)
    }

    private fun valueColumnAlters(recording: Recording): List<String> =
        recording.statements.filter { it.contains("MODIFY COLUMN dataValue") }

    /**
     * Implementation notes:
     * - `val recording = Recording(version = "8.0.36", valueColumnType = "text"...`: TEXT for the string table, as information_schema spells it; only the two MEDIUMTEXT
     *   tables are out of date.
     */
    @Test
    @DisplayName("mysql leaves a value column alone once it has the type")
    fun `mysql leaves value column`() {
        val recording = Recording(version = "8.0.36", valueColumnType = "text")

        MySQLDBConnection(recording.dataSource, "eco_").prepareProfileStorage()

        assertEquals(
            listOf(
                "ALTER TABLE eco_config MODIFY COLUMN dataValue MEDIUMTEXT",
                "ALTER TABLE eco_string_list MODIFY COLUMN dataValue MEDIUMTEXT"
            ),
            valueColumnAlters(recording)
        )
    }

    @Test
    @DisplayName("mysql widens a value column an older version left narrower")
    fun `mysql widens value column`() {
        val recording = Recording(version = "8.0.36", valueColumnType = "varchar")

        MySQLDBConnection(recording.dataSource, "eco_").prepareProfileStorage()

        assertEquals(
            listOf(
                "ALTER TABLE eco_string MODIFY COLUMN dataValue TEXT",
                "ALTER TABLE eco_config MODIFY COLUMN dataValue MEDIUMTEXT",
                "ALTER TABLE eco_string_list MODIFY COLUMN dataValue MEDIUMTEXT"
            ),
            valueColumnAlters(recording)
        )
    }

    @Test
    @DisplayName("mysql names the new row from the release that allows it")
    fun `mysql names new row from`() {
        for ((version, alias) in listOf(
            "8.0.36" to true,
            "8.0.19" to true,
            "9.1.0" to true,
            "8.0.18" to false,
            "5.7.44" to false,
            "5.5.5-10.6.16-MariaDB" to false,
            "10.6.16-MariaDB" to false,
            "unparseable" to false
        )) {
            val recording = Recording(version)

            MySQLDBConnection(recording.dataSource, "eco_").setValue(StoredInt, PROFILE, "k", 1)

            val update = if (alias) {
                "AS NEW ON DUPLICATE KEY UPDATE dataValue=NEW.dataValue"
            } else {
                "ON DUPLICATE KEY UPDATE dataValue=VALUES(dataValue)"
            }

            assertEquals(
                listOf("INSERT INTO eco_int (profileUUID, dataKey, dataValue) VALUES (?, ?, ?) $update"),
                recording.statements,
                version
            )
        }
    }

    @Test
    @DisplayName("mariadb never names the new row, whatever version it reports")
    fun `mariadb never names new row,`() {
        val recording = Recording("11.4.2-MariaDB")

        MariaDBConnection(recording.dataSource, "eco_").setValue(StoredInt, PROFILE, "k", 1)

        assertEquals(
            listOf(
                "INSERT INTO eco_int (profileUUID, dataKey, dataValue) VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE dataValue=VALUES(dataValue)"
            ),
            recording.statements
        )
    }

    @Test
    @DisplayName("postgresql upserts on the quoted primary key")
    fun `postgresql upserts quoted`() {
        val recording = Recording()

        PostgreSQLDBConnection(recording.dataSource, "eco_").setList(PROFILE, "k", listOf("a"))

        assertEquals(
            listOf(
                "DELETE FROM eco_string_list WHERE \"profileUUID\" = ? AND \"dataKey\" = ? AND \"listIndex\" >= ?",
                "INSERT INTO eco_string_list (\"profileUUID\", \"dataKey\", \"listIndex\", \"dataValue\") " +
                        "VALUES (?, ?, ?, ?) ON CONFLICT (\"profileUUID\", \"dataKey\", \"listIndex\") " +
                        "DO UPDATE SET \"dataValue\"=EXCLUDED.\"dataValue\""
            ),
            recording.statements
        )
    }

    private fun AbstractDBConnection.replaceEachWay() {
        replaceString(PROFILE, "k", expected = null, value = "a")
        replaceString(PROFILE, "k", expected = "a", value = "b")
        replaceString(PROFILE, "k", expected = "b", value = null)
    }

    @Test
    @DisplayName("mysql replaces in one statement")
    fun `mysql replaces in one go`() {
        val recording = Recording("8.0.36")

        MySQLDBConnection(recording.dataSource, "eco_").replaceEachWay()

        val matchesExpected = "WHERE profileUUID = ? AND dataKey = ? AND " +
                "CAST(CONVERT(dataValue USING utf8mb4) AS BINARY) = CAST(CONVERT(? USING utf8mb4) AS BINARY)"
        assertEquals(
            listOf(
                "INSERT INTO eco_string (profileUUID, dataKey, dataValue) VALUES (?, ?, ?)",
                "UPDATE eco_string SET dataValue = ? $matchesExpected",
                "DELETE FROM eco_string $matchesExpected"
            ),
            recording.statements
        )
    }

    @Test
    @DisplayName("mysql does not replace a duplicate")
    fun `mysql keeps a duplicate`() {
        val recording = Recording(updateFailure = SQLException("Duplicate entry", "23000", 1062))

        assertFalse(MySQLDBConnection(recording.dataSource, "eco_").replaceString(PROFILE, "k", expected = null, value = "a"))
        assertEquals(1, recording.statements.size)
    }

    @Test
    fun `mysql reports a value too long`() {
        val recording = Recording(updateFailure = SQLException("Data too long", "22001", 1406))
        val connection = MySQLDBConnection(recording.dataSource, "eco_")

        assertThrows<SQLException> { connection.replaceString(PROFILE, "k", expected = null, value = "a") }
    }

    @Test
    @DisplayName("postgresql replaces in one statement")
    fun `postgresql replaces in one go`() {
        val recording = Recording()

        PostgreSQLDBConnection(recording.dataSource, "eco_").replaceEachWay()

        val matchesExpected = "WHERE \"profileUUID\" = ? AND \"dataKey\" = ? AND \"dataValue\" = ?"
        assertEquals(
            listOf(
                "INSERT INTO eco_string (\"profileUUID\", \"dataKey\", \"dataValue\") VALUES (?, ?, ?) " +
                        "ON CONFLICT (\"profileUUID\", \"dataKey\") DO NOTHING",
                "UPDATE eco_string SET \"dataValue\" = ? $matchesExpected",
                "DELETE FROM eco_string $matchesExpected"
            ),
            recording.statements
        )
    }

    @Test
    @DisplayName("mysql stores a profile id as 16 big endian bytes")
    fun `mysql stores profile id as 16`() {
        val recording = Recording("8.0.36")

        MySQLDBConnection(recording.dataSource, "eco_").setValue(StoredInt, PROFILE, "k", 42)

        assertEquals(PROFILE_BYTES, (checkNotNull(recording.bound[0]) as ByteArray).toHex())
        assertEquals(listOf("k", 42), recording.bound.drop(1))
    }

    @Test
    @DisplayName("postgresql stores a profile id as a uuid")
    fun `postgresql stores profile id`() {
        val recording = Recording()

        PostgreSQLDBConnection(recording.dataSource, "eco_").setValue(StoredInt, PROFILE, "k", 42)

        assertEquals(listOf(PROFILE, "k", 42), recording.bound)
    }

    @Test
    @DisplayName("mysql creates the legacy store existing servers have")
    fun `mysql creates legacy store`() {
        val recording = Recording("8.0.36")

        MySQLDBConnection(recording.dataSource, "eco_").prepareLegacyStorage()

        assertEquals(
            listOf("CREATE TABLE IF NOT EXISTS eco_data (id BINARY(16) PRIMARY KEY, json_data text NOT NULL)"),
            recording.statements
        )
    }

    @Test
    @DisplayName("sqlite ends up with the schema existing servers have")
    fun `sqlite ends up schema existing`(@TempDir(cleanup = CleanupMode.NEVER) dir: Path) {
        val file = dir.resolve("data.db").toFile()

        SQLiteDBConnection(file).recordEverything()

        assertEquals(SQLITE_TABLES, open(file.absolutePath).use { it.schema() })
    }

    @Test
    @DisplayName("sqlite stores each value the way existing servers do")
    fun `sqlite stores value way`(@TempDir(cleanup = CleanupMode.NEVER) dir: Path) {
        val file = dir.resolve("data.db").toFile()
        val connection = SQLiteDBConnection(file).apply { prepareProfileStorage() }

        connection.setValue(StoredInt, PROFILE, "k", 42)
        connection.setValue(type = StoredString, uuid = PROFILE, key = "k", value = "hello")
        connection.setValue(StoredBoolean, PROFILE, "k", true)
        connection.setValue(StoredDouble, PROFILE, "k", 1.5)
        connection.setValue(StoredBigDecimal, PROFILE, "k", "100.50".toBigDecimal())
        connection.setList(PROFILE, "k", listOf("a", "b"))

        open(file.absolutePath).use { entry ->
            assertEquals("blob:${PROFILE_BYTES.uppercase()}:integer:42", entry.row("eco_int"))
            assertEquals("blob:${PROFILE_BYTES.uppercase()}:text:hello", entry.row("eco_string"))
            assertEquals("blob:${PROFILE_BYTES.uppercase()}:integer:1", entry.row("eco_boolean"))
            assertEquals("blob:${PROFILE_BYTES.uppercase()}:real:1.5", entry.row("eco_double"))
            assertEquals("blob:${PROFILE_BYTES.uppercase()}:text:100.50", entry.row("eco_big_decimal"))
        }
    }

    @Test
    @DisplayName("sqlite reads back rows an earlier version wrote")
    fun `sqlite reads back rows earlier`(@TempDir(cleanup = CleanupMode.NEVER) dir: Path) {
        val file = dir.resolve("data.db").toFile()

        open(file.absolutePath).use { raw ->
            raw.createStatement().use { statement ->
                for (table in SQLITE_TABLES.filterNot { it.contains("eco_bookkeeping") }) {
                    statement.executeUpdate(table)
                }

                val id = "x'$PROFILE_BYTES'"
                statement.executeUpdate("INSERT INTO eco_int VALUES ($id, 'k', 42)")
                statement.executeUpdate("INSERT INTO eco_boolean VALUES ($id, 'k', 1)")
                statement.executeUpdate("INSERT INTO eco_double VALUES ($id, 'k', 1.5)")
                statement.executeUpdate("INSERT INTO eco_big_decimal VALUES ($id, 'k', '100.50')")
                statement.executeUpdate("INSERT INTO eco_string VALUES ($id, 'k', 'hello')")
                statement.executeUpdate("INSERT INTO eco_config VALUES ($id, 'k', '{}')")
                statement.executeUpdate("INSERT INTO eco_string_list VALUES ($id, 'k', 1, 'b'), ($id, 'k', 0, 'a')")
            }
        }

        val connection = SQLiteDBConnection(file).apply { prepareProfileStorage() }

        assertEquals(42, connection.getValue(StoredInt, PROFILE, "k"))
        assertEquals(true, connection.getValue(StoredBoolean, PROFILE, "k"))
        assertEquals(1.5, connection.getValue(StoredDouble, PROFILE, "k"))
        assertEquals("100.50".toBigDecimal(), connection.getValue(StoredBigDecimal, PROFILE, "k"))
        assertEquals("hello", connection.getValue(StoredString, PROFILE, "k"))
        assertEquals("{}", connection.getValue(StoredDocument, PROFILE, "k"))
        assertEquals(listOf("a", "b"), connection.getList(PROFILE, "k"))
        assertEquals(setOf(PROFILE), connection.getProfileIds(StoredInt))
        assertTrue(connection.hasProfile(StoredStringList, PROFILE))
    }

    private fun open(path: String): Connection {
        Class.forName("org.sqlite.JDBC")
        return DriverManager.getConnection("jdbc:sqlite:$path")
    }

    private fun Connection.schema(): List<String> = createStatement().use { statement ->
        statement.executeQuery("SELECT sql FROM sqlite_master WHERE type = 'table'").use { results ->
            buildList {
                while (results.next()) {
                    add(results.getString(1))
                }
            }.sorted()
        }
    }

    private fun Connection.row(table: String): String = createStatement().use { statement ->
        statement.executeQuery("SELECT typeof(profileUUID), hex(profileUUID), typeof(dataValue), dataValue FROM $table")
            .use { results ->
                assertTrue(results.next(), table)
                (1..4).joinToString(":") { results.getString(it) }
            }
    }
}

private fun ByteArray.toHex(): String = HexFormat.of().formatHex(this)

private inline fun <reified T> fake(crossinline answer: (Method, Array<Any?>) -> Any?): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { self, method, args ->
        when (method.name) {
            "toString" -> "fake"
            "hashCode" -> System.identityHashCode(self)
            else -> answer(method, args ?: emptyArray()) ?: when (method.returnType) {
                JavaBoolean.TYPE -> false
                Integer.TYPE -> 0
                JavaLong.TYPE -> 0L
                else -> null
            }
        }
    } as T

private val MYSQL_TABLES = listOf(
    "CREATE TABLE IF NOT EXISTS eco_string (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue text NOT NULL, CONSTRAINT pk_eco_string PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_boolean (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue BOOLEAN NOT NULL, CONSTRAINT pk_eco_boolean PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_int (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue INT NOT NULL, CONSTRAINT pk_eco_int PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_double (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue DOUBLE PRECISION NOT NULL, CONSTRAINT pk_eco_double PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_big_decimal (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue DECIMAL(34, 4) NOT NULL, CONSTRAINT pk_eco_big_decimal PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_config (profileUUID BINARY(16), dataKey VARCHAR(191), dataValue MEDIUMTEXT NOT NULL, CONSTRAINT pk_eco_config PRIMARY KEY (profileUUID, dataKey))",
    "CREATE TABLE IF NOT EXISTS eco_string_list (profileUUID BINARY(16), dataKey VARCHAR(191), listIndex INT, dataValue MEDIUMTEXT NOT NULL, CONSTRAINT pk_eco_string_list PRIMARY KEY (profileUUID, dataKey, listIndex))",
    "CREATE TABLE IF NOT EXISTS eco_bookkeeping (dataKey VARCHAR(191), listIndex INT, dataValue text NOT NULL, CONSTRAINT pk_eco_bookkeeping PRIMARY KEY (dataKey, listIndex))"
)

private val POSTGRES_TABLES = listOf(
    "CREATE TABLE IF NOT EXISTS eco_string (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" TEXT NOT NULL, CONSTRAINT pk_eco_string PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_boolean (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" BOOLEAN NOT NULL, CONSTRAINT pk_eco_boolean PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_int (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" INT NOT NULL, CONSTRAINT pk_eco_int PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_double (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" DOUBLE PRECISION NOT NULL, CONSTRAINT pk_eco_double PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_big_decimal (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" DECIMAL(34, 4) NOT NULL, CONSTRAINT pk_eco_big_decimal PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_config (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"dataValue\" TEXT NOT NULL, CONSTRAINT pk_eco_config PRIMARY KEY (\"profileUUID\", \"dataKey\"))",
    "CREATE TABLE IF NOT EXISTS eco_string_list (\"profileUUID\" uuid, \"dataKey\" VARCHAR(191), \"listIndex\" INT, \"dataValue\" TEXT NOT NULL, CONSTRAINT pk_eco_string_list PRIMARY KEY (\"profileUUID\", \"dataKey\", \"listIndex\"))",
    "CREATE TABLE IF NOT EXISTS eco_bookkeeping (\"dataKey\" VARCHAR(191), \"listIndex\" INT, \"dataValue\" TEXT NOT NULL, CONSTRAINT pk_eco_bookkeeping PRIMARY KEY (\"dataKey\", \"listIndex\"))"
)

// As sqlite_master holds them, sorted by statement.
private val SQLITE_TABLES = listOf(
    "CREATE TABLE eco_big_decimal (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue TEXT NOT NULL, CONSTRAINT pk_eco_big_decimal PRIMARY KEY (profileUUID, dataKey)) WITHOUT ROWID",
    "CREATE TABLE eco_bookkeeping (dataKey VARCHAR(191) NOT NULL, listIndex INT NOT NULL, dataValue TEXT NOT NULL, CONSTRAINT pk_eco_bookkeeping PRIMARY KEY (dataKey, listIndex), CONSTRAINT chk_eco_bookkeeping_signed_integer_listIndex CHECK (listIndex BETWEEN -2147483648 AND 2147483647))",
    "CREATE TABLE eco_boolean (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue BOOLEAN NOT NULL, CONSTRAINT pk_eco_boolean PRIMARY KEY (profileUUID, dataKey)) WITHOUT ROWID",
    "CREATE TABLE eco_config (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue TEXT NOT NULL, CONSTRAINT pk_eco_config PRIMARY KEY (profileUUID, dataKey)) WITHOUT ROWID",
    "CREATE TABLE eco_double (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue DOUBLE PRECISION NOT NULL, CONSTRAINT pk_eco_double PRIMARY KEY (profileUUID, dataKey)) WITHOUT ROWID",
    "CREATE TABLE eco_int (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue INT NOT NULL, CONSTRAINT pk_eco_int PRIMARY KEY (profileUUID, dataKey), CONSTRAINT chk_eco_int_signed_integer_dataValue CHECK (dataValue BETWEEN -2147483648 AND 2147483647)) WITHOUT ROWID",
    "CREATE TABLE eco_string (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, dataValue TEXT NOT NULL, CONSTRAINT pk_eco_string PRIMARY KEY (profileUUID, dataKey)) WITHOUT ROWID",
    "CREATE TABLE eco_string_list (profileUUID BINARY(16) NOT NULL, dataKey TEXT NOT NULL, listIndex INT NOT NULL, dataValue TEXT NOT NULL, CONSTRAINT pk_eco_string_list PRIMARY KEY (profileUUID, dataKey, listIndex), CONSTRAINT chk_eco_string_list_signed_integer_listIndex CHECK (listIndex BETWEEN -2147483648 AND 2147483647)) WITHOUT ROWID"
)
