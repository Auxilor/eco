package wiki.ecohub.config

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.file.EcoUpdatableConfig
import wiki.ecohub.core.plugin.PluginLike
import java.io.File
import java.nio.file.Path

class UpdatableConfigCommentTests {
    private fun pluginIn(dir: Path): PluginLike = mockk<PluginLike>(relaxed = true).also {
        every { it.getDataFolder() } returns dir.toFile()
    }

    private fun update(dir: Path, contents: String, removeUnused: Boolean = false): Pair<String, EcoUpdatableConfig> {
        val file = File(dir.toFile(), "updatable.yml")
        file.writeText(contents)

        val config = EcoUpdatableConfig(
            ConfigType.YAML,
            "updatable",
            pluginIn(dir),
            "",
            UpdatableConfigCommentTests::class.java,
            removeUnused,
            false
        )

        return file.readText() to config
    }

    @Test
    fun `added keys keep comments`(@TempDir dir: Path) {
        val (text, config) = update(
            dir,
            """
                # Header.

                # My own note.
                b: 5

                section:
                  first: false # Changed.
            """.trimIndent() + "\n"
        )

        assertEquals(
            """
                # Header.

                # About a.
                a: 1

                # My own note.
                b: 5

                section:
                  first: false # Changed.
                  # About second.
                  second: false
            """.trimIndent() + "\n",
            text
        )
        assertEquals(1, config.getInt("a"))
        assertEquals(false, config.getBool("section.second"))
    }

    @Test
    fun `unused keys can be removed`(@TempDir dir: Path) {
        val (text, _) = update(
            dir,
            """
                # About a.
                a: 1
                # Old.
                old: true
                section:
                  first: true
                  second: false
                b: 2
            """.trimIndent() + "\n",
            removeUnused = true
        )

        assertEquals(
            """
                # About a.
                a: 1
                section:
                  first: true
                  second: false
                b: 2
            """.trimIndent() + "\n",
            text
        )
    }

    @Test
    fun `current file is not touched`(@TempDir dir: Path) {
        val contents = "# Mine.\na: 1\nsection:\n  first: true\n  second: false\nb:   2\n"

        assertEquals(contents, update(dir, contents).first)
    }
}
