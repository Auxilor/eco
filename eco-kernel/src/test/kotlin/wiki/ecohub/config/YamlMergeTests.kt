package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.File

private val TOP_LEVEL_KEY = Regex("[A-Za-z0-9_-]+:.*")

class YamlMergeTests {
    @Test
    fun `missing keys keep their place`() {
        val existing = """
            # Header.

            # About a.
            a: 1 # inline

            # About c.
            c: 3
        """.trimIndent() + "\n"

        val defaults = """
            # Header.

            # About a.
            a: 1

            # About b.
            b: 2

            # About c.
            c: 3

            # About d.
            d: 4
        """.trimIndent() + "\n"

        assertEquals(
            """
                # Header.

                # About a.
                a: 1 # inline

                # About b.
                b: 2

                # About c.
                c: 3

                # About d.
                d: 4
            """.trimIndent() + "\n",
            YamlMerge.merge(existing, defaults)
        )
    }

    @Test
    fun `nested keys match indentation`() {
        val existing = """
            section:
                first: true
                list:
                    - one
            other: x
        """.trimIndent() + "\n"

        val defaults = """
            section:
              first: true
              list:
              - one
              # About second.
              second:
                deep: 1
            other: x
        """.trimIndent() + "\n"

        assertEquals(
            """
                section:
                    first: true
                    list:
                        - one
                    # About second.
                    second:
                      deep: 1
                other: x
            """.trimIndent() + "\n",
            YamlMerge.merge(existing, defaults)
        )
    }

    @Test
    fun `existing order is kept`() {
        val existing = "b: changed\na: 'quoted'\n"
        val defaults = "a: 1\nb: 2\nc: 3\n"

        assertEquals("b: changed\nc: 3\na: 'quoted'\n", YamlMerge.merge(existing, defaults))
    }

    @Test
    fun `block scalars are copied whole`() {
        val existing = "a: 1\nc: 3\n"
        val defaults = "a: 1\nb: |\n  line one\n  line two\n\nc: 3\n"

        assertEquals("a: 1\nb: |\n  line one\n  line two\nc: 3\n", YamlMerge.merge(existing, defaults))
    }

    @Test
    fun `disallowed keys are not added`() {
        assertEquals("a: 1\n", YamlMerge.merge(existing = "a: 1\n", defaults = "a: 1\nb: 2\n", add = { it != "b" }))
    }

    @Test
    fun `unused keys lose comments too`() {
        val existing = "a: 1\n# About old.\nold:\n  x: 1\nb: 2\n"

        assertEquals("a: 1\nb: 2\n", YamlMerge.merge(existing, "a: 1\nb: 2\n", remove = { true }))
    }

    @Test
    fun `complete text is unchanged`() {
        val existing = "# Comment.\na:   1\n"

        assertEquals(existing, YamlMerge.merge(existing, "a: 1\n"))
    }

    @Test
    fun `empty file takes defaults`() {
        assertEquals("a: 1\n", YamlMerge.merge(existing = "", defaults = "a: 1\n"))
    }

    @Test
    fun `flow mapping is refused`() {
        assertThrows<IllegalArgumentException> { YamlMerge.merge(existing = "a: {}\n", defaults = "a:\n  b: 1\n") }
    }

    @Test
    fun `eco config keys round trip`() = assertRoundTrips("config.yml")

    @Test
    fun `english lang keys round trip`() = assertRoundTrips("lang/english.yml")

    /**
     * Take each top level key out of a shipped file, with its comments, and check merging the
     * shipped file back in restores both the values and the text.
     */
    private fun assertRoundTrips(resource: String) {
        val text = File("../eco-plugin/src/main/resources/$resource").readText()
        val lines = text.split("\n")
        val keyLines = lines.indices.filter { lines[it].matches(TOP_LEVEL_KEY) }

        for ((index, keyLine) in keyLines.withIndex()) {
            val start = (keyLine downTo 1).takeWhile { lines[it - 1].trimStart().startsWith("#") }.lastOrNull()?.minus(1) ?: keyLine
            val end = keyLines.getOrNull(index + 1)?.let { next ->
                (next downTo 1).takeWhile { lines[it - 1].trimStart().startsWith("#") }.lastOrNull()?.minus(1) ?: next
            } ?: lines.size

            if (start == 0) {
                continue
            }

            val removed = (lines.take(start) + lines.drop(end)).joinToString("\n")
            val merged = YamlMerge.merge(existing = removed, defaults = text)

            assertTrue(YamlMerge.sameValues(first = text, second = merged), "values after restoring ${lines[keyLine]}")
            assertEquals(
                text.lines().filter { it.isNotBlank() },
                merged.lines().filter { it.isNotBlank() },
                "text after restoring ${lines[keyLine]}"
            )
        }
    }
}
