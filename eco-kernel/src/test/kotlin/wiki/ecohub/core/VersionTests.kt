package wiki.ecohub.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [Version.isAtLeast] and [Version.compareTo].
 *
 * Qualifiers are build tags rather than versions behind, so they are ignored when checking
 * against a minimum required version, unlike in [Version.compareTo] where a qualified version
 * sorts below the same version without one.
 */
class VersionTests {
    @Test
    @DisplayName("equal versions satisfy the requirement")
    fun `equal versions satisfy`() {
        assertTrue(Version("2026.34").isAtLeast(Version("2026.34")))
    }

    @Test
    @DisplayName("newer versions satisfy the requirement")
    fun `newer versions satisfy`() {
        assertTrue(Version("2026.35").isAtLeast(Version("2026.34")))
        assertTrue(Version("2027.1").isAtLeast(Version("2026.34")))
    }

    @Test
    @DisplayName("older versions do not satisfy the requirement")
    fun `older versions do not satisfy`() {
        assertFalse(Version("2026.33").isAtLeast(Version("2026.34")))
        assertFalse(Version("2025.99").isAtLeast(Version("2026.34")))
    }

    @Test
    @DisplayName("qualified versions satisfy a requirement of the same version")
    fun `qualified versions satisfy`() {
        assertTrue(Version("2026.34-local").isAtLeast(Version("2026.34")))
        assertTrue(Version("2026.34-SNAPSHOT").isAtLeast(Version("2026.34")))
    }

    @Test
    @DisplayName("qualified versions do not satisfy a requirement of a newer version")
    fun `qualified versions do not`() {
        assertFalse(Version("2026.34-local").isAtLeast(Version("2026.35")))
    }

    @Test
    @DisplayName("a qualified requirement is satisfied by the plain version")
    fun `qualified requirement`() {
        assertTrue(Version("2026.34").isAtLeast(Version("2026.34-SNAPSHOT")))
    }

    @Test
    @DisplayName("missing segments are treated as zero")
    fun `missing segments treated as`() {
        assertTrue(Version("1.0").isAtLeast(Version("1.0.0")))
        assertTrue(Version("1.0.0").isAtLeast(Version("1.0")))
        assertFalse(Version("1.0").isAtLeast(Version("1.0.1")))
    }

    @Test
    @DisplayName("comparison ordering still ranks qualifiers below plain versions")
    fun `comparison ordering ranks`() {
        assertTrue(Version("2026.34-local") < Version("2026.34"))
    }

    @Test
    @DisplayName("dev builds are compared by number")
    fun `dev builds compared by number`() {
        assertTrue(Version("2027.02-dev.10") > Version("2027.02-dev.9"))
        assertTrue(Version("3-dev.10") > Version("3-dev.9"))
        assertEquals(Version("2027.02-dev.9"), Version("2027.02-dev.9"))
        assertNotEquals(Version("2027.02-dev.9"), Version("2027.02-dev.10"))
    }

    @Test
    @DisplayName("the full version is newer than its dev builds")
    fun `full version newer than dev`() {
        assertTrue(Version("2027.02") > Version("2027.02-dev.9"))
        assertTrue(Version("2027.02") > Version("2027.02-dev.10"))
        assertTrue(Version("2027.02-dev.1") > Version("2027.01"))
        assertTrue(Version("2027.02-dev.3").isAtLeast(Version("2027.02")))
    }

    @Test
    @DisplayName("other qualifiers are still compared as text")
    fun `others compared as text`() {
        assertTrue(Version("1.0-beta.10") < Version("1.0-beta.9"))
        assertTrue(Version("1.0-SNAPSHOT") < Version("1.0-local"))
        assertEquals(Version("1.0-local"), Version("1.0.0-local"))
    }

    @Test
    @DisplayName("dev builds sort together among other qualifiers")
    fun `dev builds sort together`() {
        val sorted = listOf("1.0-beta", "1.0-dev.9", "1.0-dev.10", "1.0-dev.5x", "1.0-local", "1.0")
        val unsorted = listOf("1.0", "1.0-local", "1.0-dev.5x", "1.0-dev.10", "1.0-dev.9", "1.0-beta")
        assertEquals(sorted, unsorted.sortedBy(::Version))
    }
}
