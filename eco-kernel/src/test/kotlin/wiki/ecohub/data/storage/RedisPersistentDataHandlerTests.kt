package wiki.ecohub.data.storage

import com.github.fppt.jedismock.RedisServer
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import redis.clients.jedis.Jedis
import redis.clients.jedis.JedisPool
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.CompletableFuture

/**
 * Redis is a shared store for a whole network, so each key type's round trip is pinned against a
 * real RESP server (jedis-mock) rather than a mocked client: the encoding is what every server on
 * the network has to agree on.
 */
class RedisPersistentDataHandlerTests {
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
        PersistentDataKey(namespacedKeyOf(namespace = "redis", key = "string"), PersistentDataKeyType.STRING, "")
    private val boolKey =
        PersistentDataKey(namespacedKeyOf(namespace = "redis", key = "bool"), PersistentDataKeyType.BOOLEAN, false)
    private val intKey =
        PersistentDataKey(namespacedKeyOf(namespace = "redis", key = "int"), PersistentDataKeyType.INT, 0)
    private val doubleKey =
        PersistentDataKey(namespacedKeyOf(namespace = "redis", key = "double"), PersistentDataKeyType.DOUBLE, 0.0)
    private val decimalKey = PersistentDataKey(
        namespacedKeyOf(namespace = "redis", key = "decimal"),
        PersistentDataKeyType.BIG_DECIMAL,
        BigDecimal.ZERO
    )
    private val configKey = PersistentDataKey(
        namespacedKeyOf(namespace = "redis", key = "config"),
        PersistentDataKeyType.CONFIG,
        EcoConfigSection(ConfigType.JSON) as Config
    )
    private val listKey = PersistentDataKey(
        namespacedKeyOf(namespace = "redis", key = "list"),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )

    private lateinit var server: RedisServer

    @BeforeEach
    fun startServer() {
        server = RedisServer.newRedisServer().start()
    }

    @AfterEach
    fun stopServer() {
        server.stop()
    }

    private fun handler(prefix: String = "eco:") =
        RedisPersistentDataHandler(JedisPool(server.host, server.bindPort), prefix, 4)

    private fun raw(): Jedis = Jedis(server.host, server.bindPort)

