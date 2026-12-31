package wiki.ecohub.data.profile.migration

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.DataTypeSerializer
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.YamlPersistentDataHandler
import wiki.ecohub.data.storage.configOf
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.io.File
import java.nio.file.Files
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * The live migration runs against a server that is up: players are reading and writing the same
 * profiles it is carrying, so what it must never do is put an older value over a newer one.
 */
class LiveProfileMigrationTests {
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

    private val firstKey =
        PersistentDataKey(namespacedKeyOf(namespace = "live", key = "first"), PersistentDataKeyType.STRING, "")
    private val secondKey =
        PersistentDataKey(namespacedKeyOf(namespace = "live", key = "second"), PersistentDataKeyType.STRING, "")

    private val alice = UUID.randomUUID()
    private val bob = UUID.randomUUID()

    // Ordered so that a test can rely on which key is carried first.
    private val keys: MutableSet<PersistentDataKey<*>> = Collections.synchronizedSet(linkedSetOf<PersistentDataKey<*>>(firstKey, secondKey))

    private fun tempDatabase(): File =
        Files.createTempDirectory("eco-live-test").resolve("data.db").toFile()

    private fun source() = YamlPersistentDataHandler(sourceConfig())

    private fun sourceConfig() = configOf(
        "player" to mapOf(
            alice.toString() to mapOf(
                "live:first" to "alice first",
                "live:second" to "alice second"
            ),
            bob.toString() to mapOf(
                "live:first" to "bob first"
            )
        )
    )

    private fun migrationInto(
        target: PersistentDataHandler,
        source: PersistentDataHandler = source(),
        targetFor: (PersistentDataKey<*>) -> PersistentDataHandler = { target }
    ) = LiveProfileMigration(source, { keys }, targetFor, { })

