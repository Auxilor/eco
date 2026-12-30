package wiki.ecohub

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.provider.hologram.Billboard
import wiki.ecohub.provider.hologram.HologramOptions
import wiki.ecohub.provider.hologram.TextAlignment

class HologramOptionsTest {
    @Test
    fun defaultsAreSensible() {
        val o = HologramOptions.defaults()
        assertEquals(Billboard.CENTER, o.billboard)
        assertEquals(TextAlignment.CENTER, o.alignment)
        assertEquals(1.0f, o.scale, 0.0001f)
        assertFalse(o.hasTextShadow())
        assertFalse(o.isSeeThrough())
        assertTrue(o.isVisibleByDefault)
        assertTrue(o.contents.isEmpty())
    }

    /**
     * Implementation notes:
     * - `lines.add("c")`: Mutating the source list must not affect the options.
     * - `assertThrows(UnsupportedOperationException::class.java)`: Returned list must be unmodifiable.
     */
    @Test
    @DisplayName("builder sets values and contents are copied")
    fun `builder sets values contents`() {
        val lines = mutableListOf("a", "b")
        val o = HologramOptions.builder()
            .contents(lines)
            .billboard(Billboard.FIXED)
            .scale(2.5f)
            .textShadow(true)
            .visibleByDefault(false)
            .build()
        assertEquals(Billboard.FIXED, o.billboard)
        assertEquals(2.5f, o.scale, 0.0001f)
        assertTrue(o.hasTextShadow())
        assertFalse(o.isVisibleByDefault)
        assertEquals(listOf("a", "b"), o.contents)

        lines.add("c")
        assertEquals(2, o.contents.size)
        assertThrows(UnsupportedOperationException::class.java) {
            val contents: Any = o.contents
            @Suppress("UNCHECKED_CAST")
            (contents as MutableList<String>).add("x")
        }
    }

    @Test
    fun `a builder keeps every value`() {
        val options = HologramOptions.builder()
            .contents(listOf("a"))
            .backgroundColor(5)
            .seeThrough(true)
            .textOpacity(7)
            .viewRange(2.0f)
            .alignment(TextAlignment.LEFT)
            .lineWidth(80)
            .build()
        val copy = options.toBuilder().build()

        assertEquals(listOf("a"), copy.contents)
        assertEquals(5, copy.backgroundColor)
        assertTrue(copy.isSeeThrough())
        assertEquals(7, copy.textOpacity?.toInt())
        assertEquals(2.0f, copy.viewRange)
        assertEquals(TextAlignment.LEFT, copy.alignment)
        assertEquals(80, copy.lineWidth)
    }
}
