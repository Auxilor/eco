package wiki.ecohub.data.profile.migration

import com.github.fppt.jedismock.RedisServer
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import redis.clients.jedis.JedisPool
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.RedisPersistentDataHandler
import wiki.ecohub.data.storage.YamlPersistentDataHandler
import wiki.ecohub.data.storage.configOf
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.io.File
import java.math.BigDecimal
import java.nio.file.Files
import java.util.UUID

/**
 * The migration runs once, on a server that is locked while it happens, and its source is a file
 * players have hand-edited for years -- so every key type has to land and no stray key may stop it.
 */
class ProfileMigratorTests {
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
        PersistentDataKey(namespacedKeyOf(namespace = "migrate", key = "string"), PersistentDataKeyType.STRING, "")
    private val boolKey =
        PersistentDataKey(namespacedKeyOf(namespace = "migrate", key = "bool"), PersistentDataKeyType.BOOLEAN, false)
    private val intKey =
        PersistentDataKey(namespacedKeyOf(namespace = "migrate", key = "int"), PersistentDataKeyType.INT, 0)
    private val doubleKey =
        PersistentDataKey(namespacedKeyOf(namespace = "migrate", key = "double"), PersistentDataKeyType.DOUBLE, 0.0)
    private val decimalKey = PersistentDataKey(
        namespacedKeyOf(namespace = "migrate", key = "decimal"),
        PersistentDataKeyType.BIG_DECIMAL,
        BigDecimal.ZERO
    )
    private val configKey = PersistentDataKey(
        namespacedKeyOf(namespace = "migrate", key = "config"),
        PersistentDataKeyType.CONFIG,
        EcoConfigSection(ConfigType.JSON)
    )
    private val listKey = PersistentDataKey(
        namespacedKeyOf(namespace = "migrate", key = "list"),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )
    private val localKey = PersistentDataKey(
        namespacedKeyOf(namespace = "migrate", key = "local"),
        PersistentDataKeyType.STRING,
        "",
        true
    )

    private val alice = UUID.randomUUID()

    private fun tempDatabase(): File =
        Files.createTempDirectory("eco-migrate-test").resolve("data.db").toFile()

    private fun source() = YamlPersistentDataHandler(
        configOf(
            "player" to mapOf(
                alice.toString() to mapOf(
                    "migrate:string" to "hello",
                    "migrate:bool" to true,
                    "migrate:int" to 42,
                    "migrate:double" to 1.5,
                    "migrate:decimal" to "100.50",
                    "migrate:config" to mapOf("nested" to mapOf("value" to 3)),
                    "migrate:list" to listOf("a", "b", "c"),
                    "migrate:local" to "local value"
                ),
                "not-a-uuid" to mapOf("migrate:int" to 9)
            )
        )
    )

    @Test
    @DisplayName("every key type lands in the target and the stray key is skipped")
    fun `key type lands target stray`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        migrateProfiles(
            source(),
            target,
            setOf(stringKey, boolKey, intKey, doubleKey, decimalKey, configKey, listKey, localKey)
        ) { }

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("hello", reader.read(alice, stringKey))
            assertEquals(true, reader.read(alice, boolKey))
            assertEquals(42, reader.read(alice, intKey))
            assertEquals(1.5, reader.read(alice, doubleKey))
            assertEquals("100.50", reader.read(alice, decimalKey)?.toPlainString())
            assertEquals(3, reader.read(alice, configKey)?.getInt("nested.value"))
            assertEquals(listOf("a", "b", "c"), reader.read(alice, listKey))
            assertEquals("local value", reader.read(alice, localKey))
            assertEquals(setOf(alice), reader.getSavedUUIDs())
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `val file = tempDatabase()`: The local migration passes only the locally-stored keys, because the rest belong to the
     *   configured handler and are already there.
     */
    @Test
    @DisplayName("only the requested keys are carried")
    fun `only requested keys carried`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        migrateProfiles(source(), target, setOf(localKey)) { }

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("local value", reader.read(alice, localKey))
            assertEquals(null, reader.read(alice, stringKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `val other = keyIn("other")`: Shares its profile with the keys that are carried, so it is only left behind for being in
     *   another namespace.
     */
    @Test
    @DisplayName("unregistered keys are carried for the namespaces that ask for it")
    fun `unregistered keys carried`() {
        val server = RedisServer.newRedisServer().start()
        val vaults = (1..250).map { keyIn(namespace = "asking", key = "list_$it") }
        val other = keyIn("other")

        try {
            fun redis() = RedisPersistentDataHandler(JedisPool(server.host, server.bindPort), "eco:", 4)

            val original = tempDatabase()
            val writer = SQLitePersistentDataHandler(original)
            vaults.forEachIndexed { index, key -> writer.write(alice, key, listOf("$index")) }
            writer.write(alice, other, listOf("other"))
            writer.shutdown()

            val fromSqlite = SQLitePersistentDataHandler(original)
            val intoRedis = redis()
            migrateProfiles(fromSqlite, intoRedis, emptySet(), setOf("asking")) { }
            fromSqlite.shutdown()
            intoRedis.shutdown()

            val file = tempDatabase()
            val outOfRedis = redis()
            val target = SQLitePersistentDataHandler(file)
            migrateProfiles(outOfRedis, target, emptySet(), setOf("asking")) { }
            outOfRedis.shutdown()
            target.shutdown()

            val reader = SQLitePersistentDataHandler(file)
            try {
                assertEquals(vaults.indices.map { listOf("$it") }, vaults.map { reader.read(alice, it) })
                assertEquals(emptyList<String>(), reader.read(alice, other))
            } finally {
                reader.shutdown()
            }
        } finally {
            server.stop()
        }
    }

    private fun keyIn(namespace: String, key: String = "list") = PersistentDataKey.unregistered(
        namespacedKeyOf(namespace = namespace, key = key),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )

    /**
     * Implementation notes:
     * - `val server = RedisServer.newRedisServer().start()`: Into redis from one handler and back out into another, so a type redis encodes
     *   differently from the SQL handlers would come back changed.
     */
    @Test
    @DisplayName("every key type survives a round trip through redis")
    fun `key type survives round trip`() {
        val server = RedisServer.newRedisServer().start()
        val keys = setOf(stringKey, boolKey, intKey, doubleKey, decimalKey, configKey, listKey, localKey)

        try {
            fun redis() = RedisPersistentDataHandler(JedisPool(server.host, server.bindPort), "eco:", 4)

            val intoRedis = redis()
            migrateProfiles(source(), intoRedis, keys) { }
            intoRedis.shutdown()

            val file = tempDatabase()
            val outOfRedis = redis()
            val target = SQLitePersistentDataHandler(file)
            migrateProfiles(outOfRedis, target, keys) { }
            outOfRedis.shutdown()
            target.shutdown()

            val reader = SQLitePersistentDataHandler(file)
            try {
                assertEquals("hello", reader.read(alice, stringKey))
                assertEquals(true, reader.read(alice, boolKey))
                assertEquals(42, reader.read(alice, intKey))
                assertEquals(1.5, reader.read(alice, doubleKey))
                assertEquals("100.50", reader.read(alice, decimalKey)?.toPlainString())
                assertEquals(3, reader.read(alice, configKey)?.getInt("nested.value"))
                assertEquals(listOf("a", "b", "c"), reader.read(alice, listKey))
                assertEquals("local value", reader.read(alice, localKey))
                assertEquals(setOf(alice), reader.getSavedUUIDs())
            } finally {
                reader.shutdown()
            }
        } finally {
            server.stop()
        }
    }
}
