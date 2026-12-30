package wiki.ecohub.modules.datapack.registry

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

internal class DatapackLocationsTests {
    @TempDir
    lateinit var root: File

    private fun properties(content: String) = File(root, "server.properties").apply { writeText(content) }

    /**
     * Implementation notes:
     * - `Assertions.assertEquals("survival", DatapackLocations.levelName(proper...`: Not Bukkit#getWorlds()[0], which is wrong when the first world's folder is
     *   dimension-nested.
     */
    @Test
    @DisplayName("the level name comes from server properties")
    fun `level name comes from server`() {
        Assertions.assertEquals("survival", DatapackLocations.levelName(properties("level-name=survival\n")))
    }

    @Test
    @DisplayName("a missing server properties falls back to world")
    fun `missing server properties`() {
        Assertions.assertEquals("world", DatapackLocations.levelName(File(root, "nope.properties")))
    }

    @Test
    @DisplayName("a blank level name falls back to world")
    fun `blank level name falls back`() {
        Assertions.assertEquals("world", DatapackLocations.levelName(properties("level-name=\n")))
    }

    @Test
    @DisplayName("comments and other keys are ignored")
    fun `comments other keys ignored`() {
        val file = properties("#comment\nmotd=hello\nlevel-name=my_world\nonline-mode=true\n")

        Assertions.assertEquals("my_world", DatapackLocations.levelName(file))
    }

    @Test
    @DisplayName("the datapacks directory sits inside the level folder")
    fun `datapacks directory sits`() {
        val container = File(root, "container")

        Assertions.assertEquals(
            File(File(container, "survival"), "datapacks"),
            DatapackLocations.datapacksDir(worldContainer = container, serverProperties = properties("level-name=survival\n"))
        )
    }

    @Test
    @DisplayName("pack names are prefixed and lowercased")
    fun `pack names prefixed lowercased`() {
        Assertions.assertEquals("eco_ecoitems", DatapackLocations.packName("EcoItems"))
    }
}
