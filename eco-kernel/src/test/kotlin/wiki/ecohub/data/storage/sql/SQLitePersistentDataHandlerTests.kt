package wiki.ecohub.data.storage.sql

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.configOf
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.io.File
import java.math.BigDecimal
import java.nio.file.Files
import java.util.UUID

/**
 * SQLite is the default store for every single-node server, so each key type's round trip is
 * pinned against a real database file rather than a mock.
 */
class SQLitePersistentDataHandlerTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            stubEcoConfigFactory()
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unstubEcoConfigFactory()
        }
    }

    private val stringKey =
        PersistentDataKey(namespacedKeyOf(namespace = "sqlite", key = "string"), PersistentDataKeyType.STRING, "")
    private val boolKey =
        PersistentDataKey(namespacedKeyOf(namespace = "sqlite", key = "bool"), PersistentDataKeyType.BOOLEAN, false)
    private val intKey =
        PersistentDataKey(namespacedKeyOf(namespace = "sqlite", key = "int"), PersistentDataKeyType.INT, 0)
    private val doubleKey =
        PersistentDataKey(namespacedKeyOf(namespace = "sqlite", key = "double"), PersistentDataKeyType.DOUBLE, 0.0)
    private val decimalKey = PersistentDataKey(
        namespacedKeyOf(namespace = "sqlite", key = "decimal"),
        PersistentDataKeyType.BIG_DECIMAL,
        BigDecimal.ZERO
    )
    private val configKey = PersistentDataKey(
        namespacedKeyOf(namespace = "sqlite", key = "config"),
        PersistentDataKeyType.CONFIG,
        EcoConfigSection(ConfigType.JSON) as Config
    )
    private val listKey = PersistentDataKey(
        namespacedKeyOf(namespace = "sqlite", key = "list"),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )

    private fun tempDatabase(): File =
        Files.createTempDirectory("eco-sqlite-test").resolve("nested").resolve("data.db").toFile()

    private fun <T> writingThenReading(
        file: File,
        write: (SQLitePersistentDataHandler) -> Unit,
        read: (SQLitePersistentDataHandler) -> T
    ): T {
        val writer = SQLitePersistentDataHandler(file)
        write(writer)
        writer.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            return read(reader)
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("the database file and its parent directory are created")
    fun `database file parent directory`() {
        val file = tempDatabase()
        SQLitePersistentDataHandler(file).shutdown()

        assertTrue(file.exists(), "expected ${file.absolutePath} to have been created")
    }

    @Test
    @DisplayName("every simple key type round trips")
    fun `simple key type round trips`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val values = writingThenReading(
            file,
            { element ->
                element.write(uuid, stringKey, "hello")
                element.write(uuid, boolKey, true)
                element.write(uuid, intKey, 42)
                element.write(uuid, doubleKey, 1.5)
                element.write(uuid, listKey, listOf("a", "b", "c"))
            },
            { element ->
                listOf(
                    element.read(uuid, stringKey),
                    element.read(uuid, boolKey),
                    element.read(uuid, intKey),
                    element.read(uuid, doubleKey),
                    element.read(uuid, listKey)
                )
            }
        )

        assertEquals(listOf<Any?>("hello", true, 42, 1.5, listOf("a", "b", "c")), values)
    }

    @Test
    fun `a config value round trips`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val stored = writingThenReading(
            file,
            { it.write(uuid, configKey, configOf("nested" to mapOf("value" to 3))) },
            { it.read(uuid, configKey) }
        )

        assertEquals(3, stored?.getInt("nested.value"))
    }

    /**
     * Implementation notes:
     * - `val uuid = UUID.randomUUID()`: Stored as TEXT precisely so that trailing scale survives; a REAL column would report
     *   100.5 here, silently rounding every balance on the server.
     */
    @Test
    fun `a big decimal keeps its scale`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val stored = writingThenReading(
            file,
            { it.write(uuid, decimalKey, "100.50".toBigDecimal()) },
            { it.read(uuid, decimalKey) }
        )

        assertEquals("100.50", stored?.toPlainString())
    }

    @Test
    @DisplayName("a big decimal keeps thirty significant digits")
    fun `big decimal keeps thirty`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()
        val value = "123456789012345678901234567890.1234".toBigDecimal()

        val stored = writingThenReading(
            file,
            { it.write(uuid, decimalKey, value) },
            { it.read(uuid, decimalKey) }
        )

        assertEquals(value, stored)
    }

    @Test
    @DisplayName("shortening a list removes the trailing rows")
    fun `shortening list removes`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val writer = SQLitePersistentDataHandler(file)
        writer.write(uuid, listKey, listOf("a", "b", "c"))
        writer.shutdown()

        val rewriter = SQLitePersistentDataHandler(file)
        rewriter.write(uuid, listKey, listOf("a"))
        rewriter.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        val stored = try {
            reader.read(uuid, listKey)
        } finally {
            reader.shutdown()
        }

        assertEquals(listOf("a"), stored)
    }

    @Test
    @DisplayName("readAllKeys spans more uuids than one chunk")
    fun `readAllKeys spans more uuids`() {
        val uuids = List(2_500) { UUID.randomUUID() }
        val file = tempDatabase()

        val values = writingThenReading(
            file,
            { handler -> uuids.forEachIndexed { index, uuid -> handler.write(uuid, intKey, index) } },
            { it.readAllKeys(uuids.toSet(), listOf(intKey, stringKey)) }
        )

        assertEquals(uuids.size, values[intKey]?.size)
        assertEquals(emptyMap<UUID, Any>(), values[stringKey])
    }

    private fun File.sibling(suffix: String) = File("$path$suffix")

    private fun readAndClose(file: File, uuid: UUID): Pair<Int?, String?> {
        val reader = SQLitePersistentDataHandler(file)
        try {
            return reader.read(uuid, intKey) to reader.read(uuid, stringKey)
        } finally {
            reader.shutdown()
            reader.closePool()
        }
    }

    @Test
    fun `closing removes temp files`() {
        val file = tempDatabase()
        val handler = SQLitePersistentDataHandler(file)
        handler.write(UUID.randomUUID(), intKey, 1)
        handler.shutdown()
        assertTrue(file.sibling("-wal").exists(), "expected a WAL before close")

        handler.closePool()

        assertTrue(file.exists())
        assertFalse(file.sibling("-wal").exists(), "expected the WAL to be removed")
        assertFalse(file.sibling("-shm").exists(), "expected the shm to be removed")
    }

    @Test
    fun `closed store keeps every write`() {
        val file = tempDatabase()
        val uuids = List(500) { UUID.randomUUID() }
        val handler = SQLitePersistentDataHandler(file)
        uuids.forEachIndexed { index, uuid ->
            handler.write(uuid, intKey, index)
            handler.write(uuid, stringKey, "value-$index")
        }
        handler.shutdown()
        handler.closePool()

        assertFalse(file.sibling("-wal").exists())
        val reader = SQLitePersistentDataHandler(file)
        try {
            uuids.forEachIndexed { index, uuid ->
                assertEquals(index, reader.read(uuid, intKey))
                assertEquals("value-$index", reader.read(uuid, stringKey))
            }
        } finally {
            reader.shutdown()
            reader.closePool()
        }
    }

    @Test
    fun `leftover wal is recovered`() {
        val file = tempDatabase()
        val uuid = UUID.randomUUID()
        val running = SQLitePersistentDataHandler(file)
        running.write(uuid, intKey, 7)
        running.write(uuid, stringKey, "kept")
        running.shutdown()

        val copy = Files.createTempDirectory("eco-sqlite-crash").resolve("data.db").toFile()
        file.copyTo(copy)
        file.sibling("-wal").copyTo(copy.sibling("-wal"))
        running.closePool()
        assertTrue(copy.sibling("-wal").length() > 0, "expected the writes to be in the WAL")

        assertEquals(7 to "kept", readAndClose(copy, uuid))
        assertFalse(copy.sibling("-wal").exists(), "expected the WAL to be checkpointed")
        assertEquals(7 to "kept", readAndClose(copy, uuid))
    }
}
