package wiki.ecohub.core.registry

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegistryTests {
    private class Element(private val id: String) : Registrable {
        override fun getID(): String = id
    }

    private val registry = Registry<Element>()

    @Test
    fun `elements are removed by id`() {
        val element = registry.register(Element("core"))

        assertTrue(registry.isNotEmpty())
        assertSame(element, registry.remove("core"))
        assertNull(registry.remove("core"))
        assertFalse(registry.isNotEmpty())
    }

    @Test
    fun `locked registries never change`() {
        val element = registry.register(Element("core"))
        registry.lock(this)

        assertTrue(registry.isLocked())
        assertThrows(IllegalStateException::class.java) { registry.register(Element("other")) }
        assertThrows(IllegalStateException::class.java) { registry.remove("core") }
        assertThrows(IllegalStateException::class.java) { registry.remove(element) }
        assertEquals(setOf(element), registry.values())
    }

    @Test
    fun `only the locker unlocks`() {
        registry.lock(this)

        assertThrows(IllegalArgumentException::class.java) { registry.lock("other") }
        assertThrows(IllegalArgumentException::class.java) { registry.unlock("other") }
        registry.unlock(this)
        assertFalse(registry.isLocked())
    }

    @Test
    fun `invalid ids are refused`() {
        assertThrows(IllegalArgumentException::class.java) { registry.register(Element("Core Id")) }
        assertFalse(Registry.isValidID("Core Id"))
        assertEquals("core_id_a_b", Registry.tryFitPattern("Core Id.a-b"))
    }
}
