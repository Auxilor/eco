package wiki.ecohub.core.stdlib

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ListViewOfCollectionTests {
    private val view = ListViewOfCollection(linkedSetOf("a", "b", "c"))

    @Test
    fun `reads like the collection`() {
        assertEquals(3, view.size)
        assertFalse(view.isEmpty())
        assertTrue("b" in view)
        assertTrue(view.containsAll(listOf("a", "c")))
        assertEquals(listOf("a", "b", "c"), view.iterator().asSequence().toList())
    }

    @Test
    fun `finds elements by place`() {
        assertEquals("b", view[1])
        assertEquals(2, view.indexOf("c"))
        assertEquals(0, view.lastIndexOf("a"))
        assertEquals(listOf("b", "c"), view.subList(fromIndex = 1, toIndex = 3))
        assertEquals("a", view.listIterator().next())
        assertEquals("c", view.listIterator(2).next())
    }
}
