package wiki.ecohub.modules.datapack.handle

import org.bukkit.NamespacedKey
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.modules.datapack.publish.CommitLedger
import wiki.ecohub.modules.datapack.publish.JsonCanonicaliser
import wiki.ecohub.modules.datapack.publish.MemoryLedgerStorage
import wiki.ecohub.modules.datapack.publish.RestartCoordinator
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Consumer
import java.util.logging.Level
import java.util.logging.Logger
import wiki.ecohub.modules.datapack.validation.DatapackValidator
import wiki.ecohub.modules.datapack.validation.PackFormat

internal class EcoDatapackHandleTests {
    @TempDir
    lateinit var root: File

    private lateinit var ledger: CommitLedger
    private lateinit var coordinator: RestartCoordinator
    private lateinit var handle: EcoDatapackHandle
    private val published = CopyOnWriteArrayList<List<DatapackEntry>>()

    private fun packDir() = File(File(root, "datapacks"), "eco_testplugin")

    private fun silentLogger() = Logger.getAnonymousLogger().apply {
        useParentHandlers = false
        level = Level.OFF
    }

    private fun handleFor(coordinator: RestartCoordinator, onPublished: (List<DatapackEntry>) -> Unit) =
        EcoDatapackHandle(
            pluginId = "testplugin",
            displayName = "TestPlugin",
            packDir = packDir(),
            validator = DatapackValidator(null),
            ledger = ledger,
            restartCoordinator = coordinator,
            logger = silentLogger(),
            packFormat = { PackFormat(major = 94, minor = 1) },
            onPublished = onPublished
        )

    @BeforeEach
    fun setUp() {
        ledger = CommitLedger(MemoryLedgerStorage())
        coordinator = RestartCoordinator(silentLogger())
        published.clear()
        handle = handleFor(coordinator) { published.add(it) }
    }

    private fun apply(builder: (DatapackDraft) -> Unit) = handle.apply(Consumer(builder))

    @Test
    @DisplayName("reloadable content is ready without a restart")
    fun `reloadable content ready`() {
        val result = apply {
            it.put("recipe", NamespacedKey("test", "thing"), """{"type":"minecraft:crafting_shapeless"}""")
        }

        Assertions.assertEquals(InstallResult.Status.READY, result.status)
        Assertions.assertFalse(result.restartRequired())
        Assertions.assertFalse(handle.restartPending())
        Assertions.assertTrue(File(packDir(), "data/test/recipe/thing.json").isFile)
        Assertions.assertTrue(File(packDir(), "pack.mcmeta").isFile)
    }

