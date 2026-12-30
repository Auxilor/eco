package wiki.ecohub.modules.datapack.publish

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.data.Bookkeeping
import wiki.ecohub.data.MemoryBookkeeping
import wiki.ecohub.data.storage.sql.DatabaseBookkeeping
import wiki.ecohub.data.storage.sql.SQLiteDBConnection
import java.nio.file.Files

/**
 * The datapack ledger, held to the same tests in both bookkeeping stores.
 */
class BookkeepingLedgerStorageTests {
    private fun stores(): List<Bookkeeping> {
        val file = Files.createTempDirectory("eco-bookkeeping").resolve("data.db").toFile()

        return listOf(
            MemoryBookkeeping(),
            DatabaseBookkeeping(SQLiteDBConnection(file))
        )
    }

    private fun eachStore(check: (Bookkeeping) -> Unit) = stores().forEach(check)

    @Test
    fun `ledger round trips`() = eachStore { store ->
        val storage = BookkeepingLedgerStorage(store)

        storage.write(mapOf("ecoenchants" to setOf("worldgen/biome|eco:test")))

        assertEquals(mapOf("ecoenchants" to setOf("worldgen/biome|eco:test")), storage.read())
    }

    @Test
    fun `dropped plugin is not read`() = eachStore { store ->
        val storage = BookkeepingLedgerStorage(store)

        storage.write(mapOf("ecoenchants" to setOf("a"), "ecoitems" to setOf("b")))
        storage.write(mapOf("ecoitems" to setOf("b")))

        assertEquals(mapOf("ecoitems" to setOf("b")), storage.read())
    }

    @Test
    fun `an empty ledger reads as empty`() = eachStore {
        assertTrue(BookkeepingLedgerStorage(it).read().isEmpty())
    }
}
