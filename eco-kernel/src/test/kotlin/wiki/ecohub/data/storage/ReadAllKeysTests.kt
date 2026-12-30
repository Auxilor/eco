package wiki.ecohub.data.storage

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID

/**
 * The base [PersistentDataHandler.readAllKeys] is the behavioural reference that every batched
 * override is written against, so its contract is pinned here rather than only being implied by
 * the overrides that have to match it.
 */
class ReadAllKeysTests {
    companion object {
        /**
         * Constructing a [PersistentDataKey] registers it through the eco singleton, which is
         * null outside a running server, so it has to be stubbed before any key is created.
         *
         * Implementation notes:
         * - `val eco = mockk<Eco>(relaxed = true)`: Relaxed: key registration is the only call this test provokes, and it has no
         *   bearing on what readAllKeys does with the values it is handed.
         */
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val eco = mockk<Eco>(relaxed = true)

            mockkObject(Eco)
            every { Eco.get() } returns eco
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val intKey = PersistentDataKey(
        namespacedKeyOf(namespace = "readallkeys", key = "int_key"),
        PersistentDataKeyType.INT,
        0
    )

    private val otherKey = PersistentDataKey(
        namespacedKeyOf(namespace = "readallkeys", key = "other_key"),
        PersistentDataKeyType.INT,
        0
    )

    private val listKey = PersistentDataKey(
        namespacedKeyOf(namespace = "readallkeys", key = "list_key"),
        PersistentDataKeyType.STRING_LIST,
        emptyList<String>()
    )

    private val alice: UUID = UUID.randomUUID()
    private val bob: UUID = UUID.randomUUID()

    /**
     * Reads from a fixed in-memory store, so the base implementation is exercised as written
     * rather than through a mock that would let it silently stop calling readAll.
     */
    private class FakeHandler(
        private val store: Map<PersistentDataKey<*>, Map<UUID, Any>>
    ) : PersistentDataHandler("fake") {
        var readAllCalls = 0
            private set

        override fun getSavedUUIDs(): MutableSet<UUID> =
            store.values.flatMapTo(mutableSetOf()) { it.keys }

        @Suppress("UNCHECKED_CAST")
        override fun <T : Any?> readAll(uuids: Set<UUID>, key: PersistentDataKey<T>): Map<UUID, T> {
            readAllCalls++

            val values = store[key] ?: return emptyMap()

            return values.filterKeys { it in uuids } as Map<UUID, T>
        }
    }

    private fun handler() = FakeHandler(mapOf(intKey to mapOf<UUID, Any>(alice to 5)))

    @Test
    @DisplayName("every requested key is present in the result")
    fun `requested key present result`() {
        val result = handler().readAllKeys(setOf(alice, bob), listOf(intKey, otherKey))

        assertEquals(setOf<PersistentDataKey<*>>(intKey, otherKey), result.keys)
    }

    @Test
    @DisplayName("a key stored for nobody maps to an empty map rather than null")
    fun `key stored nobody maps empty`() {
        val result = handler().readAllKeys(setOf(alice, bob), listOf(intKey, otherKey))

        assertTrue(result.getValue(otherKey).isEmpty())
    }

    @Test
    @DisplayName("uuids with no stored value are omitted rather than defaulted")
    fun `uuids no stored value omitted`() {
        val result = handler().readAllKeys(setOf(alice, bob), listOf(intKey))

        assertEquals(mapOf<UUID, Any>(alice to 5), result.getValue(intKey))
    }

    /**
     * Implementation notes:
     * - `assertEquals(stored, result.getValue(listKey))`: Whatever readAll decides -- including omitting absent uuids and dropping empty
     *   collections -- is what readAllKeys must report, so that a batched override and a
     *   per-key read can never disagree about what is stored.
     */
    @Test
    @DisplayName("values are passed through from readAll without being transformed")
    fun `values passed through from`() {
        val stored = mapOf<UUID, Any>(alice to listOf("a", "b"))
        val handler = FakeHandler(mapOf(listKey to stored))

        val result = handler.readAllKeys(setOf(alice), listOf(listKey))

        assertEquals(stored, result.getValue(listKey))
    }

    /**
     * Implementation notes:
     * - `(slice as MutableMap<UUID, Any>)[bob] = 9`: Copied rather than wrapped, so a caller mutating its slice cannot corrupt a handler
     *   that returned one of its own internal maps.
     */
    @Test
    @DisplayName("the returned maps are independent of the ones readAll produced")
    fun `returned maps independent ones`() {
        val handler = handler()

        val result = handler.readAllKeys(setOf(alice, bob), listOf(intKey))

        val slice: Any = result.getValue(intKey)
        @Suppress("UNCHECKED_CAST")
        (slice as MutableMap<UUID, Any>)[bob] = 9

        assertEquals(mapOf<UUID, Any>(alice to 5), handler.readAll(setOf(alice, bob), intKey))
    }

    @Test
    @DisplayName("the base implementation reads once per key")
    fun `base implementation reads once`() {
        val handler = handler()

        handler.readAllKeys(setOf(alice, bob), listOf(intKey, otherKey))

        assertEquals(2, handler.readAllCalls)
    }

    @Test
    @DisplayName("an empty key collection reads nothing")
    fun `empty key collection reads`() {
        val handler = handler()

        val result = handler.readAllKeys(setOf(alice, bob), emptyList())

        assertTrue(result.isEmpty())
        assertEquals(0, handler.readAllCalls)
    }
}
