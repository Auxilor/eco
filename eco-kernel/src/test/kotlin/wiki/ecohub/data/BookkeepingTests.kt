package wiki.ecohub.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.data.storage.sql.DatabaseBookkeeping
import wiki.ecohub.data.storage.sql.SQLiteDBConnection
import java.nio.file.Files

/**
 * The store that replaced data.yml. Both implementations answer the same questions, so both are
 * held to the same tests: the memory one is what the rest of the suite uses, and the sqlite one is
 * what a server actually runs.
 */
class BookkeepingTests {
    private fun stores(): List<Bookkeeping> {
        val file = Files.createTempDirectory("eco-bookkeeping").resolve("data.db").toFile()

        return listOf(
            MemoryBookkeeping(),
            DatabaseBookkeeping(SQLiteDBConnection(file))
        )
    }

    private fun eachStore(check: (Bookkeeping) -> Unit) = stores().forEach(check)

    @Test
    @DisplayName("a key that was never written reads as absent")
    fun `key was never written reads as`() = eachStore { element ->
        assertNull(element.get("previous-handler"))
        assertFalse(element.getBool("legacy-data-migrated"))
        assertTrue(element.getList("backfilled-keys").isEmpty())
        assertFalse(element.has("previous-handler"))
    }

    @Test
    fun `a value round trips`() = eachStore { element ->
        element.set(key = "previous-handler", value = "sqlite")

        assertEquals("sqlite", element.get("previous-handler"))
        assertTrue(element.has("previous-handler"))
    }

    @Test
    fun `a flag round trips`() = eachStore { element ->
        element.setBool("legacy-data-migrated", true)

        assertTrue(element.getBool("legacy-data-migrated"))
    }

    @Test
    fun `a list round trips in order`() = eachStore { element ->
        element.setList("backfilled-keys", listOf("c:one", "a:two", "b:three"))

        assertEquals(listOf("c:one", "a:two", "b:three"), element.getList("backfilled-keys"))
    }

    @Test
    @DisplayName("writing a shorter list drops what it replaced")
    fun `writing shorter list drops`() = eachStore { element ->
        element.setList("backfilled-keys", listOf("one", "two", "three"))
        element.setList("backfilled-keys", listOf("one"))

        assertEquals(listOf("one"), element.getList("backfilled-keys"))
    }

    @Test
    fun `a null value removes the key`() = eachStore { element ->
        element.set(key = "previous-handler", value = "sqlite")
        element.set("previous-handler", null)

        assertNull(element.get("previous-handler"))
    }

    @Test
    @DisplayName("keys are found by prefix, and only by their own")
    fun `keys found by prefix, only by`() = eachStore { store ->
        store.setList("datapacks/ecoenchants", listOf("a"))
        store.setList("datapacks/ecoitems", listOf("b"))
        store.set(key = "previous-handler", value = "sqlite")

        assertEquals(
            setOf("datapacks/ecoenchants", "datapacks/ecoitems"),
            store.keysStartingWith("datapacks/")
        )
    }

    @Test
    @DisplayName("a prefix holding a wildcard matches literally")
    fun `prefix holding wildcard`() = eachStore { element ->
        element.set(key = "data_one", value = "a")
        element.set(key = "dataXone", value = "b")

        assertEquals(setOf("data_one"), element.keysStartingWith("data_"))
    }
}
