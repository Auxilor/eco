package wiki.ecohub.data.profile.migration

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.YamlPersistentDataHandler
import wiki.ecohub.data.storage.configOf
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.io.File
import java.nio.file.Files
import java.util.UUID

/**
 * The migration only carries the keys that exist when it runs, so data.yml keeps data for keys
 * registered later. The backfill is what eventually carries those, and it runs on a live server -
 * so it must never overwrite a value the server has since stored.
 */
class ProfileBackfillTests {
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

    private val lateKey =
        PersistentDataKey(namespacedKeyOf(namespace = "backfill", key = "late"), PersistentDataKeyType.STRING, "")
    private val carriedKey =
        PersistentDataKey(namespacedKeyOf(namespace = "backfill", key = "carried"), PersistentDataKeyType.INT, 0)
    private val unstoredKey =
        PersistentDataKey(namespacedKeyOf(namespace = "backfill", key = "unstored"), PersistentDataKeyType.STRING, "")

    private val alice = UUID.randomUUID()
    private val bob = UUID.randomUUID()

    private fun tempDatabase(): File =
        Files.createTempDirectory("eco-backfill-test").resolve("data.db").toFile()

    private fun source() = YamlPersistentDataHandler(
        configOf(
            "player" to mapOf(
                alice.toString() to mapOf(
                    "backfill:late" to "from data.yml",
                    "backfill:carried" to 1
                ),
                bob.toString() to mapOf(
                    "backfill:late" to "bob from data.yml"
                )
            )
        )
    )

    @Test
    @DisplayName("a key the migration never carried is backfilled")
    fun `key migration never carried`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val written = backfillProfiles(source(), target, setOf(lateKey), { })

        target.shutdown()

        assertEquals(2, written)

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("from data.yml", reader.read(alice, lateKey))
            assertEquals("bob from data.yml", reader.read(bob, lateKey))
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("a profile that already has a value keeps it")
    fun `profile already has value`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)
        target.write(alice, carriedKey, 99)
        target.shutdown()

        val second = SQLitePersistentDataHandler(file)
        val written = backfillProfiles(source(), second, setOf(carriedKey), { })
        second.shutdown()

        assertEquals(0, written)

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals(99, reader.read(alice, carriedKey))
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("a key with nothing stored in the source writes nothing")
    fun `key nothing stored source`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val written = backfillProfiles(source(), target, setOf(unstoredKey), { })

        target.shutdown()

        assertEquals(0, written)

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals(null, reader.read(alice, unstoredKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `val written = backfillProfiles`: One profile per chunk, so the pass is split rather than held in one map.
     * - `target.shutdown()`: Read back through a second handler: writes are dispatched to the handler's executor,
     *   and shutting it down is what awaits them.
     */
    @Test
    @DisplayName("a backfill smaller than the playerbase carries every profile")
    fun `backfill smaller than`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val written = backfillProfiles(
            source(),
            target,
            setOf(lateKey),
            { },
            chunkSize = 1
        )

        assertEquals(2, written)

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("from data.yml", reader.read(alice, lateKey))
            assertEquals("bob from data.yml", reader.read(bob, lateKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `backfillProfiles`: One profile per chunk, so a key that did have data would pause between them.
     * - `assertEquals(0, pauses)`: Nothing was read from the database, so there is nothing to throttle. A server with
     *   thousands of registered keys and data.yml values for a handful of them would otherwise
     *   spend the whole backfill asleep.
     */
    @Test
    @DisplayName("a key the source holds nothing for is never throttled")
    fun `key source holds nothing never`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        var pauses = 0

        backfillProfiles(
            source(),
            target,
            setOf(unstoredKey),
            { },
            chunkSize = 1,
            pause = { pauses++ }
        )

        target.shutdown()

        assertEquals(0, pauses)
    }

    /**
     * Implementation notes:
     * - `assertEquals(1, pauses)`: Two profiles, one chunk each, and no pause after the last one.
     */
    @Test
    @DisplayName("a key with data is throttled between chunks")
    fun `key data throttled between`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        var pauses = 0

        backfillProfiles(
            source(),
            target,
            setOf(lateKey),
            { },
            chunkSize = 1,
            pause = { pauses++ }
        )

        target.shutdown()

        assertEquals(1, pauses)
    }
}