    @Test
    @DisplayName("bootstrap content requires a restart")
    fun `bootstrap content requires`() {
        val result = apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""") }

        Assertions.assertEquals(InstallResult.Status.RESTART_REQUIRED, result.status)
        Assertions.assertTrue(result.restartRequired())
        Assertions.assertTrue(handle.restartPending())
        Assertions.assertTrue(coordinator.restartPending)
    }

    /**
     * Implementation notes:
     * - `val second = apply`: Same content, different whitespace and key order: the consumer should not have to care.
     */
    @Test
    @DisplayName("identical content on a second run is unchanged")
    fun `identical content second run`() {
        apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1, "b": 2}""") }

        val second = apply {
            it.put("worldgen/biome", NamespacedKey("test", "swamp"), "{\n  \"b\":2,\n \"a\": 1}")
        }

        Assertions.assertEquals(InstallResult.Status.UNCHANGED, second.status)
        Assertions.assertFalse(second.changed())
    }

    /**
     * Implementation notes:
     * - `val nextBoot = RestartCoordinator(silentLogger())`: Simulates the next boot: the pack is already on disk, so it is already live and the
     *   operator must not be told to restart again.
     */
    @Test
    @DisplayName("an unchanged republish does not re-arm the restart prompt")
    fun `unchanged republish does not`() {
        apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""") }

        val nextBoot = RestartCoordinator(silentLogger())
        val result = handleFor(nextBoot) { }
            .apply(Consumer { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""") })

        Assertions.assertEquals(InstallResult.Status.UNCHANGED, result.status)
        Assertions.assertFalse(nextBoot.restartPending)
    }

    @Test
    @DisplayName("invalid content is refused and nothing is written")
    fun `invalid content refused`() {
        apply { it.put("worldgen/biome", NamespacedKey("test", "good"), """{"a": 1}""") }

        val result = apply { value ->
            value.put("worldgen/biome", NamespacedKey("test", "good"), """{"a": 2}""")
            value.put("worldgen/biome", NamespacedKey("test", "bad"), "{not json")
        }

        Assertions.assertEquals(InstallResult.Status.FAILED, result.status)
        Assertions.assertFalse(result.succeeded())
        Assertions.assertTrue(result.messages.isNotEmpty())

        val live = JsonCanonicaliser.parseStrict(
            File(packDir(), "data/test/worldgen/biome/good.json").readText()
        ).asJsonObject

        Assertions.assertEquals(1, live.get("a").asInt, "The live pack must be untouched")
        Assertions.assertFalse(File(packDir(), "data/test/worldgen/biome/bad.json").exists())
    }

    @Test
    fun `duplicate entries are refused`() {
        val result = apply { value ->
            value.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""")
            value.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 2}""")
        }

        Assertions.assertEquals(InstallResult.Status.FAILED, result.status)
        Assertions.assertTrue(result.messages.any { it.contains("duplicate") })
    }

    @Test
    @DisplayName("the pack is rebuilt in full, so dropped entries disappear")
    fun `pack rebuilt full, so dropped`() {
        apply { value ->
            value.put("recipe", NamespacedKey("test", "a"), "{}")
            value.put("recipe", NamespacedKey("test", "b"), "{}")
        }

        apply { it.put("recipe", NamespacedKey("test", "a"), "{}") }

        Assertions.assertFalse(File(packDir(), "data/test/recipe/b.json").exists())
    }

    @Test
    @DisplayName("removal proceeds once an entry is committed, and clears the ledger")
    fun `removal proceeds once entry`() {
        apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""") }
        ledger.commit("testplugin", published.last())

        val result = handle.remove()

        Assertions.assertTrue(result.succeeded())
        Assertions.assertFalse(packDir().exists())
        Assertions.assertTrue(ledger.committed("testplugin").isEmpty())
    }

    /**
     * Implementation notes:
     * - `apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"...`: The path an admin actually takes: a feature toggled off, so the contributor emits less.
     */
    @Test
    @DisplayName("a rebuild that drops a committed entry stops tracking it")
    fun `rebuild drops committed entry`() {
        apply { value ->
            value.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""")
            value.put("worldgen/biome", NamespacedKey("test", "marsh"), """{"a": 1}""")
        }
        ledger.commit("testplugin", published.last())

        apply { it.put("worldgen/biome", NamespacedKey("test", "swamp"), """{"a": 1}""") }

        Assertions.assertFalse(File(packDir(), "data/test/worldgen/biome/marsh.json").exists())
        Assertions.assertEquals(setOf("worldgen/biome|test:swamp"), ledger.committed("testplugin"))
    }

    @Test
    @DisplayName("reloadable content can always be removed")
    fun `reloadable content can always`() {
        apply { it.put("recipe", NamespacedKey("test", "a"), "{}") }
        ledger.commit("testplugin", published.last())

        Assertions.assertTrue(handle.remove().succeeded())
        Assertions.assertFalse(packDir().exists())
    }

    @Test
    @DisplayName("the pack description names the plugin")
    fun `pack description names plugin`() {
        apply { it.put("recipe", NamespacedKey("test", "a"), "{}") }

        val mcmeta = JsonCanonicaliser.parseStrict(File(packDir(), "pack.mcmeta").readText()).asJsonObject

        Assertions.assertEquals(
            "TestPlugin (eco)",
            mcmeta.getAsJsonObject("pack").get("description").asString
        )
    }
}
