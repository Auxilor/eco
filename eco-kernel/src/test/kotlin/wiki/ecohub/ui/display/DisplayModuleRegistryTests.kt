package wiki.ecohub.ui.display

import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin

class DisplayModuleRegistryTests {
    private val plugin = mockk<EcoPlugin>(relaxed = true)

    private fun module(weight: Int) = object : DisplayModule(plugin, weight) {}

    @Test
    @DisplayName("modules are ordered by weight then registration order")
    fun `modules ordered by weight then`() {
        val registry = DisplayModuleRegistry()
        val high = module(500)
        val lowFirst = module(100)
        val lowSecond = module(100)

        registry.register(high)
        registry.register(lowFirst)
        registry.register(lowSecond)

        assertEquals(listOf(lowFirst, lowSecond, high), registry.getModules())
    }

    @Test
    @DisplayName("unregistering removes only that module")
    fun `unregistering removes only`() {
        val registry = DisplayModuleRegistry()
        val kept = module(100)
        val removed = module(200)

        registry.register(kept)
        registry.register(removed)
        registry.unregister(removed)

        assertEquals(listOf(kept), registry.getModules())
    }

    @Test
    @DisplayName("a snapshot is not changed by later registrations")
    fun `snapshot not changed by later`() {
        val registry = DisplayModuleRegistry()
        val first = module(100)

        registry.register(first)
        val snapshot = registry.getModules()
        registry.register(module(200))

        assertEquals(listOf(first), snapshot)
    }
}