    private fun <T> writingThenReading(
        write: (RedisPersistentDataHandler) -> Unit,
        read: (RedisPersistentDataHandler) -> T
    ): T {
        val writer = handler()
        write(writer)
        writer.shutdown()

        val reader = handler()
        try {
            return read(reader)
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("replaces only the expected value")
    fun `replaces only expected value`() {
        val uuid = UUID.randomUUID()
        val handler = handler()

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
        val handler = handler()

        try {
            val attempts = List(16) { index ->
                CompletableFuture.supplyAsync { handler.replace(uuid, stringKey, expected = null, value = "$index") }
            }

            assertEquals(1, attempts.count { it.join() })
        } finally {
            handler.shutdown()
        }
    }

    /** A key registered when its value is saved may not be registered yet when a migration runs. */
    @Test
    @DisplayName("a value saved under a registered key is found once the key is not registered")
    fun `registered key types recorded`() {
        val uuid = UUID.randomUUID()

        mockkObject(KeyRegistry)
        try {
            every { KeyRegistry.getKey(intKey.key) } returns intKey
            every { KeyRegistry.getKey(stringKey.key) } returns stringKey

            val stored = writingThenReading(
                { writer ->
                    writer.write(uuid, intKey, 7)
                    assertTrue(writer.replace(uuid, stringKey, expected = null, value = "a"))
                },
                { reader ->
                    every { KeyRegistry.getKey(any()) } returns null
                    reader.getStoredKeys(uuid, setOf("redis"))
                }
            )

            assertEquals(
                mapOf(intKey.key to intKey.type, stringKey.key to stringKey.type),
                stored.associate { it.key to it.type }
            )
        } finally {
            unmockkObject(KeyRegistry)
        }
    }

    @Test
    @DisplayName("every simple key type round trips")
    fun `simple key type round trips`() {
        val uuid = UUID.randomUUID()

        val values = writingThenReading(
            { element ->
                element.write(uuid, stringKey, "héllo ✓")
                element.write(uuid, boolKey, true)
                element.write(uuid, intKey, -42)
                element.write(uuid, doubleKey, 1.5)
                element.write(uuid, listKey, listOf("a", "b, c", "\"d\""))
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

        assertEquals(listOf<Any?>("héllo ✓", true, -42, 1.5, listOf("a", "b, c", "\"d\"")), values)
    }

    @Test
    fun `non-finite doubles round trip`() {
        val uuid = UUID.randomUUID()
        val other = UUID.randomUUID()

        val values = writingThenReading(
            { element ->
                element.write(uuid, doubleKey, Double.NaN)
                element.write(other, doubleKey, Double.NEGATIVE_INFINITY)
            },
            { listOf(it.read(uuid, doubleKey), it.read(other, doubleKey)) }
        )

        assertEquals(listOf(Double.NaN, Double.NEGATIVE_INFINITY), values)
    }

    @Test
    @DisplayName("a nested config value round trips")
    fun `nested config value round`() {
        val uuid = UUID.randomUUID()

        val stored = writingThenReading(
            { it.write(uuid, configKey, configOf("nested" to mapOf("value" to 3, "name" to "x"))) },
            { it.read(uuid, configKey) }
        )

        assertEquals(3, stored?.getInt("nested.value"))
        assertEquals("x", stored?.getString("nested.name"))
    }

    @Test
    @DisplayName("a big decimal keeps its scale and precision")
    fun `big decimal keeps scale`() {
        val uuid = UUID.randomUUID()
        val other = UUID.randomUUID()
        val long = "123456789012345678901234567890.1234".toBigDecimal()

        val values = writingThenReading(
            { element ->
                element.write(uuid, decimalKey, "100.50".toBigDecimal())
                element.write(other, decimalKey, long)
            },
            { listOf(it.read(uuid, decimalKey), it.read(other, decimalKey)) }
        )

        assertEquals("100.50", values[0]?.toPlainString())
        assertEquals(long, values[1])
    }

    @Test
    fun `a missing value reads as null`() {
        val stored = writingThenReading({}, { it.read(UUID.randomUUID(), intKey) })

        assertNull(stored)
    }

    /**
     * Implementation notes:
     * - `val seed = handler()`: Separate sessions: writes run in parallel on the executor, so two in one session to the
     *   same key could land in either order.
     */
    @Test
    @DisplayName("an empty list removes the stored field")
    fun `empty list removes stored`() {
        val uuid = UUID.randomUUID()

        val seed = handler()
        seed.write(uuid, listKey, listOf("a"))
        seed.shutdown()

        val values = writingThenReading(
            { it.write(uuid, listKey, emptyList()) },
            { it.readAll(setOf(uuid), listKey) }
        )

        assertEquals(emptyMap<UUID, List<String>>(), values)
        raw().use { assertEquals(false, it.hexists("eco:profile:$uuid", listKey.key.toString())) }
    }

    @Test
    @DisplayName("readAll omits uuids with no stored value")
    fun `readAll omits uuids no stored`() {
        val stored = UUID.randomUUID()
        val absent = UUID.randomUUID()

        val values = writingThenReading(
            { it.write(stored, intKey, 7) },
            { it.readAll(setOf(stored, absent), intKey) }
        )

        assertEquals(mapOf(stored to 7), values)
    }

    @Test
    fun `readAll of no uuids is empty`() {
        val values = writingThenReading({}, { it.readAll(emptySet(), intKey) })

        assertEquals(emptyMap<UUID, Int>(), values)
    }

    @Test
    @DisplayName("readAllKeys reports every requested key")
    fun `readAllKeys reports requested`() {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()

        val values = writingThenReading(
            { element ->
                element.write(first, intKey, 1)
                element.write(second, intKey, 2)
                element.write(second, stringKey, "two")
            },
            { it.readAllKeys(setOf(first, second), listOf(intKey, stringKey, boolKey)) }
        )

        assertEquals(mapOf(first to 1, second to 2), values[intKey])
        assertEquals(mapOf(second to "two"), values[stringKey])
        assertEquals(emptyMap<UUID, Any>(), values[boolKey])
    }

    /**
     * Implementation notes:
     * - `raw().use { jedis -> jedis.hset("eco:profile:$first", intKey.key.toStr...`: A value no serializer can decode must not break the leaderboard's scan.
     */
    @Test
    @DisplayName("saved uuids come from the index and never decode values")
    fun `saved uuids come from index`() {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()

        val uuids = writingThenReading(
            { element ->
                element.write(first, intKey, 1)
                element.write(second, stringKey, "x")
                element.shutdown()
                raw().use { jedis -> jedis.hset("eco:profile:$first", intKey.key.toString(), "not a number") }
            },
            { it.getSavedUUIDs() }
        )

        assertEquals(setOf(first, second), uuids)
    }

    @Test
    @DisplayName("a profile exists once anything is written to it")
    fun `profile exists once anything`() {
        val stored = UUID.randomUUID()
        val absent = UUID.randomUUID()

        val exists = writingThenReading(
            { it.write(stored, boolKey, false) },
            { listOf(it.hasStoredProfile(stored), it.hasStoredProfile(absent)) }
        )

        assertEquals(listOf(true, false), exists)
    }

    @Test
    @DisplayName("a value that fails to decode reads as null")
    fun `value fails decode reads as`() {
        val uuid = UUID.randomUUID()
        raw().use { it.hset("eco:profile:$uuid", intKey.key.toString(), "not a number") }

        val stored = writingThenReading({}, { it.read(uuid, intKey) })

        assertNull(stored)
    }

    @Test
    @DisplayName("handlers with different prefixes do not see each other")
    fun `handlers different prefixes do`() {
        val uuid = UUID.randomUUID()

        val a = handler("a:")
        a.write(uuid, intKey, 1)
        a.shutdown()

        val b = handler("b:")
        try {
            assertNull(b.read(uuid, intKey))
            assertEquals(emptySet<UUID>(), b.getSavedUUIDs())
        } finally {
            b.shutdown()
        }
    }

    @Test
    @DisplayName("every write queued before shutdown is stored")
    fun `write queued before shutdown`() {
        val uuids = List(500) { UUID.randomUUID() }

        val values = writingThenReading(
            { handler -> uuids.forEachIndexed { index, uuid -> handler.write(uuid, intKey, index) } },
            { it.readAll(uuids.toSet(), intKey) }
        )

        assertEquals(uuids.size, values.size)
        assertEquals(uuids.indices.toList(), uuids.map { values[it] })
    }
}
