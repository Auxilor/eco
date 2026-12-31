package wiki.ecohub.data.storage

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.NamespacedKey
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID

/**
 * The yaml handler is now a migration source only, and getSavedUUIDs is the first call every
 * migration makes -- so a single hand-edited key under `player` must not be able to fail the
 * migration with the server locked.
 */
class YamlPersistentDataHandlerTests {
    companion object {
        /**
         * Implementation notes:
         * - `every { eco.createNamespacedKey(any(), any()) } answers`: The stored path of a value is built from the key's string form, so a mocked key
         *   would read from a path no fixture can be written against.
         */
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val eco = mockk<Eco>(relaxed = true)

            every { eco.createNamespacedKey(any(), any()) } answers {
                NamespacedKey(firstArg<String>(), secondArg<String>())
            }

            mockkObject(Eco)
            every { Eco.get() } returns eco
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val intKey = PersistentDataKey(namespacedKeyOf(namespace = "yaml", key = "int"), PersistentDataKeyType.INT, 0)

    private val alice = UUID.randomUUID()
    private val bob = UUID.randomUUID()

    private fun handlerOf(vararg profiles: Pair<String, Map<String, Any>>) =
        YamlPersistentDataHandler(configOf("player" to mapOf(*profiles)))

    @Test
    @DisplayName("saved uuids are read from the player section")
    fun `saved uuids read from player`() {
        val handler = handlerOf(
            alice.toString() to mapOf("yaml:int" to 1),
            bob.toString() to mapOf("yaml:int" to 2)
        )

        assertEquals(setOf(alice, bob), handler.getSavedUUIDs())
    }

    @Test
    @DisplayName("an unparseable key is skipped rather than throwing")
    fun `unparseable key skipped rather`() {
        val handler = handlerOf(
            alice.toString() to mapOf("yaml:int" to 1),
            "not-a-uuid" to mapOf("yaml:int" to 2)
        )

        assertEquals(setOf(alice), handler.getSavedUUIDs())
    }

    @Test
    @DisplayName("an absent player section reports no uuids")
    fun `absent player section reports`() {
        val handler = YamlPersistentDataHandler(configOf())

        assertEquals(emptySet<UUID>(), handler.getSavedUUIDs())
    }

    @Test
    fun `values are still readable`() {
        val handler = handlerOf(alice.toString() to mapOf("yaml:int" to 7))

        assertEquals(7, handler.read(alice, intKey))
    }

    @Test
    fun `writing throws`() {
        val handler = handlerOf(alice.toString() to mapOf("yaml:int" to 7))
        val serializer = intKey.type.getSerializer(handler)

        assertThrows<UnsupportedOperationException> {
            serializer.writeAsync(alice, intKey, 8)
        }
    }

    @Test
    fun `unreadable keys are found`() {
        val dottedKey = PersistentDataKey(namespacedKeyOf(namespace = "yaml", key = "a.b"), PersistentDataKeyType.INT, 0)
        val handler = handlerOf(
            alice.toString() to mapOf("yaml:int" to 1, "yaml:list_1" to listOf("a"), "yaml:a" to mapOf("b" to 1)),
            bob.toString() to mapOf("yaml:list_2" to listOf("b"), "other:list" to listOf("c"))
        )

        assertEquals(setOf("yaml:list_1", "yaml:list_2"), handler.getUnreadableKeys(setOf("yaml"), setOf(intKey, dottedKey)))
        assertEquals(emptySet<String>(), handler.getUnreadableKeys(emptySet(), setOf(intKey)))
    }

    @Test
    fun `the handler does not autosave`() {
        assertFalse(handlerOf().shouldAutosave())
    }
}
