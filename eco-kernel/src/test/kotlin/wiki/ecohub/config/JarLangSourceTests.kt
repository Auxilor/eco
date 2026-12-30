package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.lang.JarLangSource
import java.io.File
import java.nio.file.Path
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream

/**
 * Plugins ship their languages as lang/<name>.yml, and plugins built before languages existed
 * ship a single root lang.yml that has to keep working as english.
 */
class JarLangSourceTests {
    private fun jarIn(dir: Path, vararg entries: Pair<String, String>): File {
        val jar = File(dir.toFile(), "plugin.jar")
        jar.outputStream().use { fileOut ->
            JarOutputStream(fileOut).use { out ->
                for ((name, contents) in entries) {
                    out.putNextEntry(JarEntry(name))
                    out.write(contents.toByteArray(Charsets.UTF_8))
                    out.closeEntry()
                }
            }
        }
        return jar
    }

    @Test
    fun `lang folder gives languages`(@TempDir dir: Path) {
        val source = JarLangSource(jarIn(dir, "lang/english.yml" to "a: 1", "lang/spanish.yml" to "a: uno"))

        assertEquals(setOf("english", "spanish"), source.languages)
        assertEquals("a: uno", source.read("spanish")?.trim())
    }

    @Test
    fun `root lang yml is english`(@TempDir dir: Path) {
        val source = JarLangSource(jarIn(dir, "lang.yml" to "a: root"))

        assertEquals(setOf("english"), source.languages)
        assertEquals("a: root", source.read("english")?.trim())
    }

    @Test
    fun `lang english yml beats root`(@TempDir dir: Path) {
        val source = JarLangSource(jarIn(dir, "lang.yml" to "a: root", "lang/english.yml" to "a: folder"))

        assertEquals("a: folder", source.read("english")?.trim())
    }

    @Test
    fun `non yml and nested ignored`(@TempDir dir: Path) {
        val source = JarLangSource(
            jarIn(
                dir,
                "lang/english.yml" to "a: 1",
                "lang/README.txt" to "hi",
                "lang/old/spanish.yml" to "a: uno",
                "other.yml" to "a: 2"
            )
        )

        assertEquals(setOf("english"), source.languages)
    }

    @Test
    fun `unknown language reads null`(@TempDir dir: Path) {
        val source = JarLangSource(jarIn(dir, "lang/english.yml" to "a: 1"))

        assertNull(source.read("klingon"))
    }

    @Test
    fun `non jar gives none and warns`(@TempDir dir: Path) {
        val log = CapturingLogger()

        val source = JarLangSource.open(dir.toFile(), log.logger)

        assertEquals(emptySet<String>(), source.languages)
        assertTrue(log.warnings.isNotEmpty())
    }
}