    @Test
    @DisplayName("a profile the target holds nothing for is carried across")
    fun `profile target holds nothing`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        migrationInto(target).ensureMigrated(alice)

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("alice first", reader.read(alice, firstKey))
            assertEquals("alice second", reader.read(alice, secondKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `assertNull(reader.read(alice, secondKey))`: The rest of the profile is not carried either: the target holding a row for it means
     *   it migrated already, and everything since is the server's own writing.
     */
    @Test
    @DisplayName("a profile the target already holds is left alone")
    fun `profile target already holds`() {
        val file = tempDatabase()
        val existing = SQLitePersistentDataHandler(file)
        existing.write(alice, firstKey, "already here")
        existing.shutdown()

        val target = SQLitePersistentDataHandler(file)
        migrationInto(target).ensureMigrated(alice)
        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("already here", reader.read(alice, firstKey))
            assertNull(reader.read(alice, secondKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `val source = ScriptedSource(setOf(alice)) { key ->`: Stands in for the server writing to the profile mid-copy: while the first key is being
     *   read out of the source, the writer commits the second one to both stores.
     */
    @Test
    @DisplayName("a key written while the profile is being copied is not overwritten")
    fun `key written while profile`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        lateinit var migration: LiveProfileMigration

        val source = ScriptedSource(setOf(alice)) { key ->
            if (key == firstKey) {
                target.write(alice, secondKey, "written live")
                migration.noteWrite(alice, secondKey)
            }

            "alice ${key.key.key}"
        }

        migration = LiveProfileMigration(source, { keys }, { target }, { })
        migration.ensureMigrated(alice)

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("alice first", reader.read(alice, firstKey))
            assertEquals("written live", reader.read(alice, secondKey))
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("the sweep carries every profile and then reports itself complete")
    fun `sweep carries profile then`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val migration = migrationInto(target)
        assertEquals(false, migration.isComplete)

        migration.sweep()

        assertTrue(migration.isComplete)

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("alice first", reader.read(alice, firstKey))
            assertEquals("bob first", reader.read(bob, firstKey))
        } finally {
            reader.shutdown()
        }
    }

    @Test
    @DisplayName("a replacement waits for the value the copy is still writing")
    fun `replacement waits for copy`() {
        val target = SlowTarget()
        val migration = migrationInto(target)

        assertFalse(migration.replace(alice, firstKey, expected = null, value = "new"))
        assertTrue(migration.replace(alice, firstKey, expected = "alice first", value = "new"))

        target.shutdown()

        assertEquals("new", target.values[alice to firstKey])
        assertEquals("alice second", target.values[alice to secondKey])
    }

    @Test
    @DisplayName("verifying does not restore a value that was removed by a replacement")
    fun `verify leaves removed value`() {
        val target = SlowTarget()
        target.values[alice to firstKey] = "current"
        val migration = migrationInto(target)

        assertTrue(migration.replace(alice, firstKey, expected = "current", value = null))
        assertFalse(migration.replace(alice, secondKey, expected = "other", value = null))
        migration.sweep()
        migration.verify()
        target.shutdown()

        assertNull(target.values[alice to firstKey])
        assertEquals("alice second", target.values[alice to secondKey])
    }

    /** A target whose submitted writes take long enough to land for a replacement to get ahead of them. */
    private class SlowTarget : PersistentDataHandler("slow") {
        val values = ConcurrentHashMap<Pair<UUID, PersistentDataKey<*>>, String>()

        init {
            PersistentDataKeyType.STRING.registerSerializer(this, object : DataTypeSerializer<String> {
                override fun readAsync(uuid: UUID, key: PersistentDataKey<String>) = values[uuid to key]

                override fun writeAsync(uuid: UUID, key: PersistentDataKey<String>, value: String) {
                    Thread.sleep(100)
                    values[uuid to key] = value
                }
            })
        }

        override fun getSavedUUIDs() = values.keys.mapTo(mutableSetOf()) { it.first }

        override fun replace(uuid: UUID, key: PersistentDataKey<String>, expected: String?, value: String?): Boolean {
            if (values[uuid to key] != expected) {
                return false
            }

            if (value == null) values.remove(uuid to key) else values[uuid to key] = value
            return true
        }
    }

    /**
     * A source whose every answer is [answer], so a test can hook the moment a key is read.
     */
    private class ScriptedSource(
        private val uuids: Set<UUID>,
        answer: (PersistentDataKey<String>) -> String
    ) : PersistentDataHandler("scripted") {
        init {
            PersistentDataKeyType.STRING.registerSerializer(this, object : DataTypeSerializer<String> {
                override fun readAsync(uuid: UUID, key: PersistentDataKey<String>) = answer(key)

                override fun writeAsync(uuid: UUID, key: PersistentDataKey<String>, value: String) =
                    throw UnsupportedOperationException()
            })
        }

        override fun getSavedUUIDs() = uuids
    }

    /**
     * A source that answers with the same value every time and counts what was asked of it, so a
     * test can tell one copy from two.
     */
    private class CountingSource(private val uuids: Set<UUID>) : PersistentDataHandler("counting") {
        val reads = AtomicInteger()

        init {
            PersistentDataKeyType.STRING.registerSerializer(this, object : DataTypeSerializer<String> {
                /**
                 * Implementation notes:
                 * - `Thread.sleep(50)`: Slow enough that a second thread is inside ensureMigrated while the first is
                 *   still carrying keys, which is the case the per-profile lock exists for.
                 */
                override fun readAsync(uuid: UUID, key: PersistentDataKey<String>): String {
                    reads.incrementAndGet()

                    Thread.sleep(50)
                    return "from the source"
                }

                override fun writeAsync(uuid: UUID, key: PersistentDataKey<String>, value: String) =
                    throw UnsupportedOperationException()
            })
        }

        override fun getSavedUUIDs() = uuids
    }

    /**
     * Implementation notes:
     * - `assertEquals(keys.size, source.reads.get())`: One read per key, rather than one per key per thread.
     */
    @Test
    @DisplayName("two threads asking for the same profile copy it once")
    fun `two threads asking same`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val source = CountingSource(setOf(alice))
        val migration = LiveProfileMigration(source, { keys }, { target }, { })

        val start = CountDownLatch(1)
        val done = CountDownLatch(2)

        repeat(2) {
            Thread {
                start.await()
                migration.ensureMigrated(alice)
                done.countDown()
            }.start()
        }

        start.countDown()
        assertTrue(done.await(30, TimeUnit.SECONDS))

        target.shutdown()

        assertEquals(keys.size, source.reads.get())
    }

    /**
     * Implementation notes:
     * - `assertEquals(2, pauses.get())`: One for Alice, one for Bob.
     */
    @Test
    @DisplayName("the sweep pauses once for every profile it carries")
    fun `sweep pauses once profile`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val pauses = AtomicInteger()

        LiveProfileMigration(source(), { keys }, { target }, { }) { pauses.incrementAndGet() }
            .sweep()

        target.shutdown()

        assertEquals(2, pauses.get())
    }

    /**
     * Implementation notes:
     * - `migration.ensureMigrated(alice)`: A login reaching Alice before the sweep does.
     * - `assertEquals(1, pauses.get())`: Only Bob is left to carry, so the throttle is paid once rather than twice.
     */
    @Test
    @DisplayName("a profile already carried across costs the sweep no pause")
    fun `profile already carried across`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val pauses = AtomicInteger()

        val migration =
            LiveProfileMigration(source(), { keys }, { target }, { }) { pauses.incrementAndGet() }

        migration.ensureMigrated(alice)

        migration.sweep()

        target.shutdown()

        assertEquals(1, pauses.get())
    }

