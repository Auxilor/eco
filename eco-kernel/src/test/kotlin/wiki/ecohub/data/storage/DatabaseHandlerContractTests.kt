package wiki.ecohub.data.storage

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.NamespacedKey
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.sql.DatabasePersistentDataHandler
import wiki.ecohub.data.storage.sql.SQLiteDBConnection
import java.io.File
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * The base handler carries every serializer and batched read for every database at once, so a
 * defect here is a defect on all of them. It is exercised through a minimal test subclass over a
 * real sqlite file rather than through any production handler.
 */
class DatabaseHandlerContractTests {
    companion object {
        /**
         * Constructing a [PersistentDataKey] registers it through the eco singleton, and
         * getSavedUUIDs reads that registry back to decide which tables to scan -- so the stub has
         * to route registration where the real implementation routes it.
         */
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val eco = mockk<Eco>(relaxed = true)
            every { eco.registerPersistentKey(any()) } answers { KeyRegistry.registerKey(firstArg()) }

            mockkObject(Eco)
            every { Eco.get() } returns eco
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private class TestHandler(file: File) : DatabasePersistentDataHandler("test", SQLiteDBConnection(file, "test_"))

    private val intKey = PersistentDataKey(namespacedKeyOf(namespace = "test", key = "int_key"), PersistentDataKeyType.INT, 0)
    private val otherIntKey = PersistentDataKey(namespacedKeyOf(namespace = "test", key = "other_int"), PersistentDataKeyType.INT, 0)
    private val stringKey =
        PersistentDataKey(namespacedKeyOf(namespace = "test", key = "string_key"), PersistentDataKeyType.STRING, "")
    private val listKey = PersistentDataKey(
        namespacedKeyOf(namespace = "test", key = "list_key"),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )

    private fun tempDatabase(): File =
        Files.createTempDirectory("eco-database-test").resolve("data.db").toFile()

    /**
     * Writes are dispatched to the handler's own executor, so the only way to know they landed is
     * to shut the handler down; a second handler over the same file does the reading.
     */
    private fun <T> writingThenReading(file: File, write: (TestHandler) -> Unit, read: (TestHandler) -> T): T {
        val writer = TestHandler(file)
        write(writer)
        writer.shutdown()

        val reader = TestHandler(file)
        try {
            return read(reader)
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("an unregistered key round trips")
    fun `unregistered key round trips`() {
        val uuid = UUID.randomUUID()
        val key = PersistentDataKey.unregistered(
            namespacedKeyOf(namespace = "test", key = "unregistered"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )

        val value = writingThenReading(
            tempDatabase(),
            { it.write(uuid, key, listOf("a", "b")) },
            { it.readAll(setOf(uuid), key)[uuid] }
        )

        assertEquals(listOf("a", "b"), value)
        assertNull(KeyRegistry.getKey(key.key))
    }

    @Test
    @DisplayName("a key stored as two types is reported, and found as the first")
    fun `key stored as two types`() {
        val uuid = UUID.randomUUID()
        val name = NamespacedKey("test", "two_types")
        val warnings = mutableListOf<String>()
        val listener = object : Handler() {
            override fun publish(record: LogRecord) {
                if (record.level == Level.WARNING) {
                    warnings += record.message
                }
            }

            override fun flush() = Unit

            override fun close() = Unit
        }
        val logger = Logger.getLogger("eco")
        logger.addHandler(listener)

        try {
            val found = writingThenReading(
                tempDatabase(),
                { handler ->
                    handler.write(uuid, PersistentDataKey.unregistered(name, PersistentDataKeyType.STRING, ""), "old")
                    handler.write(uuid, PersistentDataKey.unregistered(name, PersistentDataKeyType.STRING_LIST, emptyList()), listOf("new"))
                },
                { it.getStoredKeys(uuid, setOf("test")) }
            )

            assertEquals(listOf<Any>(PersistentDataKeyType.STRING), found.map { it.type })
            assertEquals(
                listOf("$name of $uuid is stored as both STRING and STRING_LIST. Only the STRING value will be migrated."),
                warnings
            )
        } finally {
            logger.removeHandler(listener)
        }
    }

    @Test
    @DisplayName("replaces only the expected value")
    fun `replaces only expected value`() {
        val uuid = UUID.randomUUID()
        val handler = TestHandler(tempDatabase())

        try {
            assertFalse(handler.replace(uuid, stringKey, expected = "a", value = "b"))
            assertTrue(handler.replace(uuid, stringKey, expected = null, value = "a"))
            assertFalse(handler.replace(uuid, stringKey, expected = null, value = "b"))
            assertFalse(handler.replace(uuid, stringKey, expected = "A", value = "b"))
            assertEquals("a", handler.read(uuid, stringKey))

            assertTrue(handler.replace(uuid, stringKey, expected = "a", value = "b"))
            assertEquals("b", handler.read(uuid, stringKey))

            assertFalse(handler.replace(uuid, stringKey, expected = "a", value = null))
            assertTrue(handler.replace(uuid, stringKey, expected = "b", value = null))
            assertNull(handler.read(uuid, stringKey))
            assertTrue(handler.replace(uuid, stringKey, expected = null, value = null))
        } finally {
            handler.shutdown()
        }
    }

    @Test
    fun `only one of many replaces wins`() {
        val uuid = UUID.randomUUID()
        val handler = TestHandler(tempDatabase())

        try {
            val attempts = List(16) { index ->
                CompletableFuture.supplyAsync { handler.replace(uuid, stringKey, expected = null, value = "$index") }
            }

            assertEquals(1, attempts.count { it.join() })
        } finally {
            handler.shutdown()
        }
    }

    @Test
    fun `a single value round trips`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val value = writingThenReading(
            file,
            { it.write(uuid, intKey, 42) },
            { it.read(uuid, intKey) }
        )

        assertEquals(42, value)
    }

    @Test
    @DisplayName("a list value round trips in order")
    fun `list value round trips order`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val value = writingThenReading(
            file,
            { it.write(uuid, listKey, listOf("a", "b", "c")) },
            { it.read(uuid, listKey) }
        )

        assertEquals(listOf("a", "b", "c"), value)
    }

    @Test
    @DisplayName("writing a shorter list drops what it replaced")
    fun `writing shorter list drops`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val value = writingThenReading(
            file,
            { element ->
                element.write(uuid, listKey, listOf("a", "b", "c"))
                element.write(uuid, listKey, listOf("d"))
            },
            { it.read(uuid, listKey) }
        )

        assertEquals(listOf("d"), value)
    }

    @Test
    @DisplayName("readAll omits uuids with no stored value")
    fun `readAll omits uuids no stored`() {
        val stored = UUID.randomUUID()
        val absent = UUID.randomUUID()
        val file = tempDatabase()

        val values = writingThenReading(
            file,
            { it.write(stored, intKey, 7) },
            { it.readAll(setOf(stored, absent), intKey) }
        )

        assertEquals(mapOf(stored to 7), values)
    }

    @Test
    @DisplayName("readAllKeys returns every requested key")
    fun `readAllKeys returns requested`() {
        val uuid = UUID.randomUUID()
        val file = tempDatabase()

        val values = writingThenReading(
            file,
            { element ->
                element.write(uuid, intKey, 1)
                element.write(uuid, stringKey, "hello")
            },
            { it.readAllKeys(setOf(uuid), listOf(intKey, otherIntKey, stringKey)) }
        )

        assertEquals(mapOf(uuid to 1), values[intKey])
        assertEquals(emptyMap<UUID, Any>(), values[otherIntKey])
        assertEquals(mapOf<UUID, Any>(uuid to "hello"), values[stringKey])
    }

    /**
     * Implementation notes:
     * - `val uuids = List(2_500) { UUID.randomUUID() }`: UUID_CHUNK_SIZE is 1000, so this crosses the chunk boundary the batched read splits on --
     *   the case where a dropped chunk would go unnoticed on a small test.
     */
    @Test
    @DisplayName("readAllKeys spans more uuids than one chunk")
    fun `readAllKeys spans more uuids`() {
        val uuids = List(2_500) { UUID.randomUUID() }
        val file = tempDatabase()

        val values = writingThenReading(
            file,
            { handler -> uuids.forEachIndexed { index, uuid -> handler.write(uuid, intKey, index) } },
            { it.readAllKeys(uuids.toSet(), listOf(intKey)) }
        )

        assertEquals(uuids.size, values[intKey]?.size)
        assertEquals(2_499, values[intKey]?.get(uuids.last()))
    }

    @Test
    @DisplayName("getSavedUUIDs reports every profile with stored data")
    fun `getSavedUUIDs reports profile`() {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val file = tempDatabase()

        val saved = writingThenReading(
            file,
            { element ->
                element.write(first, intKey, 1)
                element.write(second, stringKey, "x")
            },
            { it.getSavedUUIDs() }
        )

        assertEquals(setOf(first, second), saved)
    }
}
