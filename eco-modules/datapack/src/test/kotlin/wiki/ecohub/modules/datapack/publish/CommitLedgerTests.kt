package wiki.ecohub.modules.datapack.publish

import org.bukkit.NamespacedKey
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.datapack.handle.DatapackEntry

internal class CommitLedgerTests {
    private fun entry(registry: String, key: String) =
        DatapackEntry(registry, NamespacedKey("test", key), "{}".toByteArray(), true)

    @Test
    @DisplayName("bootstrap entries are committed")
    fun `bootstrap entries committed`() {
        val ledger = CommitLedger(MemoryLedgerStorage())

        ledger.commit("myplugin", listOf(entry(registry = "worldgen/biome", key = "swamp")))

        Assertions.assertEquals(setOf("worldgen/biome|test:swamp"), ledger.committed("myplugin"))
    }

    @Test
    @DisplayName("reloadable entries are never committed")
    fun `reloadable entries never`() {
        val ledger = CommitLedger(MemoryLedgerStorage())

        ledger.commit("myplugin", listOf(entry(registry = "recipe", key = "thing"), entry(registry = "tags/block", key = "thing")))

        Assertions.assertTrue(ledger.committed("myplugin").isEmpty())
    }

    @Test
    @DisplayName("committing is cumulative and deduplicated")
    fun `committing cumulative`() {
        val ledger = CommitLedger(MemoryLedgerStorage())

        ledger.commit("myplugin", listOf(entry(registry = "damage_type", key = "a")))
        ledger.commit("myplugin", listOf(entry(registry = "damage_type", key = "a"), entry(registry = "damage_type", key = "b")))

        Assertions.assertEquals(
            setOf("damage_type|test:a", "damage_type|test:b"),
            ledger.committed("myplugin")
        )
    }

    @Test
    @DisplayName("releasing tokens forgets only those entries")
    fun `releasing tokens forgets only`() {
        val ledger = CommitLedger(MemoryLedgerStorage())
        val kept = entry(registry = "dimension", key = "void")
        val dropped = entry(registry = "dimension", key = "old")

        ledger.commit("myplugin", listOf(kept, dropped))
        ledger.releaseTokens("myplugin", listOf(CommitLedger.token(dropped)))

        Assertions.assertEquals(setOf("dimension|test:void"), ledger.committed("myplugin"))
    }

    @Test
    @DisplayName("releasing every token clears the plugin")
    fun `releasing token clears plugin`() {
        val ledger = CommitLedger(MemoryLedgerStorage())
        val committed = entry(registry = "dimension", key = "void")

        ledger.commit("myplugin", listOf(committed))
        ledger.releaseTokens("myplugin", listOf(CommitLedger.token(committed)))

        Assertions.assertTrue(ledger.committed("myplugin").isEmpty())
    }

    @Test
    fun `plugins are tracked separately`() {
        val ledger = CommitLedger(MemoryLedgerStorage())

        ledger.commit("a", listOf(entry(registry = "dimension", key = "one")))
        ledger.commit("b", listOf(entry(registry = "dimension", key = "two")))

        Assertions.assertEquals(setOf("dimension|test:one"), ledger.committed("a"))
        Assertions.assertEquals(setOf("dimension|test:two"), ledger.committed("b"))
    }

    @Test
    fun `release forgets a plugin`() {
        val ledger = CommitLedger(MemoryLedgerStorage())

        ledger.commit("myplugin", listOf(entry(registry = "dimension", key = "void")))
        ledger.release("myplugin")

        Assertions.assertTrue(ledger.committed("myplugin").isEmpty())
    }

    @Test
    @DisplayName("the token ignores the file extension")
    fun `token ignores file extension`() {
        val json = DatapackEntry("worldgen/biome", NamespacedKey("test", "a"), "{}".toByteArray(), true)
        val binary = DatapackEntry("worldgen/biome", NamespacedKey("test", "a"), byteArrayOf(1), false)

        Assertions.assertEquals(CommitLedger.token(json), CommitLedger.token(binary))
    }
}