    /**
     * Implementation notes:
     * - `val seed = SQLitePersistentDataHandler(file)`: A migration that carried Alice across and then died, as a restart mid-sweep leaves it.
     *   Shut down rather than left running: writes are dispatched to the handler's executor, so
     *   this is what makes Alice readable by the sweep below rather than a race with it.
     * - `assertEquals(1, pauses.get())`: The resumed sweep only copies Bob: Alice costs a lookup, and a lookup is not worth
     *   throttling, or a server restarting near the end of a sweep would sleep through it again.
     */
    @Test
    @DisplayName("a profile the target already holds costs the sweep no pause")
    fun `profile already holds costs`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        LiveProfileMigration(source(), { keys }, { seed }, { }).ensureMigrated(alice)
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)
        val pauses = AtomicInteger()

        LiveProfileMigration(source(), { keys }, { target }, { }) { pauses.incrementAndGet() }
            .sweep()

        target.shutdown()

        assertEquals(1, pauses.get())
    }

    /**
     * Implementation notes:
     * - `assertEquals(0, pauses.get())`: The throttle exists to slow the background sweep, not the player waiting to join.
     */
    @Test
    @DisplayName("a login is never held up by the throttle")
    fun `login never held up by`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val pauses = AtomicInteger()

        LiveProfileMigration(source(), { keys }, { target }, { }) { pauses.incrementAndGet() }
            .ensureMigrated(alice)

        target.shutdown()

        assertEquals(0, pauses.get())
    }

    /**
     * Implementation notes:
     * - `val seed = SQLitePersistentDataHandler(file)`: A profile a previous boot died part-way through copying: the target holds the first key
     *   and nothing else, which is enough for the sweep to treat it as already carried. Written
     *   through a handler that is then shut down, which is what awaits the write.
     */
    @Test
    @DisplayName("verification carries across a key a half-finished copy left behind")
    fun `verification carries across`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        seed.write(alice, firstKey, "alice first")
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)

        val migration = LiveProfileMigration(source(), { keys }, { target }, { })

        migration.sweep()

        assertNull(target.read(alice, secondKey))

        assertEquals(1, migration.verify())

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("alice second", reader.read(alice, secondKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `migration.noteWrite(alice, secondKey)`: The server wrote this key while the migration ran, so what the target holds under it
     *   is hers now: a list she emptied looks exactly like a key the copy never reached.
     */
    @Test
    @DisplayName("verification leaves a key the server wrote to alone")
    fun `verification leaves key`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        seed.write(alice, firstKey, "alice first")
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)

        val migration = LiveProfileMigration(source(), { keys }, { target }, { })

        migration.sweep()

        migration.noteWrite(alice, secondKey)

        assertEquals(0, migration.verify())

        assertNull(target.read(alice, secondKey))

        target.shutdown()
    }

    /**
     * Implementation notes:
     * - `migration.noteWrite(alice, firstKey)`: A plugin that resets a key of every stored profile at startup writes to a half-copied
     *   profile before verification gets to it, and must not cost the profile its other keys.
     */
    @Test
    @DisplayName("verification carries the other keys of a profile the server wrote to")
    fun `verification repairs others`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        seed.write(alice, firstKey, "alice first")
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)

        val migration = LiveProfileMigration(source(), { keys }, { target }, { })

        migration.sweep()

        migration.noteWrite(alice, firstKey)

        assertEquals(1, migration.verify())

        target.shutdown()

        val reader = SQLitePersistentDataHandler(file)
        try {
            assertEquals("alice second", reader.read(alice, secondKey))
        } finally {
            reader.shutdown()
        }
    }

    /**
     * Implementation notes:
     * - `val seed = SQLitePersistentDataHandler(file)`: Alice is a profile the sweep skips, Bob one it carries. Written through a handler that
     *   is then shut down, which is what awaits the write.
     * - `assertTrue(reads.none { it.contains(bob.toString()) }, "Bob was read b...`: A profile this sweep carried was carried whole, so re-reading it is a pass over the
     *   entire playerbase, times every key on the server, to find nothing.
     */
    @Test
    @DisplayName("verification only reads the profiles the sweep skipped")
    fun `verification only reads`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        seed.write(alice, firstKey, "alice first")
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)
        val reads = mutableListOf<String>()
        val migration = LiveProfileMigration(
            YamlPersistentDataHandler(RecordingConfig(sourceConfig(), reads)),
            { keys },
            { target },
            { }
        )

        migration.sweep()

        reads.clear()

        migration.verify()

        assertTrue(reads.none { it.contains(bob.toString()) }, "Bob was read back: $reads")
        assertTrue(reads.any { it.contains(alice.toString()) }, "Alice was not verified")

        target.shutdown()
    }

    @Test
    @DisplayName("verification finds nothing to do after a clean sweep")
    fun `verification finds nothing do`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val migration = LiveProfileMigration(source(), { keys }, { target }, { })

        migration.sweep()

        assertEquals(0, migration.verify())

        target.shutdown()
    }

    /**
     * Implementation notes:
     * - `assertEquals`: Two keys, so the halfway mark is the only milestone crossed before the end. The pass
     *   is the longest part of a migration on a server with thousands of keys, and a console
     *   that says nothing for a quarter of an hour looks like a hang.
     */
    @Test
    @DisplayName("verification reports its progress as it goes")
    fun `verification reports progress`() {
        val file = tempDatabase()

        val seed = SQLitePersistentDataHandler(file)
        seed.write(alice, firstKey, "alice first")
        seed.shutdown()

        val target = SQLitePersistentDataHandler(file)

        val lines = mutableListOf<String>()
        val migration = LiveProfileMigration(source(), { keys }, { target }, { lines += it })

        migration.sweep()

        lines.clear()

        migration.verify()

        target.shutdown()

        assertEquals(
            listOf(
                "Checking 1 profiles the sweep skipped against 2 keys",
                "Checked 50% of keys (1/2)",
                "Finished checking the profiles the sweep skipped"
            ),
            lines
        )
    }

    /**
     * Implementation notes:
     * - `assertEquals(emptyList<String>(), lines)`: Nothing was skipped, so there is nothing to check and nothing to report.
     */
    @Test
    @DisplayName("verification with nothing to check says nothing")
    fun `verification nothing check`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val lines = mutableListOf<String>()
        val migration = LiveProfileMigration(source(), { keys }, { target }, { lines += it })

        migration.sweep()

        lines.clear()

        migration.verify()

        target.shutdown()

        assertEquals(emptyList<String>(), lines)
    }

    /**
     * Implementation notes:
     * - `assertEquals`: Two profiles, so the halfway mark is the only milestone crossed before the end.
     */
    @Test
    @DisplayName("the sweep reports its progress as it goes")
    fun `sweep reports progress as goes`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val lines = mutableListOf<String>()

        LiveProfileMigration(source(), { keys }, { target }, { lines += it }).sweep()

        target.shutdown()

        assertEquals(
            listOf("Migrated 50% of profiles (1/2)"),
            lines.filter { it.startsWith("Migrated ") }
        )
    }

    /**
     * Implementation notes:
     * - `assertTrue(lines.none { it.startsWith("Migrated ") })`: A one profile migration is 100% done the moment it starts working, and saying so twice
     *   over is noise: the finishing line covers it.
     */
    @Test
    @DisplayName("the last profile is left to the finishing line rather than reported as progress")
    fun `last profile left finishing`() {
        val file = tempDatabase()
        val target = SQLitePersistentDataHandler(file)

        val lines = mutableListOf<String>()

        val single = YamlPersistentDataHandler(
            configOf("player" to mapOf(alice.toString() to mapOf("live:first" to "alice first")))
        )

        LiveProfileMigration(single, { keys }, { target }, { lines += it }).sweep()

        target.shutdown()

        assertTrue(lines.none { it.startsWith("Migrated ") })
    }
}

/**
 * A config that remembers the paths read through it, so a test can see what was looked at.
 */
private class RecordingConfig(
    private val delegate: Config,
    private val reads: MutableList<String>
) : Config by delegate {
    override fun getStringOrNull(path: String): String? {
        reads.add(path)

        return delegate.getStringOrNull(path)
    }
}
